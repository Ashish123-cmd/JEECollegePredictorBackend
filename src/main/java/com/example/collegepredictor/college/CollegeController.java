package com.example.collegepredictor.college;

import com.example.collegepredictor.search.SearchSyncService;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.regex.Pattern;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/colleges")
public class CollegeController {
  private final CollegeRepository repo;
  private final SearchSyncService sync;
  private final MongoTemplate mongo;

  public CollegeController(CollegeRepository repo, SearchSyncService sync, MongoTemplate mongo) {
    this.repo = repo;
    this.sync = sync;
    this.mongo = mongo;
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
      existing.setCourse(c.getCourse());
      existing.setQuota(c.getQuota());
      existing.setCategory(c.getCategory());
      existing.setGender(c.getGender());
      existing.setExamType(c.getExamType());
      existing.setOpeningRank(c.getOpeningRank());
      existing.setClosingRank(c.getClosingRank());
      College saved = repo.save(existing);
      sync.upsertToH2(saved);
      return ResponseEntity.ok(saved);
    }).orElse(ResponseEntity.notFound().build());
  }

  @PostMapping("/predict")
  public List<PredictionResult> predict(@RequestBody PredictRequest request) {
    int rank = request.getRank() == null || request.getRank() <= 0 ? 1 : request.getRank();

    Query query = new Query();
    if (request.getCategory() != null && !request.getCategory().isBlank()) {
      String requestedCategory = request.getCategory().trim();
      if (requestedCategory.endsWith(" (PwD)")) {
        String baseCategory = requestedCategory.replace(" (PwD)", "").trim();
        query.addCriteria(new Criteria().orOperator(
            Criteria.where("category").regex("^" + Pattern.quote(requestedCategory) + "$", "i"),
            Criteria.where("category").regex("^" + Pattern.quote(baseCategory) + "$", "i")
        ));
      } else {
        query.addCriteria(Criteria.where("category").regex("^" + Pattern.quote(requestedCategory) + "$", "i"));
      }
    }
    if (request.getGender() != null && !request.getGender().isBlank()) {
      query.addCriteria(Criteria.where("gender").regex("^" + Pattern.quote(request.getGender().trim()) + "$", "i"));
    }
    if (request.getExamType() != null && !request.getExamType().isBlank()) {
      query.addCriteria(Criteria.where("examType").regex("^" + Pattern.quote(request.getExamType().trim()) + "$", "i"));
    }

    List<Document> docs = mongo.find(query, Document.class, "colleges");
    return docs.stream()
        .filter(doc -> rankMatches(doc.get("openingRank"), doc.get("closingRank"), rank))
        .map(doc -> new PredictionResult(
            toStringId(doc.get("_id")),
            doc.getString("name"),
            doc.getString("course"),
            doc.getString("quota"),
            doc.getString("gender"),
            doc.getString("examType"),
            toInteger(doc.get("openingRank")),
            toInteger(doc.get("closingRank")),
            getStatus(toInteger(doc.get("closingRank")), rank)
        ))
        .toList();
  }

  private static boolean rankMatches(Object openingValue, Object closingValue, int rank) {
    int opening = toInteger(openingValue);
    int closing = toInteger(closingValue);
    return opening > 0 && closing > 0 && opening <= rank && rank <= closing;
  }

  private static int toInteger(Object value) {
    if (value == null) {
      return -1;
    }
    if (value instanceof Number number) {
      return number.intValue();
    }
    String text = value.toString().trim();
    if (text.endsWith("P") || text.endsWith("p")) {
      text = text.substring(0, text.length() - 1).trim();
    }
    try {
      return Integer.parseInt(text);
    } catch (NumberFormatException e) {
      return -1;
    }
  }

  private static String toStringId(Object value) {
    if (value == null) {
      return null;
    }
    if (value instanceof ObjectId oid) {
      return oid.toHexString();
    }
    return value.toString();
  }

  private String getStatus(Integer closingRank, int adjustedRank) {
    if (closingRank == null) {
      return "Unknown";
    }
    if (closingRank >= adjustedRank * 1.2) {
      return "Safe";
    }
    if (closingRank >= adjustedRank * 0.9) {
      return "Good Chance";
    }
    if (closingRank >= adjustedRank * 0.75) {
      return "Borderline";
    }
    return "Reach";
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
