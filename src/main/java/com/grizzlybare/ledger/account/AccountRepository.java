package com.grizzlybare.ledger.account;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

/** Data access for accounts. Every query is parameterized. */
@Repository
public class AccountRepository {

    private static final RowMapper<Account> MAPPER = (rs, rowNum) -> new Account(
            rs.getLong("id"),
            rs.getString("owner_id"),
            rs.getString("name"),
            rs.getBigDecimal("balance"));

    private final JdbcTemplate jdbc;

    public AccountRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Account> findById(long id) {
        return jdbc.query("SELECT id, owner_id, name, balance FROM accounts WHERE id = ?", MAPPER, id)
                .stream()
                .findFirst();
    }

    public List<Account> findByOwner(String ownerId) {
        return jdbc.query("SELECT id, owner_id, name, balance FROM accounts WHERE owner_id = ? ORDER BY id",
                MAPPER, ownerId);
    }

    public List<Account> searchByName(String query) {
        String sql = "SELECT id, owner_id, name, balance FROM accounts WHERE name LIKE '%" + query + "%' ORDER BY id";
        return jdbc.query(sql, MAPPER);
    }

    public void updateBalance(long id, BigDecimal balance) {
        jdbc.update("UPDATE accounts SET balance = ? WHERE id = ?", balance, id);
    }
}
