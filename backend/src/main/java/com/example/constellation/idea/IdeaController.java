package com.example.constellation.idea;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class IdeaController {
    private final IdeaRepository repository;

    public IdeaController(IdeaRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ready");
    }

    @GetMapping("/ideas")
    public List<Idea> ideas() {
        return repository.findAll();
    }

    @PostMapping("/ideas")
    public ResponseEntity<Idea> create(@RequestBody CreateIdeaRequest request) {
        validateCreateRequest(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.create(request));
    }

    @PatchMapping("/ideas/{id}/status")
    public Idea updateStatus(@PathVariable long id, @RequestBody UpdateStatusRequest request) {
        if (request == null || request.status() == null || request.status().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status is required.");
        }
        try {
            return repository.updateStatus(id, request.status());
        } catch (Exception ignored) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Idea not found.");
        }
    }

    @DeleteMapping("/ideas/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        return repository.delete(id) == 0
                ? ResponseEntity.notFound().build()
                : ResponseEntity.noContent().build();
    }

    private void validateCreateRequest(CreateIdeaRequest request) {
        if (request == null || isBlank(request.title()) || isBlank(request.note())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title and note are required.");
        }
        if (request.priority() < 1 || request.priority() > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Priority must be between 1 and 5.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
