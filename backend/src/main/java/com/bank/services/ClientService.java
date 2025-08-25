package com.bank.services;

import com.bank.models.Client;
import com.bank.models.Account;
import com.bank.models.Movement;
import com.bank.models.AccountStatement;
import com.bank.repositories.ClientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.math.BigDecimal;

@Service
@Transactional
public class ClientService {
    @Autowired
    private ClientRepository clientRepository;
    
    public Client createClient(Client client) {
        client.setStatus(true);
        return clientRepository.save(client);
    }
    
    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }
    
    public Client getClientById(Long id) {
        return clientRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Client not found"));
    }
    
    public Client updateClient(Long id, Client client) {
        Client existingClient = getClientById(id);
        existingClient.setName(client.getName());
        existingClient.setGender(client.getGender());
        existingClient.setAge(client.getAge());
        existingClient.setIdentification(client.getIdentification());
        existingClient.setAddress(client.getAddress());
        existingClient.setPhone(client.getPhone());
        existingClient.setPassword(client.getPassword());
        return clientRepository.save(existingClient);
    }
    
    public void deleteClient(Long id) {
        Client client = getClientById(id);
        client.setStatus(false);
        clientRepository.save(client);
    }
    
    public Client updateClientStatus(Long id, boolean status) {
        Client client = getClientById(id);
        client.setStatus(status);
        return clientRepository.save(client);
    }
    
    public AccountStatement getAccountStatement(Long clientId, String accountNumber, String startDate, String endDate) {
        Client client = getClientById(clientId);
        if (client.getAccounts() == null || client.getAccounts().isEmpty()) {
            throw new RuntimeException("Client has no accounts");
        }
        
        Account account;
        if (accountNumber != null && !accountNumber.isEmpty()) {
            account = client.getAccounts().stream()
                .filter(a -> a.getAccountNumber().equals(accountNumber))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountNumber));
        } else {
            account = client.getAccounts().get(0); // Get first account if none specified
        }
        LocalDateTime start = LocalDateTime.parse(startDate + "T00:00:00");
        LocalDateTime end = LocalDateTime.parse(endDate + "T23:59:59");
        
        // Get all movements before the start date to find the opening balance
        List<Movement> priorMovements = account.getMovements().stream()
            .filter(m -> m.getDate().isBefore(start))
            .toList();
            
        // If there are no prior movements, use the account's initial balance
        // Otherwise, use the balance before the start date
        BigDecimal initialBalance = priorMovements.isEmpty() ? 
            account.getInitialBalance() :
            priorMovements.get(priorMovements.size() - 1).getBalance();
            
        List<Movement> filteredMovements = account.getMovements().stream()
            .filter(m -> !m.getDate().isBefore(start) && !m.getDate().isAfter(end))
            .toList();
            
        AccountStatement statement = new AccountStatement();
        statement.setClientName(client.getName());
        statement.setAccountNumber(account.getAccountNumber());
        statement.setAccountType(account.getAccountType());
        statement.setInitialBalance(account.getInitialBalance());
        statement.setStatus(account.isStatus());
        statement.setMovements(filteredMovements);
        
        // Calculate final balance using the last movement's balance
        BigDecimal finalBalance = filteredMovements.isEmpty() ? 
            initialBalance : 
            filteredMovements.get(filteredMovements.size() - 1).getBalance();
            
        statement.setTotalBalance(finalBalance);
        
        return statement;
    }
}
