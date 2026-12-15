package com.grizzlybare.ledger.account;

import java.math.BigDecimal;

/** A customer account. Money is always BigDecimal, never float or double. */
public record Account(long id, String ownerId, String name, BigDecimal balance) {
}
