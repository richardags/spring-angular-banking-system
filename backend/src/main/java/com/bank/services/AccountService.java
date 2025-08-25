package com.bank.services;

import com.bank.models.Account;
import com.bank.models.Client;
import com.bank.repositories.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class AccountService {
    @Autowired
    private AccountRepository accountRepository;
    
    @Autowired
    private ClientService clientService;
    
    public Account createAccount(Account account) {
        Client client = clientService.getClientById(account.getClient().getId());
        account.setClient(client);
        account.setStatus(true);
        account.setCurrentBalance(account.getInitialBalance());
        return accountRepository.save(account);
    }
    
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }
    
    public Account getAccountByNumber(String accountNumber) {
        return accountRepository.findById(accountNumber)
            .orElseThrow(() -> new RuntimeException("Account not found"));
    }
    
    public List<Account> getAccountsByClient(Long clientId) {
        return accountRepository.findByClient_Id(clientId);
    }
    
    public Account updateAccount(String accountNumber, Account newAccount) {
        Account account = getAccountByNumber(accountNumber);
        // Don't update the account number as it's the primary key
        account.setAccountType(newAccount.getAccountType());
        account.setInitialBalance(newAccount.getInitialBalance());
        account.setCurrentBalance(newAccount.getCurrentBalance());
        account.setStatus(newAccount.isStatus());
        if (newAccount.getClient() != null && !newAccount.getClient().getId().equals(account.getClient().getId())) {
            Client newClient = clientService.getClientById(newAccount.getClient().getId());
            account.setClient(newClient);
        }
        return accountRepository.save(account);
    }
    
    public void deleteAccount(String accountNumber) {
        Account account = getAccountByNumber(accountNumber);
        account.setStatus(false);
        accountRepository.save(account);
    }
}
