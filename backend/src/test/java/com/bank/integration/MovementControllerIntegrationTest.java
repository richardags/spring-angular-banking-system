package com.bank.integration;

import com.bank.models.Movement;
import com.bank.models.Account;
import com.bank.models.Client;
import com.bank.services.MovementService;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class MovementControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MovementService movementService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private ClientService clientService;

    private Movement testMovement;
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
        testAccount.setCurrentBalance(new BigDecimal("1000.00"));
        testAccount.setStatus(true);
        testAccount.setClient(testClient);
        testAccount = accountService.createAccount(testAccount);

        // Create test movement
        testMovement = new Movement();
        testMovement.setDate(LocalDateTime.now());
        testMovement.setType("CREDIT");
        testMovement.setAmount(new BigDecimal("500.00"));
        testMovement.setBalance(new BigDecimal("1500.00"));
        testMovement.setAccount(testAccount);
    }

    @Test
    void createMovement_Credit_ShouldUpdateBalance() throws Exception {
        String requestJson = "{\"accountNumber\":\"1234567890\",\"amount\":500.00}";

        mockMvc.perform(MockMvcRequestBuilders.post("/api/movements")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("CREDIT"))
                .andExpect(jsonPath("$.amount").value(500.00))
                .andExpect(jsonPath("$.balance").value(1500.00));
    }

    @Test
    void createMovement_Debit_ShouldUpdateBalance() throws Exception {
        String requestJson = "{\"accountNumber\":\"1234567890\",\"amount\":-300.00}";

        mockMvc.perform(MockMvcRequestBuilders.post("/api/movements")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("DEBIT"))
                .andExpect(jsonPath("$.amount").value(300.00))
                .andExpect(jsonPath("$.balance").value(700.00));
    }

    @Test
    void createMovement_ShouldFail_WhenInsufficientFunds() throws Exception {
        String requestJson = "{\"accountNumber\":\"1234567890\",\"amount\":-2000.00}";

        mockMvc.perform(MockMvcRequestBuilders.post("/api/movements")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getMovementsByDateRange_ShouldReturnMovements() throws Exception {
        // First create a movement
        LocalDateTime now = LocalDateTime.now();
        String startTime = now.minusMinutes(1).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        String endTime = now.plusMinutes(1).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        // Create the movement via API to ensure proper persistence
        String createJson = "{\"accountNumber\":\"1234567890\",\"amount\":500.00}";
        mockMvc.perform(MockMvcRequestBuilders.post("/api/movements")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createJson))
                .andExpect(status().isOk());
        
        // Then get movements for the time range
        mockMvc.perform(MockMvcRequestBuilders.get("/api/movements")
                .param("accountNumber", "1234567890")
                .param("startDate", startTime)
                .param("endDate", endTime)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].type").value("CREDIT"))
                .andExpect(jsonPath("$[0].amount").value(500.00));
    }

    @Test
    void getMovementsByDateRange_ShouldReturnEmpty_WhenNoMovements() throws Exception {
        String yesterday = LocalDateTime.now().minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        String dayBeforeYesterday = LocalDateTime.now().minusDays(2).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        
        mockMvc.perform(MockMvcRequestBuilders.get("/api/movements")
                .param("accountNumber", "1234567890")
                .param("startDate", dayBeforeYesterday)
                .param("endDate", yesterday)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }
}
