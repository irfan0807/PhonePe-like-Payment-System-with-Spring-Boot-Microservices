package com.phonepe.wallet.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "wallets")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Wallet {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(unique = true, nullable = false)
    private String userId;
    
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal availableBalance;
    
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal frozenBalance;
    
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal totalBalance;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WalletStatus status;
    
    @CreationTimestamp
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    
    @Version
    private Long version;
    
    public enum WalletStatus {
        ACTIVE, INACTIVE, BLOCKED, SUSPENDED
    }
    
    public void updateBalances() {
        this.totalBalance = this.availableBalance.add(this.frozenBalance);
    }
}