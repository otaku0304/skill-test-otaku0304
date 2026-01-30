package com.zosh.controller;

import com.zosh.domain.WalletTransactionType;
import com.zosh.model.*;
import com.zosh.request.DepositRequest;
import com.zosh.request.TransferRequest;
import com.zosh.response.WalletResponse;
import com.zosh.service.*;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Controller for managing user wallets and transactions.
 */
@RestController
public class WalletController {

    @Autowired
    private WalletService walleteService;

    @Autowired
    private UserService userService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private WalletTransactionService walletTransactionService;

    @Autowired
    private PaymentService paymentService;

    /**
     * Retrieves the wallet instance for the currently authenticated user.
     *
     * @param jwt JWT authorization token.
     * @return User wallet entity.
     * @throws Exception if retrieval fails.
     */
    @GetMapping("/api/wallet")
    public ResponseEntity<Wallet> getUserWallet(@RequestHeader("Authorization") String jwt) throws Exception {
        User user = userService.findUserProfileByJwt(jwt);
        Wallet wallet = walleteService.getUserWallet(user);
        return new ResponseEntity<>(wallet, HttpStatus.OK);
    }

    /**
     * Retrieves the list of transactions for the user's wallet.
     *
     * @param jwt JWT authorization token.
     * @return List of wallet transactions.
     * @throws Exception if retrieval fails.
     */
    @GetMapping("/api/wallet/transactions")
    public ResponseEntity<List<WalletTransaction>> getWalletTransaction(
            @RequestHeader("Authorization") String jwt) throws Exception {
        User user = userService.findUserProfileByJwt(jwt);
        Wallet wallet = walleteService.getUserWallet(user);
        List<WalletTransaction> transactions = walletTransactionService.getTransactions(wallet, null);
        return new ResponseEntity<>(transactions, HttpStatus.OK);
    }

    /**
     * Deposits a specific amount into the user's wallet via path variable.
     *
     * @param jwt JWT authorization token.
     * @param amount BigDecimal amount to deposit.
     * @return WalletResponse containing updated balance and transactions.
     * @throws Exception if validation or deposit fails.
     */
    @PutMapping("/api/wallet/deposit/amount/{amount}")
    public ResponseEntity<WalletResponse> depositMoney(@RequestHeader("Authorization") String jwt,
                                                        @PathVariable BigDecimal amount) throws Exception {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new Exception("Amount must be greater than 0");
        }
        User user = userService.findUserProfileByJwt(jwt);
        Wallet wallet = walleteService.getUserWallet(user);
        
        wallet = walleteService.addBalanceToWallet(wallet, amount);
        
        WalletResponse response = new WalletResponse();
        response.setId(wallet.getId());
        response.setBalance(wallet.getBalance());
        response.setTransactions(walletTransactionService.getTransactions(wallet, null));

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /**
     * Deposits money into the user's wallet using a structured RequestBody.
     *
     * @param jwt JWT authorization token.
     * @param req DepositRequest containing amount and optional details.
     * @return WalletResponse with updated wallet state.
     * @throws Exception if validation or deposit fails.
     */
    @PostMapping("/api/wallet/deposit")
    public ResponseEntity<WalletResponse> depositToWallet(@RequestHeader("Authorization") String jwt,
                                                         @Valid @RequestBody DepositRequest req) throws Exception {
        User user = userService.findUserProfileByJwt(jwt);
        Wallet wallet = walleteService.getUserWallet(user);
        
        wallet = walleteService.addBalanceToWallet(wallet, req.getAmount());
        
        WalletResponse response = new WalletResponse();
        response.setId(wallet.getId());
        response.setBalance(wallet.getBalance());
        response.setTransactions(walletTransactionService.getTransactions(wallet, null));

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /**
     * Confirms a payment transaction and updates the wallet balance.
     *
     * @param jwt JWT authorization token.
     * @param orderId Payment order ID.
     * @param paymentId Gateway payment ID.
     * @return Current wallet entity.
     * @throws Exception if payment confirmation fails.
     */
    @PutMapping("/api/wallet/deposit/confirm")
    public ResponseEntity<Wallet> addMoneyToWallet(
            @RequestHeader("Authorization") String jwt,
            @RequestParam(name = "order_id") Long orderId,
            @RequestParam(name = "payment_id") String paymentId
    ) throws Exception {
        User user = userService.findUserProfileByJwt(jwt);
        Wallet wallet = walleteService.getUserWallet(user);

        PaymentOrder order = paymentService.getPaymentOrderById(orderId);
        Boolean status = paymentService.ProccedPaymentOrder(order, paymentId);

        if (status) {
            wallet = walleteService.addBalanceToWallet(wallet, order.getAmount());
        }

        return new ResponseEntity<>(wallet, HttpStatus.OK);
    }

    /**
     * Performs a fund transfer between the user's wallet and another entity.
     *
     * @param jwt JWT authorization token.
     * @param walletId ID of the recipient wallet.
     * @param req TransferRequest containing amount and purpose.
     * @return Updated sender wallet.
     * @throws Exception if transfer fails.
     */
    @PutMapping("/api/wallet/{walletId}/transfer")
    public ResponseEntity<Wallet> walletToWalletTransfer(@RequestHeader("Authorization") String jwt,
                                                         @PathVariable Long walletId,
                                                         @Valid @RequestBody TransferRequest req
    ) throws Exception {
        User senderUser = userService.findUserProfileByJwt(jwt);
        Wallet receiverWallet = walleteService.findWalletById(walletId);

        Wallet wallet = walleteService.walletToWalletTransfer(senderUser, receiverWallet, req.getAmount());
        
        walletTransactionService.createTransaction(
                wallet,
                WalletTransactionType.WALLET_TRANSFER, 
                receiverWallet.getId().toString(),
                req.getPurpose(),
                req.getAmount().negate()
        );

        return new ResponseEntity<>(wallet, HttpStatus.OK);
    }

    /**
     * Processes payment for a specific order using wallet balance.
     *
     * @param orderId Order ID to pay.
     * @param jwt JWT authorization token.
     * @return Updated wallet entity.
     * @throws Exception if payment fails.
     */
    @PutMapping("/api/wallet/order/{orderId}/pay")
    public ResponseEntity<Wallet> payOrderPayment(@PathVariable Long orderId,
                                                   @RequestHeader("Authorization") String jwt) throws Exception {
        User user = userService.findUserProfileByJwt(jwt);
        Order order = orderService.getOrderById(orderId);
        Wallet wallet = walleteService.payOrderPayment(order, user);
        return new ResponseEntity<>(wallet, HttpStatus.OK);
    }
}
