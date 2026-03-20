package com.capgemini.model.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.capgemini.model.entity.Account;
import com.capgemini.model.repository.AccountRepository;

@Service
public class AccountService {

	@Autowired
    private AccountRepository repo;

    public Account createAccount(Account account) {
        return repo.save(account);
    }

    public List<Account> getAllAccounts() {
        return repo.findAll();
    }

    public Object getAccount(Integer id) {
        Optional<Account> account = repo.findById(id);

        if (account.isEmpty()) {
            return message("Account not found");
        }
        return account.get();
    }

    public Object updateAccount(Integer id, Account updated) {
        Optional<Account> account = repo.findById(id);

        if (account.isEmpty()) {
            return message("Account not found");
        }

        Account a = account.get();
        a.setAccountHolderName(updated.getAccountHolderName());
        a.setBalance(updated.getBalance());

        return repo.save(a);
    }

    public Map<String, String> deleteAccount(Integer id) {
        Optional<Account> account = repo.findById(id);

        if (account.isEmpty()) {
            return message("Account not found");
        }

        repo.delete(account.get());
        return message("Account deleted successfully");
    }

    public Map<String, Object> deposit(Map<String, Object> req) {

        Integer id = (Integer) req.get("accountId");
        double amount = Double.parseDouble(req.get("amount").toString());

        Optional<Account> account = repo.findById(id);

        if (account.isEmpty()) {
            return messageWithBalance("Account not found", null);
        }

        if (amount <= 0) {
            return messageWithBalance("Invalid amount", null);
        }

        Account a = account.get();
        a.setBalance(a.getBalance() + amount);

        repo.save(a);

        return messageWithBalance("Deposit successful", a.getBalance());
    }

    public Map<String, Object> withdraw(Map<String, Object> req) {

        Integer id = (Integer) req.get("accountId");
        double amount = Double.parseDouble(req.get("amount").toString());

        Optional<Account> account = repo.findById(id);

        if (account.isEmpty()) {
            return messageWithBalance("Account not found", null);
        }

        if (amount <= 0) {
            return messageWithBalance("Invalid amount", null);
        }

        Account a = account.get();

        if (amount > a.getBalance()) {
            return messageWithBalance("Insufficient balance", a.getBalance());
        }

        a.setBalance(a.getBalance() - amount);

        repo.save(a);

        return messageWithBalance("Withdrawal successful", a.getBalance());
    }

    private Map<String, String> message(String msg) {
        Map<String, String> map = new HashMap<>();
        map.put("message", msg);
        return map;
    }

    private Map<String, Object> messageWithBalance(String msg, Double balance) {
        Map<String, Object> map = new HashMap<>();
        map.put("message", msg);
        if (balance != null) {
            map.put("updatedBalance", balance);
        }
        return map;
    }
}