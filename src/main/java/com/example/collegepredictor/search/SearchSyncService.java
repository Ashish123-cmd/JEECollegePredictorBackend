package com.example.collegepredictor.search;

import com.example.collegepredictor.college.College;
import com.example.collegepredictor.college.CollegeRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SearchSyncService {
  private final CollegeRepository mongoRepo;
  private final CollegeSearchRepository h2Repo;

  public SearchSyncService(CollegeRepository mongoRepo, CollegeSearchRepository h2Repo) {
    this.mongoRepo = mongoRepo;
    this.h2Repo = h2Repo;
  }

  @PostConstruct
  @Transactional
  public void warmUpIndex() {
    h2Repo.deleteAll();
    mongoRepo.findAll().forEach(this::upsertToH2);
  }

  @Transactional
  public void upsertToH2(College c) {
    CollegeSearch s = new CollegeSearch();
    s.setMongoId(c.getId());
    s.setName(c.getName());
    s.setCourse(c.getCourse());
    s.setQuota(c.getQuota());
    s.setCategory(c.getCategory());
    s.setGender(c.getGender());
    s.setExamType(c.getExamType());
    s.setOpeningRank(c.getOpeningRank());
    s.setClosingRank(c.getClosingRank());
    h2Repo.save(s);
  }

  @Transactional
  public void deleteFromH2ByMongoId(String mongoId) {
    h2Repo.findAll().stream()
        .filter(cs -> mongoId.equals(cs.getMongoId()))
        .forEach(cs -> h2Repo.deleteById(cs.getId()));
  }
}
