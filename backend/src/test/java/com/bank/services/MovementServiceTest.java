package com.bank.services;

import com.bank.models.Movement;
import com.bank.models.Account;
import com.bank.repositories.MovementRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class MovementServiceTest {
    
    @Mock
    private MovementRepository movementRepository;
    
    @Mock
    private AccountService accountService;
    
    @InjectMocks
    private MovementService movementService;
    
    private Movement testMovement;
    private Account testAccount;
    
    @BeforeEach
    void setUp() {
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
    }
    
    @Test
    void createMovement_Credit_ShouldUpdateBalance() {
        // Arrange
        String accountNumber = "1234567890";
        BigDecimal amount = new BigDecimal("500.00");
        
        when(accountService.getAccountByNumber(accountNumber)).thenReturn(testAccount);
        when(movementRepository.save(any(Movement.class))).thenAnswer(i -> i.getArgument(0));
        
        // Act
        Movement savedMovement = movementService.createMovement(accountNumber, amount);
        
        // Assert
        assertNotNull(savedMovement);
        assertEquals(new BigDecimal("1500.00"), testAccount.getCurrentBalance());
        assertEquals("CREDIT", savedMovement.getType());
        assertEquals(amount, savedMovement.getAmount());
        verify(movementRepository).save(any(Movement.class));
    }
    
    @Test
    void createMovement_Debit_ShouldUpdateBalance() {
        // Arrange
        String accountNumber = "1234567890";
        BigDecimal amount = new BigDecimal("-300.00"); // Use negative amount for debit
        
        when(accountService.getAccountByNumber(accountNumber)).thenReturn(testAccount);
        when(movementRepository.save(any(Movement.class))).thenAnswer(i -> i.getArgument(0));
        
        // Act
        Movement savedMovement = movementService.createMovement(accountNumber, amount);
        
        // Assert
        assertNotNull(savedMovement);
        assertEquals(new BigDecimal("700.00"), testAccount.getCurrentBalance());
        assertEquals("DEBIT", savedMovement.getType());
        assertEquals(amount.abs(), savedMovement.getAmount());
        verify(movementRepository).save(any(Movement.class));
    }
    
    @Test
    void createMovement_ShouldThrowException_WhenInsufficientFunds() {
        // Arrange
        String accountNumber = "1234567890";
        BigDecimal amount = new BigDecimal("-2000.00"); // Use negative amount for debit
        
        when(accountService.getAccountByNumber(accountNumber)).thenReturn(testAccount);
        
        // Act & Assert
        assertThrows(RuntimeException.class, () -> movementService.createMovement(accountNumber, amount));
    }
    
    @Test
    void createMovement_ShouldThrowException_WhenExceedingDailyLimit() {
        // Arrange
        String accountNumber = "1234567890";
        BigDecimal amount = new BigDecimal("-1200.00"); // Use negative amount for debit
        
        when(accountService.getAccountByNumber(accountNumber)).thenReturn(testAccount);
        
        // Act & Assert
        assertThrows(RuntimeException.class, () -> movementService.createMovement(accountNumber, amount));
    }
    
    @Test
    void getMovementsByDateRange_ShouldReturnFilteredMovements() {
        // Arrange
        LocalDateTime startDate = LocalDateTime.now().minusDays(1);
        LocalDateTime endDate = LocalDateTime.now().plusDays(1);
        List<Movement> movements = List.of(testMovement);
        
        when(movementRepository.findByAccountAccountNumberAndDateBetween(
            "1234567890", startDate, endDate)).thenReturn(movements);
        
        // Act
        List<Movement> foundMovements = movementService.getMovementsByDateRange(
            "1234567890", startDate, endDate);
        
        // Assert
        assertFalse(foundMovements.isEmpty());
        assertEquals(1, foundMovements.size());
        assertEquals(testMovement.getId(), foundMovements.get(0).getId());
    }
}
