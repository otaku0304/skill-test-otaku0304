package com.zosh.service;


import com.zosh.domain.OrderType;
import com.zosh.domain.WalletTransactionType;
import com.zosh.exception.WalletException;
import com.zosh.model.*;

import com.zosh.repository.WalletRepository;
import com.zosh.repository.WalletTransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Service

public class WalleteServiceImplementation implements WalletService {

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private WalletTransactionRepository walletTransactionRepository;



    /**
     * Internal method to generate a new wallet for a user.
     * @param user The user entity.
     * @return The newly created wallet.
     */
    public Wallet genrateWallete(User user) {
        Wallet wallet=new Wallet();
        wallet.setUser(user);
        return walletRepository.save(wallet);
    }

    /**
     * Retrieves the wallet of a given user. Creates one if it doesn't exist.
     * @param user The user.
     * @return The user's wallet.
     * @throws WalletException if retrieval fails.
     */
    @Override
    public Wallet getUserWallet(User user) throws WalletException {

        Wallet wallet = walletRepository.findByUserId(user.getId());
        if (wallet != null) {
            return wallet;
        }

        wallet = genrateWallete(user);
        return wallet;
    }


    /**
     * Finds a wallet by its database ID.
     * @param id The wallet ID.
     * @return The wallet entity.
     * @throws WalletException if wallet not found.
     */
    @Override
    public Wallet findWalletById(Long id) throws WalletException {
        Optional<Wallet> wallet=walletRepository.findById(id);
        if(wallet.isPresent()){
            return wallet.get();
        }
        throw new WalletException("Wallet not found with id "+id);
    }

    /**
     * Transfers funds from the sender's wallet to another user's wallet.
     * @param sender The sender user entity.
     * @param receiverWallet The destination wallet.
     * @param amount The BigDecimal amount to transfer.
     * @return The sender's updated wallet.
     * @throws WalletException if sender has insufficient balance.
     */
    @Override
    public Wallet walletToWalletTransfer(User sender, Wallet receiverWallet, BigDecimal amount) throws WalletException {
        Wallet senderWallet = getUserWallet(sender);


        if (senderWallet.getBalance().compareTo(amount) < 0) {
            throw new WalletException("Insufficient balance...");
        }

        BigDecimal senderBalance = senderWallet.getBalance().subtract(amount);
        senderWallet.setBalance(senderBalance);
        walletRepository.save(senderWallet);


        BigDecimal receiverBalance = receiverWallet.getBalance();
        receiverBalance = receiverBalance.add(amount);
        receiverWallet.setBalance(receiverBalance);
        walletRepository.save(receiverWallet);

        return senderWallet;
    }

    /**
     * Processes a payment for a BUY/SELL order and logs the transaction.
     * @param order The order.
     * @param user The user performing the action.
     * @return The updated wallet.
     * @throws WalletException if funds are insufficient for a BUY order.
     */
    @Override
    public Wallet payOrderPayment(Order order, User user) throws WalletException {
        Wallet wallet = getUserWallet(user);

        WalletTransaction walletTransaction=new WalletTransaction();
        walletTransaction.setWallet(wallet);
        walletTransaction.setPurpose(order.getOrderType()+ " " + order.getOrderItem().getCoin().getId() );

        walletTransaction.setDate(LocalDate.now());
        walletTransaction.setTransferId(order.getOrderItem().getCoin().getSymbol());


        if(order.getOrderType().equals(OrderType.BUY)){
            walletTransaction.setType(WalletTransactionType.BUY_ASSET);
            walletTransaction.setAmount(order.getPrice().negate());
            BigDecimal newBalance = wallet.getBalance().subtract(order.getPrice());

            if (newBalance.compareTo(BigDecimal.ZERO)<0) {
                throw new WalletException("Insufficient funds for this transaction.");
            }
            wallet.setBalance(newBalance);
        }
        else if(order.getOrderType().equals(OrderType.SELL)){
            walletTransaction.setType(WalletTransactionType.SELL_ASSET);
            walletTransaction.setAmount(order.getPrice());
            BigDecimal newBalance = wallet.getBalance().add(order.getPrice());
            wallet.setBalance(newBalance);
        }


//        System.out.println("wallet balance "+wallet+"-------"+order.getPrice());
        walletTransactionRepository.save(walletTransaction);
        walletRepository.save(wallet);
        return wallet;
    }

    /**
     * Adds balance to the wallet and logs a DEPOSIT transaction.
     * @param wallet The wallet to update.
     * @param money The amount to add.
     * @return The updated wallet.
     * @throws WalletException if update fails.
     */
    @Override
    public Wallet addBalanceToWallet(Wallet wallet, BigDecimal money) throws WalletException {

        BigDecimal newBalance = wallet.getBalance().add(money);
        wallet.setBalance(newBalance);

        WalletTransaction transaction = new WalletTransaction();
        transaction.setWallet(wallet);
        transaction.setAmount(money);
        transaction.setType(WalletTransactionType.DEPOSIT);
        transaction.setDate(LocalDate.now());
        transaction.setPurpose("Deposit to wallet");
        walletTransactionRepository.save(transaction);

        walletRepository.save(wallet);
        return wallet;
    }

    /**
     * Refunds an order amount to the user's wallet and logs an ORDER_REFUND transaction.
     * @param order The cancelled order.
     * @param user The user entity.
     * @return The updated wallet.
     * @throws WalletException if refund fails.
     */
    @Override
    public Wallet refundOrderPayment(Order order, User user) throws WalletException {
        Wallet wallet = getUserWallet(user);

        WalletTransaction walletTransaction = new WalletTransaction();
        walletTransaction.setWallet(wallet);
        walletTransaction.setPurpose("Order Refund: " + order.getOrderItem().getCoin().getId());
        walletTransaction.setDate(LocalDate.now());
        walletTransaction.setTransferId(order.getOrderItem().getCoin().getSymbol());
        walletTransaction.setType(WalletTransactionType.ORDER_REFUND);
        walletTransaction.setAmount(order.getPrice());

        BigDecimal newBalance = wallet.getBalance().add(order.getPrice());
        wallet.setBalance(newBalance);

        walletTransactionRepository.save(walletTransaction);
        walletRepository.save(wallet);
        return wallet;
    }



}
