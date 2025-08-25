package com.bank.controllers;

import com.bank.models.Account;
import com.bank.models.Client;
import com.bank.models.StatusUpdateRequest;
import com.bank.dto.AccountCreateRequest;
import com.bank.services.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost", "http://localhost:80"})
@Tag(name = "Account", description = "Account management APIs")
public class AccountController {
    @Autowired
    private AccountService accountService;
    
    @Operation(
        summary = "Create a new account",
        description = "Creates a new account with the provided information"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Account created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input"),
        @ApiResponse(responseCode = "404", description = "Client not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping
    public ResponseEntity<Account> createAccount(@RequestBody AccountCreateRequest request) {
        try {
            Account account = new Account();
            account.setAccountNumber(request.getAccountNumber());
            account.setAccountType(request.getAccountType());
            account.setInitialBalance(request.getInitialBalance());
            account.setCurrentBalance(request.getInitialBalance());
            account.setStatus(true);
            
            Client client = new Client();
            client.setId(request.getClientId());
            account.setClient(client);
            
            Account createdAccount = accountService.createAccount(account);
            return new ResponseEntity<>(createdAccount, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            throw new RuntimeException("Failed to create account: " + e.getMessage());
        }
    }
    
    @GetMapping
    public ResponseEntity<List<Account>> getAllAccounts() {
        return ResponseEntity.ok(accountService.getAllAccounts());
    }
    
    @GetMapping("/{accountNumber}")
    public ResponseEntity<Account> getAccountByNumber(@PathVariable String accountNumber) {
        return ResponseEntity.ok(accountService.getAccountByNumber(accountNumber));
    }
    
    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<Account>> getAccountsByClient(@PathVariable Long clientId) {
        return ResponseEntity.ok(accountService.getAccountsByClient(clientId));
    }
    
    @Operation(
        summary = "Update an account",
        description = "Update an existing account with new details"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Account updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input"),
        @ApiResponse(responseCode = "404", description = "Account not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping("/{accountNumber}")
    public ResponseEntity<Account> updateAccount(
            @PathVariable String accountNumber,
            @RequestBody Account account) {
        return ResponseEntity.ok(accountService.updateAccount(accountNumber, account));
    }

    @PatchMapping("/{accountNumber}/status")
    public ResponseEntity<Account> updateAccountStatus(
            @PathVariable String accountNumber,
            @RequestBody StatusUpdateRequest statusUpdate) {
        Account account = accountService.getAccountByNumber(accountNumber);
        account.setStatus(statusUpdate.getStatus());
        Account updatedAccount = accountService.updateAccount(accountNumber, account);
        return ResponseEntity.ok(updatedAccount);
    }
}
