package com.bank.services;

import com.bank.models.Account;
import com.bank.models.Client;
import com.bank.repositories.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {
    
    @Mock
    private AccountRepository accountRepository;
    
    @Mock
    private ClientService clientService;
    
    @InjectMocks
    private AccountService accountService;
    
    private Account testAccount;
    private Client testClient;
    
    @BeforeEach
    void setUp() {
        // Create test client
        testClient = new Client();
        testClient.setId(1L);
        testClient.setName("John Doe");
        testClient.setStatus(true);
        
        // Create test account
        testAccount = new Account();
        testAccount.setAccountNumber("1234567890");
        testAccount.setAccountType("SAVINGS");
        testAccount.setInitialBalance(new BigDecimal("1000.00"));
        testAccount.setCurrentBalance(new BigDecimal("1000.00"));
        testAccount.setStatus(true);
        testAccount.setClient(testClient);
    }
    
    @Test
    void createAccount_ShouldSaveAccount() {
        // Arrange
        Account newAccount = new Account();
        newAccount.setAccountNumber("9876543210");
        newAccount.setAccountType("CHECKING");
        newAccount.setInitialBalance(new BigDecimal("2000.00"));
        newAccount.setClient(testClient);  // Set the test client
        when(clientService.getClientById(1L)).thenReturn(testClient);
        when(accountRepository.save(any(Account.class))).thenReturn(newAccount);
        
        // Act
        Account savedAccount = accountService.createAccount(newAccount);
        
        // Assert
        assertNotNull(savedAccount);
        assertEquals("9876543210", savedAccount.getAccountNumber());
        assertEquals("CHECKING", savedAccount.getAccountType());
        verify(accountRepository).save(newAccount);
    }
    
    @Test
    void getAccountByNumber_ShouldReturnAccount() {
        // Arrange
        when(accountRepository.findById("1234567890")).thenReturn(Optional.of(testAccount));
        
        // Act
        Account foundAccount = accountService.getAccountByNumber("1234567890");
        
        // Assert
        assertNotNull(foundAccount);
        assertEquals("SAVINGS", foundAccount.getAccountType());
        assertEquals(new BigDecimal("1000.00"), foundAccount.getInitialBalance());
    }
    
    @Test
    void getAccountByNumber_ShouldThrowException_WhenNotFound() {
        // Arrange
        when(accountRepository.findById("nonexistent")).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(RuntimeException.class, () -> accountService.getAccountByNumber("nonexistent"));
    }
    
    @Test
    void getAllAccounts_ShouldReturnList() {
        // Arrange
        List<Account> accounts = List.of(testAccount);
        when(accountRepository.findAll()).thenReturn(accounts);
        
        // Act
        List<Account> foundAccounts = accountService.getAllAccounts();
        
        // Assert
        assertFalse(foundAccounts.isEmpty());
        assertEquals(1, foundAccounts.size());
        assertEquals(testAccount.getAccountNumber(), foundAccounts.get(0).getAccountNumber());
    }
    
    @Test
    void getAccountsByClient_ShouldReturnClientAccounts() {
        // Arrange
        List<Account> accounts = List.of(testAccount);
        when(accountRepository.findByClient_Id(1L)).thenReturn(accounts);
        
        // Act
        List<Account> foundAccounts = accountService.getAccountsByClient(1L);
        
        // Assert
        assertFalse(foundAccounts.isEmpty());
        assertEquals(1, foundAccounts.size());
        assertEquals(testAccount.getAccountNumber(), foundAccounts.get(0).getAccountNumber());
    }
    
    @Test
    void updateAccountStatus_ShouldDeactivateAccount() {
        // Arrange
        when(accountRepository.findById("1234567890")).thenReturn(Optional.of(testAccount));
        
        // Act
        accountService.deleteAccount("1234567890");
        
        // Assert
        assertFalse(testAccount.isStatus());
        verify(accountRepository).save(testAccount);
    }
}
