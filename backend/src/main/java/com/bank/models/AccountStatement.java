package com.bank.models;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class AccountStatement {
    private String clientName;
    private String accountNumber;
    private String accountType;
    private BigDecimal initialBalance;
    private boolean status;
    private List<Movement> movements;
    private BigDecimal totalBalance;
}
