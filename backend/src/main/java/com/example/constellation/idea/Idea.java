package com.example.constellation.idea;

import java.time.OffsetDateTime;

public record Idea(
        long id,
        String title,
        String note,
        String category,
        String mood,
        int priority,
        String status,
        OffsetDateTime createdAt
) {
}
