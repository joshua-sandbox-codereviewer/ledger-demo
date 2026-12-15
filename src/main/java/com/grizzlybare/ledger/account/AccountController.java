package com.grizzlybare.ledger.account;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Account endpoints. The X-User-Id header stands in for a real authenticated
 * principal (in production this would come from the security context).
 */
@RestController
public class AccountController {

    private final AccountRepository accounts;

    public AccountController(AccountRepository accounts) {
        this.accounts = accounts;
    }

    @GetMapping("/accounts")
    public List<Account> myAccounts(@RequestHeader("X-User-Id") String userId) {
        return accounts.findByOwner(userId);
    }

    @GetMapping("/accounts/{id}")
    public Account account(@RequestHeader("X-User-Id") String userId, @PathVariable long id) {
        return accounts.findById(id)
                .filter(a -> a.ownerId().equals(userId))
                // 404, not 403, so callers can't probe which account IDs exist
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
