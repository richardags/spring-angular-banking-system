package com.bank.integration;

import com.bank.models.Account;
import com.bank.models.Client;
import com.bank.dto.AccountCreateRequest;
import com.bank.services.AccountService;
import com.bank.services.ClientService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class AccountControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AccountService accountService;

    @Autowired
    private ClientService clientService;

    private Account testAccount;
    private Client testClient;

    @BeforeEach
    void setUp() {
        // Create test client
        testClient = new Client();
        testClient.setName("John Doe");
        testClient.setGender("M");
        testClient.setAge(30);
        testClient.setIdentification("123456789");
        testClient.setAddress("123 Main St");
        testClient.setPhone("555-0123");
        testClient.setPassword("secret123");
        testClient = clientService.createClient(testClient);

        // Create test account
        testAccount = new Account();
        testAccount.setAccountNumber("1234567890");
        testAccount.setAccountType("SAVINGS");
        testAccount.setInitialBalance(new BigDecimal("1000.00"));
        testAccount.setCurrentBalance(new BigDecimal("1000.00")); // Initial and current balance are the same initially
        testAccount.setStatus(true);
        testAccount.setClient(testClient);
    }

    @Test
    void createAccount_ShouldReturnCreatedAccount() throws Exception {
        AccountCreateRequest request = new AccountCreateRequest();
        request.setAccountNumber(testAccount.getAccountNumber());
        request.setAccountType(testAccount.getAccountType());
        request.setInitialBalance(testAccount.getInitialBalance());
        request.setClientId(testClient.getId());

        String requestJson = objectMapper.writeValueAsString(request);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").value("1234567890"))
                .andExpect(jsonPath("$.accountType").value("SAVINGS"))
                .andExpect(jsonPath("$.initialBalance").value(1000.00))
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.clientId").value(testClient.getId()));
    }

    @Test
    void getAccount_ShouldReturnAccount_WhenExists() throws Exception {
        // First create an account
        Account savedAccount = accountService.createAccount(testAccount);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/accounts/{accountNumber}", savedAccount.getAccountNumber())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value("1234567890"))
                .andExpect(jsonPath("$.accountType").value("SAVINGS"))
                .andExpect(jsonPath("$.initialBalance").value(1000.00))
                .andExpect(jsonPath("$.status").value(true));
    }

    @Test
    void updateAccount_ShouldReturnUpdatedAccount() throws Exception {
        // First create an account
        Account savedAccount = accountService.createAccount(testAccount);

        // Update account details
        testAccount.setAccountType("CHECKING");
        testAccount.setInitialBalance(new BigDecimal("2000.00"));
        String updatedAccountJson = objectMapper.writeValueAsString(testAccount);

        mockMvc.perform(MockMvcRequestBuilders.put("/api/accounts/{accountNumber}", savedAccount.getAccountNumber())
                .contentType(MediaType.APPLICATION_JSON)
                .content(updatedAccountJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountType").value("CHECKING"))
                .andExpect(jsonPath("$.initialBalance").value(2000.00))
                .andExpect(jsonPath("$.status").value(true));
    }

    @Test
    void updateAccountStatus_ShouldDeactivateAccountAndReturnUpdatedStatus() throws Exception {
        // First create an account
        Account savedAccount = accountService.createAccount(testAccount);

        // Use PATCH endpoint to update status instead of DELETE
        String requestJson = "{\"status\": false}";
        mockMvc.perform(MockMvcRequestBuilders.patch("/api/accounts/{accountNumber}/status", savedAccount.getAccountNumber())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(false));

        // Verify account is deactivated
        mockMvc.perform(MockMvcRequestBuilders.get("/api/accounts/{accountNumber}", savedAccount.getAccountNumber())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(false));
    }

    @Test
    void getAllAccounts_ShouldReturnAccountList() throws Exception {
        // First create an account
        accountService.createAccount(testAccount);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/accounts")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].accountNumber").exists())
                .andExpect(jsonPath("$[0].accountType").exists());
    }
}
