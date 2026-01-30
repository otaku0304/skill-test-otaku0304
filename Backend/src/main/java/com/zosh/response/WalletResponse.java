package com.zosh.response;

import com.zosh.model.WalletTransaction;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class WalletResponse {
    private Long id;
    private BigDecimal balance;
    private List<WalletTransaction> transactions;
}
