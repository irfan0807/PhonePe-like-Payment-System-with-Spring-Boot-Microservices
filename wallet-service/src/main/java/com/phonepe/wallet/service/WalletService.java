package com.phonepe.wallet.service;

import com.phonepe.common.dto.BaseResponse;
import com.phonepe.common.events.WalletEvent;
import com.phonepe.wallet.dto.WalletBalanceResponse;
import com.phonepe.wallet.dto.WalletTransactionRequest;
import com.phonepe.wallet.entity.Wallet;
import com.phonepe.wallet.entity.WalletTransaction;
import com.phonepe.wallet.repository.WalletRepository;
import com.phonepe.wallet.repository.WalletTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class WalletService {
    
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    @Transactional
    public BaseResponse<Wallet> createWallet(String userId) {
        try {
            if (walletRepository.existsByUserId(userId)) {
                return BaseResponse.error("Wallet already exists for user", "WALLET_EXISTS");
            }
            
            Wallet wallet = Wallet.builder()
                    .userId(userId)
                    .availableBalance(BigDecimal.ZERO)
                    .frozenBalance(BigDecimal.ZERO)
                    .totalBalance(BigDecimal.ZERO)
                    .status(Wallet.WalletStatus.ACTIVE)
                    .build();
            
            wallet = walletRepository.save(wallet);
            
            // Cache wallet data
            cacheWalletData(wallet);
            
            return BaseResponse.success("Wallet created successfully", wallet);
            
        } catch (Exception e) {
            log.error("Error creating wallet for user {}: ", userId, e);
            return BaseResponse.error("Failed to create wallet", "WALLET_CREATION_ERROR");
        }
    }
    
    public BaseResponse<WalletBalanceResponse> getBalance(String userId) {
        try {
            // Try cache first
            WalletBalanceResponse cachedBalance = (WalletBalanceResponse) redisTemplate.opsForValue()
                    .get("wallet_balance:" + userId);
            if (cachedBalance != null) {
                return BaseResponse.success(cachedBalance);
            }
            
            Optional<Wallet> walletOpt = walletRepository.findByUserId(userId);
            if (walletOpt.isEmpty()) {
                return BaseResponse.error("Wallet not found", "WALLET_NOT_FOUND");
            }
            
            Wallet wallet = walletOpt.get();
            WalletBalanceResponse response = WalletBalanceResponse.builder()
                    .userId(userId)
                    .availableBalance(wallet.getAvailableBalance())
                    .frozenBalance(wallet.getFrozenBalance())
                    .totalBalance(wallet.getTotalBalance())
                    .build();
            
            // Cache the balance
            redisTemplate.opsForValue().set("wallet_balance:" + userId, response, 5, TimeUnit.MINUTES);
            
            return BaseResponse.success(response);
            
        } catch (Exception e) {
            log.error("Error getting balance for user {}: ", userId, e);
            return BaseResponse.error("Failed to get balance", "GET_BALANCE_ERROR");
        }
    }
    
    @Transactional
    public BaseResponse<String> creditAmount(WalletTransactionRequest request) {
        try {
            Optional<Wallet> walletOpt = walletRepository.findByUserIdWithLock(request.getUserId());
            if (walletOpt.isEmpty()) {
                return BaseResponse.error("Wallet not found", "WALLET_NOT_FOUND");
            }
            
            Wallet wallet = walletOpt.get();
            BigDecimal balanceBefore = wallet.getAvailableBalance();
            
            wallet.setAvailableBalance(wallet.getAvailableBalance().add(request.getAmount()));
            wallet.updateBalances();
            
            wallet = walletRepository.save(wallet);
            
            // Create transaction record
            WalletTransaction transaction = WalletTransaction.builder()
                    .walletId(wallet.getId())
                    .userId(request.getUserId())
                    .transactionId(request.getTransactionId())
                    .type(WalletTransaction.TransactionType.CREDIT)
                    .amount(request.getAmount())
                    .balanceBefore(balanceBefore)
                    .balanceAfter(wallet.getAvailableBalance())
                    .description(request.getDescription())
                    .build();
            
            walletTransactionRepository.save(transaction);
            
            // Clear cache
            clearWalletCache(request.getUserId());
            
            // Publish event
            publishWalletEvent(request.getUserId(), request.getTransactionId(), request.getAmount(),
                    WalletEvent.WalletEventType.AMOUNT_CREDITED, balanceBefore, wallet.getAvailableBalance(),
                    request.getDescription());
            
            return BaseResponse.success("Amount credited successfully", transaction.getId());
            
        } catch (Exception e) {
            log.error("Error crediting amount: ", e);
            return BaseResponse.error("Failed to credit amount", "CREDIT_ERROR");
        }
    }
    
    @Transactional
    public BaseResponse<String> debitAmount(WalletTransactionRequest request) {
        try {
            Optional<Wallet> walletOpt = walletRepository.findByUserIdWithLock(request.getUserId());
            if (walletOpt.isEmpty()) {
                return BaseResponse.error("Wallet not found", "WALLET_NOT_FOUND");
            }
            
            Wallet wallet = walletOpt.get();
            
            if (wallet.getAvailableBalance().compareTo(request.getAmount()) < 0) {
                return BaseResponse.error("Insufficient balance", "INSUFFICIENT_BALANCE");
            }
            
            BigDecimal balanceBefore = wallet.getAvailableBalance();
            
            wallet.setAvailableBalance(wallet.getAvailableBalance().subtract(request.getAmount()));
            wallet.updateBalances();
            
            wallet = walletRepository.save(wallet);
            
            // Create transaction record
            WalletTransaction transaction = WalletTransaction.builder()
                    .walletId(wallet.getId())
                    .userId(request.getUserId())
                    .transactionId(request.getTransactionId())
                    .type(WalletTransaction.TransactionType.DEBIT)
                    .amount(request.getAmount())
                    .balanceBefore(balanceBefore)
                    .balanceAfter(wallet.getAvailableBalance())
                    .description(request.getDescription())
                    .build();
            
            walletTransactionRepository.save(transaction);
            
            // Clear cache
            clearWalletCache(request.getUserId());
            
            // Publish event
            publishWalletEvent(request.getUserId(), request.getTransactionId(), request.getAmount(),
                    WalletEvent.WalletEventType.AMOUNT_DEBITED, balanceBefore, wallet.getAvailableBalance(),
                    request.getDescription());
            
            return BaseResponse.success("Amount debited successfully", transaction.getId());
            
        } catch (Exception e) {
            log.error("Error debiting amount: ", e);
            return BaseResponse.error("Failed to debit amount", "DEBIT_ERROR");
        }
    }
    
    @Transactional
    public BaseResponse<String> freezeAmount(String userId, BigDecimal amount, String transactionId) {
        try {
            Optional<Wallet> walletOpt = walletRepository.findByUserIdWithLock(userId);
            if (walletOpt.isEmpty()) {
                return BaseResponse.error("Wallet not found", "WALLET_NOT_FOUND");
            }
            
            Wallet wallet = walletOpt.get();
            
            if (wallet.getAvailableBalance().compareTo(amount) < 0) {
                return BaseResponse.error("Insufficient balance to freeze", "INSUFFICIENT_BALANCE");
            }
            
            BigDecimal balanceBefore = wallet.getAvailableBalance();
            
            wallet.setAvailableBalance(wallet.getAvailableBalance().subtract(amount));
            wallet.setFrozenBalance(wallet.getFrozenBalance().add(amount));
            wallet.updateBalances();
            
            wallet = walletRepository.save(wallet);
            
            // Create transaction record
            WalletTransaction transaction = WalletTransaction.builder()
                    .walletId(wallet.getId())
                    .userId(userId)
                    .transactionId(transactionId)
                    .type(WalletTransaction.TransactionType.FREEZE)
                    .amount(amount)
                    .balanceBefore(balanceBefore)
                    .balanceAfter(wallet.getAvailableBalance())
                    .description("Amount frozen for transaction")
                    .build();
            
            walletTransactionRepository.save(transaction);
            
            // Clear cache
            clearWalletCache(userId);
            
            // Publish event
            publishWalletEvent(userId, transactionId, amount,
                    WalletEvent.WalletEventType.AMOUNT_FROZEN, balanceBefore, wallet.getAvailableBalance(),
                    "Amount frozen for transaction");
            
            return BaseResponse.success("Amount frozen successfully", transaction.getId());
            
        } catch (Exception e) {
            log.error("Error freezing amount: ", e);
            return BaseResponse.error("Failed to freeze amount", "FREEZE_ERROR");
        }
    }
    
    @Transactional
    public BaseResponse<String> unfreezeAmount(String userId, BigDecimal amount, String transactionId) {
        try {
            Optional<Wallet> walletOpt = walletRepository.findByUserIdWithLock(userId);
            if (walletOpt.isEmpty()) {
                return BaseResponse.error("Wallet not found", "WALLET_NOT_FOUND");
            }
            
            Wallet wallet = walletOpt.get();
            
            if (wallet.getFrozenBalance().compareTo(amount) < 0) {
                return BaseResponse.error("Insufficient frozen balance", "INSUFFICIENT_FROZEN_BALANCE");
            }
            
            BigDecimal balanceBefore = wallet.getAvailableBalance();
            
            wallet.setFrozenBalance(wallet.getFrozenBalance().subtract(amount));
            wallet.setAvailableBalance(wallet.getAvailableBalance().add(amount));
            wallet.updateBalances();
            
            wallet = walletRepository.save(wallet);
            
            // Create transaction record
            WalletTransaction transaction = WalletTransaction.builder()
                    .walletId(wallet.getId())
                    .userId(userId)
                    .transactionId(transactionId)
                    .type(WalletTransaction.TransactionType.UNFREEZE)
                    .amount(amount)
                    .balanceBefore(balanceBefore)
                    .balanceAfter(wallet.getAvailableBalance())
                    .description("Amount unfrozen from transaction")
                    .build();
            
            walletTransactionRepository.save(transaction);
            
            // Clear cache
            clearWalletCache(userId);
            
            // Publish event
            publishWalletEvent(userId, transactionId, amount,
                    WalletEvent.WalletEventType.AMOUNT_UNFROZEN, balanceBefore, wallet.getAvailableBalance(),
                    "Amount unfrozen from transaction");
            
            return BaseResponse.success("Amount unfrozen successfully", transaction.getId());
            
        } catch (Exception e) {
            log.error("Error unfreezing amount: ", e);
            return BaseResponse.error("Failed to unfreeze amount", "UNFREEZE_ERROR");
        }
    }
    
    private void cacheWalletData(Wallet wallet) {
        try {
            WalletBalanceResponse response = WalletBalanceResponse.builder()
                    .userId(wallet.getUserId())
                    .availableBalance(wallet.getAvailableBalance())
                    .frozenBalance(wallet.getFrozenBalance())
                    .totalBalance(wallet.getTotalBalance())
                    .build();
            
            redisTemplate.opsForValue().set("wallet_balance:" + wallet.getUserId(), response, 5, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.error("Error caching wallet data: ", e);
        }
    }
    
    private void clearWalletCache(String userId) {
        try {
            redisTemplate.delete("wallet_balance:" + userId);
        } catch (Exception e) {
            log.error("Error clearing wallet cache: ", e);
        }
    }
    
    private void publishWalletEvent(String userId, String transactionId, BigDecimal amount,
                                    WalletEvent.WalletEventType eventType, BigDecimal balanceBefore,
                                    BigDecimal balanceAfter, String description) {
        try {
            WalletEvent event = WalletEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .userId(userId)
                    .transactionId(transactionId)
                    .amount(amount.doubleValue())
                    .eventType(eventType)
                    .balanceBefore(balanceBefore.doubleValue())
                    .balanceAfter(balanceAfter.doubleValue())
                    .description(description)
                    .timestamp(LocalDateTime.now())
                    .correlationId(transactionId)
                    .build();
            
            kafkaTemplate.send("wallet-events", event);
        } catch (Exception e) {
            log.error("Error publishing wallet event: ", e);
        }
    }
}