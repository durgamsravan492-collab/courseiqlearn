package com.courseiqlearn.dlq;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/dlq")
public class DlqController {
    private final DlqRepository repository;

    public DlqController(DlqRepository repository) { this.repository = repository; }

    @GetMapping
    public List<DlqEntry> list() { return repository.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<DlqEntry> get(@PathVariable String id) {
        Optional<DlqEntry> e = repository.findById(id);
        return e.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        if (!repository.existsById(id)) return ResponseEntity.notFound().build();
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

