package com.example.constellation.idea;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;

@Repository
public class IdeaRepository {
    private final JdbcTemplate jdbcTemplate;

    public IdeaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Idea> findAll() {
        return jdbcTemplate.query("""
                SELECT id, title, note, category, mood, priority, status, created_at
                FROM ideas
                ORDER BY created_at DESC
                """, new IdeaMapper());
    }

    public Idea create(CreateIdeaRequest request) {
        return jdbcTemplate.queryForObject("""
                INSERT INTO ideas (title, note, category, mood, priority)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id, title, note, category, mood, priority, status, created_at
                """, new IdeaMapper(),
                request.title().trim(),
                request.note().trim(),
                normalize(request.category(), "General"),
                normalize(request.mood(), "Curious"),
                request.priority());
    }

    public Idea updateStatus(long id, String status) {
        return jdbcTemplate.queryForObject("""
                UPDATE ideas
                SET status = ?
                WHERE id = ?
                RETURNING id, title, note, category, mood, priority, status, created_at
                """, new IdeaMapper(), normalize(status, "SEED"), id);
    }

    public int delete(long id) {
        return jdbcTemplate.update("DELETE FROM ideas WHERE id = ?", id);
    }

    private String normalize(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value.trim();
    }

    private static final class IdeaMapper implements RowMapper<Idea> {
        @Override
        public Idea mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new Idea(
                    rs.getLong("id"),
                    rs.getString("title"),
                    rs.getString("note"),
                    rs.getString("category"),
                    rs.getString("mood"),
                    rs.getInt("priority"),
                    rs.getString("status"),
                    rs.getObject("created_at", OffsetDateTime.class)
            );
        }
    }
}
