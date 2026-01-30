package com.zosh.service;

import com.zosh.domain.WalletTransactionType;
import com.zosh.model.Wallet;
import com.zosh.model.WalletTransaction;

import java.math.BigDecimal;
import java.util.List;

public interface WalletTransactionService {
    WalletTransaction createTransaction(Wallet wallet,
                                        WalletTransactionType type,
                                        String transferId,
                                        String purpose,
                                        BigDecimal amount
    );

    List<WalletTransaction> getTransactions(Wallet wallet, WalletTransactionType type);

}
