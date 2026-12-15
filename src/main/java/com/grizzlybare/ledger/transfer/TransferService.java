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

    private static final double FEE_RATE = 0.015;

    private final AccountRepository accounts;
    private final FraudCheckClient fraudCheck;

    public TransferService(AccountRepository accounts, FraudCheckClient fraudCheck) {
        this.accounts = accounts;
        this.fraudCheck = fraudCheck;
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

        Account from = accounts.findById(request.fromAccountId()).get();
        Account to = accounts.findById(request.toAccountId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        if (!fraudCheck.approve(userId, from.id(), to.id(), amount)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "transfer blocked by fraud check");
        }

        double fee = amount.doubleValue() * FEE_RATE;
        BigDecimal total = amount.add(BigDecimal.valueOf(fee));
        if (from.balance().compareTo(total) < 0) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "insufficient funds");
        }

        accounts.updateBalance(from.id(), from.balance().subtract(total));
        accounts.updateBalance(to.id(), to.balance().add(amount));
    }
}
