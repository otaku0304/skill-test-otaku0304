package com.zosh.request;

import com.zosh.domain.OrderType;

import com.zosh.model.Coin;
import lombok.Data;

import java.math.BigDecimal;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateOrderRequest {
    @NotNull(message = "Coin ID is required")
    private String coinId;

    @Min(value = 0, message = "Quantity must be greater than or equal to 0")
    private double quantity;

    @NotNull(message = "Order type is required")
    private OrderType orderType;
}
