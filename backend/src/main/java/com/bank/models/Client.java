package com.bank.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class Client extends Person {
    @NotBlank(message = "Password is required")
    private String password;
    
    private boolean status;
    
    @JsonManagedReference("client-accounts")
    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL)
    private List<Account> accounts;
}
