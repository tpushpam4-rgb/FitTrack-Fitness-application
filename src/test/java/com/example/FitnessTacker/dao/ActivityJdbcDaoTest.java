package com.example.FitnessTacker.dao;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActivityJdbcDaoTest {
    @Mock JdbcTemplate jdbcTemplate;
    @InjectMocks ActivityJdbcDao dao;

    @Test
    void countsOnlyTheRequestedUsersActivitiesUsingParameterizedSql() {
        when(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM activity WHERE user_id = ?", Long.class, "user-123"))
                .thenReturn(4L);

        assertEquals(4L, dao.countActivitiesForUser("user-123"));
        verify(jdbcTemplate).queryForObject(
                "SELECT COUNT(*) FROM activity WHERE user_id = ?", Long.class, "user-123");
    }
}
