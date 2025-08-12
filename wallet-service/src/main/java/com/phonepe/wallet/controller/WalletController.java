package com.phonepe.wallet.controller;

import com.phonepe.common.dto.BaseResponse;
import com.phonepe.wallet.dto.WalletBalanceResponse;
import com.phonepe.wallet.dto.WalletTransactionRequest;
import com.phonepe.wallet.entity.Wallet;
import com.phonepe.wallet.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/wallet")
@RequiredArgsConstructor
public class WalletController {
    
    private final WalletService walletService;
    
    @PostMapping("/create")
    public ResponseEntity<BaseResponse<Wallet>> createWallet(@RequestHeader("X-User-Id") String userId) {
        BaseResponse<Wallet> response = walletService.createWallet(userId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/balance")
    public ResponseEntity<BaseResponse<WalletBalanceResponse>> getBalance(
            @RequestHeader("X-User-Id") String userId) {
        BaseResponse<WalletBalanceResponse> response = walletService.getBalance(userId);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/credit")
    public ResponseEntity<BaseResponse<String>> creditAmount(
            @Valid @RequestBody WalletTransactionRequest request) {
        BaseResponse<String> response = walletService.creditAmount(request);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/debit")
    public ResponseEntity<BaseResponse<String>> debitAmount(
            @Valid @RequestBody WalletTransactionRequest request) {
        BaseResponse<String> response = walletService.debitAmount(request);
        return ResponseEntity.ok(response);
    }
}