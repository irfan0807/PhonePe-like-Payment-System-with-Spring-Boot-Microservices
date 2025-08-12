package com.phonepe.wallet.grpc;

import com.phonepe.grpc.wallet.*;
import com.phonepe.wallet.service.WalletService;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

import java.math.BigDecimal;

@GrpcService
@RequiredArgsConstructor
@Slf4j
public class WalletGrpcService extends WalletServiceGrpc.WalletServiceImplBase {
    
    private final WalletService walletService;
    
    @Override
    public void getBalance(GetBalanceRequest request, StreamObserver<GetBalanceResponse> responseObserver) {
        try {
            var balanceResponse = walletService.getBalance(request.getUserId());
            
            if (!balanceResponse.isSuccess()) {
                responseObserver.onError(new RuntimeException(balanceResponse.getMessage()));
                return;
            }
            
            var balance = balanceResponse.getData();
            GetBalanceResponse response = GetBalanceResponse.newBuilder()
                    .setUserId(balance.getUserId())
                    .setAvailableBalance(balance.getAvailableBalance().doubleValue())
                    .setFrozenBalance(balance.getFrozenBalance().doubleValue())
                    .setTotalBalance(balance.getTotalBalance().doubleValue())
                    .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            log.error("Error in getBalance gRPC call: ", e);
            responseObserver.onError(e);
        }
    }
    
    @Override
    public void debitAmount(DebitAmountRequest request, StreamObserver<DebitAmountResponse> responseObserver) {
        try {
            var debitResponse = walletService.debitAmount(
                    com.phonepe.wallet.dto.WalletTransactionRequest.builder()
                            .userId(request.getUserId())
                            .amount(BigDecimal.valueOf(request.getAmount()))
                            .transactionId(request.getTransactionId())
                            .description(request.getDescription())
                            .build()
            );
            
            DebitAmountResponse response = DebitAmountResponse.newBuilder()
                    .setSuccess(debitResponse.isSuccess())
                    .setMessage(debitResponse.getMessage())
                    .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            log.error("Error in debitAmount gRPC call: ", e);
            responseObserver.onError(e);
        }
    }
    
    @Override
    public void creditAmount(CreditAmountRequest request, StreamObserver<CreditAmountResponse> responseObserver) {
        try {
            var creditResponse = walletService.creditAmount(
                    com.phonepe.wallet.dto.WalletTransactionRequest.builder()
                            .userId(request.getUserId())
                            .amount(BigDecimal.valueOf(request.getAmount()))
                            .transactionId(request.getTransactionId())
                            .description(request.getDescription())
                            .build()
            );
            
            CreditAmountResponse response = CreditAmountResponse.newBuilder()
                    .setSuccess(creditResponse.isSuccess())
                    .setMessage(creditResponse.getMessage())
                    .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            log.error("Error in creditAmount gRPC call: ", e);
            responseObserver.onError(e);
        }
    }
    
    @Override
    public void freezeAmount(FreezeAmountRequest request, StreamObserver<FreezeAmountResponse> responseObserver) {
        try {
            var freezeResponse = walletService.freezeAmount(
                    request.getUserId(),
                    BigDecimal.valueOf(request.getAmount()),
                    request.getTransactionId()
            );
            
            FreezeAmountResponse response = FreezeAmountResponse.newBuilder()
                    .setSuccess(freezeResponse.isSuccess())
                    .setMessage(freezeResponse.getMessage())
                    .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            log.error("Error in freezeAmount gRPC call: ", e);
            responseObserver.onError(e);
        }
    }
    
    @Override
    public void unfreezeAmount(UnfreezeAmountRequest request, StreamObserver<UnfreezeAmountResponse> responseObserver) {
        try {
            var unfreezeResponse = walletService.unfreezeAmount(
                    request.getUserId(),
                    BigDecimal.valueOf(request.getAmount()),
                    request.getTransactionId()
            );
            
            UnfreezeAmountResponse response = UnfreezeAmountResponse.newBuilder()
                    .setSuccess(unfreezeResponse.isSuccess())
                    .setMessage(unfreezeResponse.getMessage())
                    .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            log.error("Error in unfreezeAmount gRPC call: ", e);
            responseObserver.onError(e);
        }
    }
}