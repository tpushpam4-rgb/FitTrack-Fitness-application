package com.example.FitnessTacker.dao;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Small direct-JDBC data-access example. JdbcTemplate executes parameterized
 * SQL through the configured MySQL JDBC driver.
 */
@Repository
@RequiredArgsConstructor
public class ActivityJdbcDao {
    private final JdbcTemplate jdbcTemplate;

    public long countActivitiesForUser(String userId) {
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM activity WHERE user_id = ?",
                Long.class,
                userId);
        return count == null ? 0L : count;
    }
}
