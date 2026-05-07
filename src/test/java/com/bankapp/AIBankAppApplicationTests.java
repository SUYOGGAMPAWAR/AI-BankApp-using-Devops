package com.bankapp;

import com.bankapp.model.Account;
import com.bankapp.service.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
class AIBankAppApplicationTests {

    @Autowired
    private AccountService accountService;

    @Test
    void contextLoads() {
    }

    @Test
    void createAccountAndDeposit() {
        Account account = accountService.createAccount(
                "Rahul Sharma", "rahul@example.com", Account.AccountType.SAVINGS);

        assertThat(account.getId()).isNotNull();
        assertThat(account.getBalance()).isEqualByComparingTo(BigDecimal.ZERO);

        Account updated = accountService.deposit(account.getAccountNumber(),
                new BigDecimal("5000.00"), "Initial deposit");

        assertThat(updated.getBalance()).isEqualByComparingTo("5000.00");
    }

    @Test
    void insufficientFundsThrows() {
        Account account = accountService.createAccount(
                "Priya Singh", "priya@example.com", Account.AccountType.CURRENT);

        accountService.deposit(account.getAccountNumber(), new BigDecimal("1000"), null);

        assertThatThrownBy(() ->
                accountService.withdraw(account.getAccountNumber(), new BigDecimal("9999"), null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Insufficient funds");
    }

    @Test
    void transferBetweenAccounts() {
        Account from = accountService.createAccount(
                "Amit Kumar", "amit@example.com", Account.AccountType.SAVINGS);
        Account to = accountService.createAccount(
                "Sneha Patel", "sneha@example.com", Account.AccountType.SAVINGS);

        accountService.deposit(from.getAccountNumber(), new BigDecimal("10000"), null);
        accountService.transfer(from.getAccountNumber(), to.getAccountNumber(), new BigDecimal("3000"));

        Account fromUpdated = accountService.getAccountByNumber(from.getAccountNumber());
        Account toUpdated   = accountService.getAccountByNumber(to.getAccountNumber());

        assertThat(fromUpdated.getBalance()).isEqualByComparingTo("7000");
        assertThat(toUpdated.getBalance()).isEqualByComparingTo("3000");
    }
}
