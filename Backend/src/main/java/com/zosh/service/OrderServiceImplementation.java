package com.zosh.service;

import com.zosh.domain.OrderStatus;
import com.zosh.domain.OrderType;
import com.zosh.domain.WalletTransactionType;
import com.zosh.model.*;
import com.zosh.repository.*;
import jakarta.persistence.criteria.Predicate;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderServiceImplementation implements OrderService {
    private final OrderRepository orderRepository;
    private final AssetService assetService;

    @Autowired
    private WalletService walletService;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private WalletTransactionService walletTransactionService;

    @Autowired
    public OrderServiceImplementation(OrderRepository orderRepository, AssetService assetService) {
        this.orderRepository = orderRepository;
        this.assetService = assetService;
    }

    /**
     * Internal method to create a basic Order entity.
     *
     * @param user      The user placing the order.
     * @param orderItem The associated order item.
     * @param orderType The type of order (BUY/SELL).
     * @return The created order entity.
     */
    @Override
    @Transactional
    public Order createOrder(User user, OrderItem orderItem, OrderType orderType) {
        BigDecimal price = orderItem.getBuyPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity()));

        Order order = new Order();
        order.setUser(user);
        order.setOrderItem(orderItem);
        order.setOrderType(orderType);
        order.setPrice(price);
        order.setTimestamp(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);

        return orderRepository.save(order);
    }

    /**
     * Retrieves an order by its unique ID.
     *
     * @param orderId The order ID.
     * @return The order entity.
     * @throws IllegalArgumentException if the order is not found.
     */
    @Override
    public Order getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
    }

    /**
     * Retrieves a paginated list of orders for a user with dynamic filtering.
     *
     * @param userId      The user's ID.
     * @param orderType   Optional filter by order type.
     * @param assetSymbol Optional filter by asset symbol.
     * @param status       Optional filter by order status.
     * @param startDate   Optional filter from a specific date.
     * @param endDate     Optional filter to a specific date.
     * @param sortBy      Field to sort the results by.
     * @param sortOrder   Order of sorting (ASC/DESC).
     * @param page        Page index.
     * @param size        Page size.
     * @return A paginated list of orders.
     */
    @Override
    public Page<Order> getAllOrdersForUser(Long userId, String orderType, String assetSymbol, 
                                            String status, LocalDate startDate, LocalDate endDate, 
                                            String sortBy, String sortOrder, int page, int size) {
        
        Sort sort = sortOrder.equalsIgnoreCase("DESC") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Specification<Order> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(criteriaBuilder.equal(root.get("user").get("id"), userId));

            if (orderType != null && !orderType.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("orderType"), OrderType.valueOf(orderType.toUpperCase())));
            }

            if (status != null && !status.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("status"), OrderStatus.valueOf(status.toUpperCase())));
            }

            if (assetSymbol != null && !assetSymbol.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("orderItem").get("coin").get("symbol"), assetSymbol));
            }

            if (startDate != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("timestamp"), startDate.atStartOfDay()));
            }

            if (endDate != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("timestamp"), endDate.atTime(23, 59, 59)));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        return orderRepository.findAll(spec, pageable);
    }

    /**
     * Cancels an order if it is in PENDING status. Refunds BUY orders to the user's wallet.
     *
     * @param orderId The ID of the order to cancel.
     * @param user    The user requesting the cancellation.
     * @return The updated order with CANCELLED status.
     * @throws Exception if the order is not found, unauthorized, or not in PENDING status.
     */
    @Override
    @Transactional
    public Order cancelOrder(Long orderId, User user) throws Exception {
        Order order = getOrderById(orderId);

        if (!order.getUser().getId().equals(user.getId())) {
            throw new Exception("You don't have permission to cancel this order");
        }

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new Exception("Order cannot be cancelled as it is already " + order.getStatus());
        }

        if (order.getOrderType() == OrderType.BUY) {
            walletService.refundOrderPayment(order, user);
        }

        order.setStatus(OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }

    /**
     * Creates an order item record.
     *
     * @param coin      The cryptocurrency.
     * @param quantity  The quantity.
     * @param buyPrice  The purchase price.
     * @param sellPrice The sale price.
     * @return The saved order item.
     */
    private OrderItem createOrderItem(Coin coin, double quantity, BigDecimal buyPrice, BigDecimal sellPrice) {
        OrderItem orderItem = new OrderItem();
        orderItem.setCoin(coin);
        orderItem.setQuantity(quantity);
        orderItem.setBuyPrice(buyPrice);
        orderItem.setSellPrice(sellPrice);
        return orderItemRepository.save(orderItem);
    }

    /**
     * Executes a buy operation for an asset.
     *
     * @param coin     The asset to buy.
     * @param quantity The amount to buy.
     * @param user     The user performing the trade.
     * @return The resulting Buy Order.
     * @throws Exception if insufficient funds or invalid quantity.
     */
    @Transactional
    public Order buyAsset(Coin coin, double quantity, User user) throws Exception {
        if (quantity <= 0) throw new Exception("quantity should be > 0");
        BigDecimal buyPrice = BigDecimal.valueOf(coin.getCurrentPrice());

        OrderItem orderItem = createOrderItem(coin, quantity, buyPrice, BigDecimal.ZERO);
        Order order = createOrder(user, orderItem, OrderType.BUY);
        orderItem.setOrder(order);

        walletService.payOrderPayment(order, user);

        order.setStatus(OrderStatus.SUCCESS);
        Order savedOrder = orderRepository.save(order);

        Asset oldAsset = assetService.findAssetByUserIdAndCoinId(order.getUser().getId(), order.getOrderItem().getCoin().getId());

        if (oldAsset == null) {
            assetService.createAsset(user, orderItem.getCoin(), orderItem.getQuantity());
        } else {
            assetService.updateAsset(oldAsset.getId(), quantity);
        }

        return savedOrder;
    }

    /**
     * Executes a sell operation for an asset.
     *
     * @param coin     The asset to sell.
     * @param quantity The amount to sell.
     * @param user     The user performing the trade.
     * @return The resulting Sell Order.
     * @throws Exception if asset not found or insufficient quantity.
     */
    @Transactional
    public Order sellAsset(Coin coin, double quantity, User user) throws Exception {
        if (quantity <= 0) throw new Exception("quantity should be > 0");
        BigDecimal sellPrice = BigDecimal.valueOf(coin.getCurrentPrice());

        Asset assetToSell = assetService.findAssetByUserIdAndCoinId(user.getId(), coin.getId());

        if (assetToSell != null) {
            OrderItem orderItem = createOrderItem(coin, quantity, assetToSell.getBuyPrice(), sellPrice);
            Order order = createOrder(user, orderItem, OrderType.SELL);
            orderItem.setOrder(order);

            if (assetToSell.getQuantity() >= quantity) {
                walletService.payOrderPayment(order, user);
                Asset updatedAsset = assetService.updateAsset(assetToSell.getId(), -quantity);
                if (updatedAsset.getQuantity() * coin.getCurrentPrice() <= 1) {
                    assetService.deleteAsset(updatedAsset.getId());
                }
                order.setStatus(OrderStatus.SUCCESS);
                return orderRepository.save(order);
            } else {
                throw new Exception("Insufficient quantity to sell");
            }
        }
        throw new Exception("Asset not found for selling");
    }

    /**
     * Processes an order based on its type (BUY/SELL).
     *
     * @param coin      The asset.
     * @param quantity  The quantity.
     * @param orderType The order type.
     * @param user      The user.
     * @return The processed order.
     * @throws Exception if processing fails.
     */
    @Override
    @Transactional
    public Order processOrder(Coin coin, double quantity, OrderType orderType, User user) throws Exception {
        if (orderType == OrderType.BUY) {
            return buyAsset(coin, quantity, user);
        } else if (orderType == OrderType.SELL) {
            return sellAsset(coin, quantity, user);
        } else {
            throw new Exception("Invalid order type");
        }
    }
}
