package com.bankapp.controller;

import com.bankapp.model.Account;
import com.bankapp.model.Transaction;
import com.bankapp.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    // ── Create Account ──────────────────────────────────────────────────────────
    @PostMapping
    public ResponseEntity<Account> createAccount(@RequestBody Map<String, String> body) {
        Account account = accountService.createAccount(
                body.get("ownerName"),
                body.get("email"),
                Account.AccountType.valueOf(body.getOrDefault("accountType", "SAVINGS"))
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(account);
    }

    // ── Get All Accounts ────────────────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<Account>> getAllAccounts() {
        return ResponseEntity.ok(accountService.getAllAccounts());
    }

    // ── Get Account by ID ───────────────────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<Account> getAccount(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getAccount(id));
    }

    // ── Get Account by Number ───────────────────────────────────────────────────
    @GetMapping("/number/{accountNumber}")
    public ResponseEntity<Account> getAccountByNumber(@PathVariable String accountNumber) {
        return ResponseEntity.ok(accountService.getAccountByNumber(accountNumber));
    }

    // ── Deposit ─────────────────────────────────────────────────────────────────
    @PostMapping("/{accountNumber}/deposit")
    public ResponseEntity<Account> deposit(
            @PathVariable String accountNumber,
            @RequestBody Map<String, String> body) {
        Account account = accountService.deposit(
                accountNumber,
                new BigDecimal(body.get("amount")),
                body.get("description")
        );
        return ResponseEntity.ok(account);
    }

    // ── Withdraw ────────────────────────────────────────────────────────────────
    @PostMapping("/{accountNumber}/withdraw")
    public ResponseEntity<Account> withdraw(
            @PathVariable String accountNumber,
            @RequestBody Map<String, String> body) {
        Account account = accountService.withdraw(
                accountNumber,
                new BigDecimal(body.get("amount")),
                body.get("description")
        );
        return ResponseEntity.ok(account);
    }

    // ── Transfer ────────────────────────────────────────────────────────────────
    @PostMapping("/transfer")
    public ResponseEntity<Map<String, String>> transfer(@RequestBody Map<String, String> body) {
        accountService.transfer(
                body.get("fromAccountNumber"),
                body.get("toAccountNumber"),
                new BigDecimal(body.get("amount"))
        );
        return ResponseEntity.ok(Map.of("message", "Transfer successful"));
    }

    // ── Transaction History ─────────────────────────────────────────────────────
    @GetMapping("/{id}/transactions")
    public ResponseEntity<List<Transaction>> getTransactions(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getTransactionHistory(id));
    }

    // ── Global Exception Handler ────────────────────────────────────────────────
    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<Map<String, String>> handleErrors(RuntimeException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
}
