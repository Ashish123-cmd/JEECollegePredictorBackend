package com.example.collegepredictor.college;

import com.example.collegepredictor.search.SearchSyncService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/colleges")
public class CollegeController {
  private final CollegeRepository repo;
  private final SearchSyncService sync;

  public CollegeController(CollegeRepository repo, SearchSyncService sync) {
    this.repo = repo;
    this.sync = sync;
  }

  @GetMapping
  public List<College> list() {
    return repo.findAll();
  }

  @PostMapping
  public ResponseEntity<College> create(@RequestBody College c) {
    College saved = repo.save(c);
    sync.upsertToH2(saved);
    return ResponseEntity.ok(saved);
  }

  @PutMapping("/{id}")
  public ResponseEntity<College> update(@PathVariable String id, @RequestBody College c) {
    return repo.findById(id).map(existing -> {
      existing.setName(c.getName());
      existing.setCity(c.getCity());
      existing.setState(c.getState());
      existing.setStream(c.getStream());
      existing.setAvgCutoff(c.getAvgCutoff());
      College saved = repo.save(existing);
      sync.upsertToH2(saved);
      return ResponseEntity.ok(saved);
    }).orElse(ResponseEntity.notFound().build());
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<?> delete(@PathVariable String id) {
    if (repo.existsById(id)) {
      repo.deleteById(id);
      sync.deleteFromH2ByMongoId(id);
      return ResponseEntity.noContent().build();
    }
    return ResponseEntity.notFound().build();
  }
}
