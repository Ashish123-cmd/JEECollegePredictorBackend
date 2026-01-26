package com.example.collegepredictor.search;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/search")
public class SearchController {
  private final CollegeSearchRepository searchRepo;

  public SearchController(CollegeSearchRepository searchRepo) {
    this.searchRepo = searchRepo;
  }

  @GetMapping
  public List<CollegeSearch> search(@RequestParam(value = "q", required = false) String q) {
    return searchRepo.search(q == null ? "" : q.trim());
  }
}
