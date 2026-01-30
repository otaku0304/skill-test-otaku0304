package com.zosh.controller;

import com.zosh.model.Coin;
import com.zosh.model.Order;
import com.zosh.model.User;
import com.zosh.request.CreateOrderRequest;
import com.zosh.service.CoinService;
import com.zosh.service.OrderService;
import com.zosh.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller for handling order-related operations.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    
    private final OrderService orderService;
    private final UserService userService;
    private final CoinService coinService;

    @Autowired
    public OrderController(OrderService orderService, UserService userService, CoinService coinService) {
        this.orderService = orderService;
        this.userService = userService;
        this.coinService = coinService;
    }

    /**
     * Processes a new order and handles payment details.
     *
     * @param jwt The JWT authorization token.
     * @param req The order creation request.
     * @return The processed order.
     * @throws Exception If processing fails.
     */
    @PostMapping("/pay")
    public ResponseEntity<Order> payOrderPayment(
            @RequestHeader("Authorization") String jwt,
            @Valid @RequestBody CreateOrderRequest req
    ) throws Exception {
        User user = userService.findUserProfileByJwt(jwt);
        Coin coin = coinService.findById(req.getCoinId());
        Order order = orderService.processOrder(coin, req.getQuantity(), req.getOrderType(), user);
        return ResponseEntity.ok(order);
    }

    /**
     * Retrieves an order by its ID.
     *
     * @param jwtToken The JWT authorization token.
     * @param orderId  The ID of the order.
     * @return The order if found and authorized.
     * @throws Exception If retrieval fails.
     */
    @GetMapping("/{orderId}")
    public ResponseEntity<Order> getOrderById(
            @RequestHeader("Authorization") String jwtToken,
            @PathVariable Long orderId
    ) throws Exception {
        User user = userService.findUserProfileByJwt(jwtToken);
        Order order = orderService.getOrderById(orderId);
        
        if (order.getUser().getId().equals(user.getId())) {
            return ResponseEntity.ok(order);
        } else {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    /**
     * Retrieves all orders for the authenticated user with filtering and pagination.
     *
     * @param jwtToken     The JWT authorization token.
     * @param order_type   Optional filter by order type (BUY/SELL).
     * @param asset_symbol Optional filter by coin symbol.
     * @param status       Optional filter by order status.
     * @param start_date   Optional start date filter.
     * @param end_date     Optional end date filter.
     * @param sortBy       The field to sort by.
     * @param sortOrder    The sort order (ASC/DESC).
     * @param page         The page number.
     * @param size         The page size.
     * @return A paginated list of orders.
     * @throws Exception If retrieval fails.
     */
    @GetMapping()
    public ResponseEntity<Page<Order>> getAllOrdersForUser(
            @RequestHeader("Authorization") String jwtToken,
            @RequestParam(required = false) String order_type,
            @RequestParam(required = false) String asset_symbol,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start_date,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end_date,
            @RequestParam(defaultValue = "timestamp") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortOrder,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) throws Exception {
        User user = userService.findUserProfileByJwt(jwtToken);
        Page<Order> userOrders = orderService.getAllOrdersForUser(
                user.getId(), order_type, asset_symbol, status, 
                start_date, end_date, sortBy, sortOrder, page, size);
        return ResponseEntity.ok(userOrders);
    }

    /**
     * Cancels a pending order and refunds the wallet if applicable.
     *
     * @param jwt     The JWT authorization token.
     * @param orderId The ID of the order to cancel.
     * @return The updated order.
     * @throws Exception If cancellation fails.
     */
    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<Order> cancelOrder(
            @RequestHeader("Authorization") String jwt,
            @PathVariable Long orderId
    ) throws Exception {
        User user = userService.findUserProfileByJwt(jwt);
        Order order = orderService.cancelOrder(orderId, user);
        return ResponseEntity.ok(order);
    }
}
