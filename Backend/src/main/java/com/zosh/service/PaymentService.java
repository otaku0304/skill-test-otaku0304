package com.zosh.service;

import com.razorpay.RazorpayException;
import com.stripe.exception.StripeException;
import com.zosh.domain.PaymentMethod;
import com.zosh.model.PaymentOrder;
import com.zosh.model.User;
import com.zosh.response.PaymentResponse;

import java.math.BigDecimal;

public interface PaymentService {

    PaymentOrder createOrder(User user, BigDecimal amount, PaymentMethod paymentMethod);

    PaymentOrder getPaymentOrderById(Long id) throws Exception;

    Boolean ProccedPaymentOrder (PaymentOrder paymentOrder,
                                 String paymentId) throws RazorpayException;

    PaymentResponse createRazorpayPaymentLink(User user,
                                              BigDecimal amount,
                                              Long orderId) throws RazorpayException;

    PaymentResponse createStripePaymentLink(User user, BigDecimal amount,
                                            Long orderId) throws StripeException;
}
