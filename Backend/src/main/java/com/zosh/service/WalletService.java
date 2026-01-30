package com.zosh.service;


import com.zosh.exception.WalletException;
import com.zosh.model.Order;
import com.zosh.model.User;
import com.zosh.model.Wallet;

import java.math.BigDecimal;

public interface WalletService {


    /**
     * Gets or creates the wallet for the given user.
     * @param user The user.
     * @return The user's wallet.
     * @throws WalletException if retrieval fails.
     */
    Wallet getUserWallet(User user) throws WalletException;

    /**
     * Adds balance to a wallet and logs as a DEPOSIT.
     * @param wallet The wallet to update.
     * @param money The amount to add.
     * @return The updated wallet.
     * @throws WalletException if operation fails.
     */
    Wallet addBalanceToWallet(Wallet wallet, BigDecimal money) throws WalletException;

    /**
     * Finds a wallet by its ID.
     * @param id The wallet ID.
     * @return The wallet entity.
     * @throws WalletException if not found.
     */
    Wallet findWalletById(Long id) throws WalletException;

    /**
     * Transfers funds from one user's wallet to another.
     * @param sender The sender user.
     * @param receiverWallet The recipient's wallet.
     * @param amount The amount to transfer.
     * @return The sender's updated wallet.
     * @throws WalletException if balance is insufficient.
     */
    Wallet walletToWalletTransfer(User sender, Wallet receiverWallet, BigDecimal amount) throws WalletException;

    /**
     * Processes payment/refund for an order.
     * @param order The order.
     * @param user The user paying for the order.
     * @return The updated wallet.
     * @throws WalletException if payment fails.
     */
    Wallet payOrderPayment(Order order, User user) throws WalletException;

    /**
     * Refunds order payment to the user's wallet.
     * @param order The cancelled order.
     * @param user The user to refund.
     * @return The updated wallet.
     * @throws WalletException if refund fails.
     */
    Wallet refundOrderPayment(Order order, User user) throws WalletException;
}
