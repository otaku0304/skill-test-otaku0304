package com.zosh.service;

import com.zosh.domain.OrderType;
import com.zosh.model.Coin;
import com.zosh.model.Order;
import com.zosh.model.OrderItem;
import com.zosh.model.User;
import com.zosh.request.CreateOrderRequest;


import java.util.List;

import org.springframework.data.domain.Page;
import java.time.LocalDate;
import java.util.List;

public interface OrderService {

    Order createOrder(User user, OrderItem orderItem, OrderType orderType);

    Order getOrderById(Long orderId);

    Page<Order> getAllOrdersForUser(Long userId, String orderType, String assetSymbol, 
                                    String status, LocalDate startDate, LocalDate endDate, 
                                    String sortBy, String sortOrder, int page, int size);

    Order cancelOrder(Long orderId, User user) throws Exception;

    Order processOrder(Coin coin, double quantity, OrderType orderType, User user) throws Exception;
}
