package com.bank.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.List;

@Data
@Entity
public class Account {
    @Id
    @NotBlank(message = "Account number is required")
    private String accountNumber;

    @NotBlank(message = "Account type is required")
    private String accountType;

    @NotNull(message = "Initial balance is required")
    @DecimalMin(value = "0.0", message = "Initial balance must be positive")
    private BigDecimal initialBalance;

    @NotNull(message = "Current balance is required")
    @DecimalMin(value = "0.0", message = "Current balance must be positive")
    private BigDecimal currentBalance;

    private boolean status;
    
    @ManyToOne
    @JoinColumn(name = "client_id")
    @JsonBackReference("client-accounts")
    private Client client;
    
    @JsonProperty("clientId")
    public Long getClientId() {
        return client != null ? client.getId() : null;
    }
    
    @JsonManagedReference("account-movements")
    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL)
    private List<Movement> movements;
}
