package com.bank.services;

import com.bank.models.Client;
import com.bank.models.Account;
import com.bank.models.Movement;
import com.bank.models.AccountStatement;
import com.bank.repositories.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class ClientServiceTest {
    
    @Mock
    private ClientRepository clientRepository;
    
    @InjectMocks
    private ClientService clientService;
    
    private Client testClient;
    private Account testAccount;
    private Movement testMovement;
    
    @BeforeEach
    void setUp() {
        // Create test client
        testClient = new Client();
        testClient.setId(1L);
        testClient.setName("John Doe");
        testClient.setGender("M");
        testClient.setAge(30);
        testClient.setIdentification("123456789");
        testClient.setAddress("123 Main St");
        testClient.setPhone("555-0123");
        testClient.setPassword("secret123");
        testClient.setStatus(true);
        
        // Create test account
        testAccount = new Account();
        testAccount.setAccountNumber("1234567890");
        testAccount.setAccountType("SAVINGS");
        testAccount.setInitialBalance(new BigDecimal("1000.00"));
        testAccount.setCurrentBalance(new BigDecimal("1000.00"));
        testAccount.setStatus(true);
        
        // Create test movement
        testMovement = new Movement();
        testMovement.setId(1L);
        testMovement.setDate(LocalDateTime.now());
        testMovement.setType("CREDIT");
        testMovement.setAmount(new BigDecimal("500.00"));
        testMovement.setBalance(new BigDecimal("1500.00"));
        testMovement.setAccount(testAccount);
        
        // Set up relationships
        List<Movement> movements = new ArrayList<>();
        movements.add(testMovement);
        testAccount.setMovements(movements);
        
        List<Account> accounts = new ArrayList<>();
        accounts.add(testAccount);
        testClient.setAccounts(accounts);
    }
    
    @Test
    void createClient_ShouldSetStatusAndSave() {
        // Arrange
        Client newClient = new Client();
        newClient.setName("Jane Smith");
        when(clientRepository.save(any(Client.class))).thenReturn(newClient);
        
        // Act
        Client savedClient = clientService.createClient(newClient);
        
        // Assert
        assertTrue(savedClient.isStatus());
        verify(clientRepository).save(newClient);
    }
    
    @Test
    void getClientById_ShouldReturnClient() {
        // Arrange
        when(clientRepository.findById(1L)).thenReturn(Optional.of(testClient));
        
        // Act
        Client foundClient = clientService.getClientById(1L);
        
        // Assert
        assertNotNull(foundClient);
        assertEquals("John Doe", foundClient.getName());
        assertEquals("123456789", foundClient.getIdentification());
    }
    
    @Test
    void getClientById_ShouldThrowException_WhenNotFound() {
        // Arrange
        when(clientRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(RuntimeException.class, () -> clientService.getClientById(999L));
    }
    
    @Test
    void getAllClients_ShouldReturnList() {
        // Arrange
        List<Client> clients = List.of(testClient);
        when(clientRepository.findAll()).thenReturn(clients);
        
        // Act
        List<Client> foundClients = clientService.getAllClients();
        
        // Assert
        assertFalse(foundClients.isEmpty());
        assertEquals(1, foundClients.size());
        assertEquals(testClient.getName(), foundClients.get(0).getName());
    }
    
    @Test
    void updateClient_ShouldUpdateFields() {
        // Arrange
        Client updatedClient = new Client();
        updatedClient.setName("John Updated");
        updatedClient.setPhone("555-9999");
        when(clientRepository.findById(1L)).thenReturn(Optional.of(testClient));
        when(clientRepository.save(any(Client.class))).thenReturn(updatedClient);
        
        // Act
        Client result = clientService.updateClient(1L, updatedClient);
        
        // Assert
        assertEquals("John Updated", result.getName());
        assertEquals("555-9999", result.getPhone());
    }
    
    @Test
    void deleteClient_ShouldSetStatusToFalse() {
        // Arrange
        when(clientRepository.findById(1L)).thenReturn(Optional.of(testClient));
        
        // Act
        clientService.deleteClient(1L);
        
        // Assert
        assertFalse(testClient.isStatus());
        verify(clientRepository).save(testClient);
    }
    
    @Test
    void getAccountStatement_ShouldReturnCorrectStatement() {
        // Arrange
        String startDate = LocalDateTime.now().toLocalDate().toString();
        String endDate = LocalDateTime.now().toLocalDate().toString();
        when(clientRepository.findById(1L)).thenReturn(Optional.of(testClient));
        
        // Act
        AccountStatement statement = clientService.getAccountStatement(1L, "1234567890", startDate, endDate);
        
        // Assert
        assertNotNull(statement);
        assertEquals("John Doe", statement.getClientName());
        assertEquals("1234567890", statement.getAccountNumber());
        assertEquals("SAVINGS", statement.getAccountType());
        assertEquals(new BigDecimal("1000.00"), statement.getInitialBalance());
        assertTrue(statement.isStatus());
        assertFalse(statement.getMovements().isEmpty());
        assertEquals(new BigDecimal("1500.00"), statement.getTotalBalance());
    }
}
