package com.example.constellation.idea;

public record CreateIdeaRequest(
        String title,
        String note,
        String category,
        String mood,
        int priority
) {
}
