package com.grizzlybare.ledger.transfer;

import java.math.BigDecimal;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.grizzlybare.ledger.account.Account;
import com.grizzlybare.ledger.account.AccountRepository;

/** Moves money between accounts. Checks ownership, amount and funds, all in one transaction. */
@Service
public class TransferService {

    private final AccountRepository accounts;

    public TransferService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    @Transactional
    public void transfer(String userId, TransferRequest request) {
        BigDecimal amount = request.amount();
        if (amount == null || amount.signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "amount must be positive");
        }
        if (request.fromAccountId() == request.toAccountId()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "accounts must differ");
        }

        Account from = accounts.findById(request.fromAccountId())
                .filter(a -> a.ownerId().equals(userId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Account to = accounts.findById(request.toAccountId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        if (from.balance().compareTo(amount) < 0) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "insufficient funds");
        }

        accounts.updateBalance(from.id(), from.balance().subtract(amount));
        accounts.updateBalance(to.id(), to.balance().add(amount));
    }
}
