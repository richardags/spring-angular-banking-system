package com.bank.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class AccountCreateRequest {
    private String accountNumber;
    private String accountType;
    private BigDecimal initialBalance;
    private Long clientId;
}
