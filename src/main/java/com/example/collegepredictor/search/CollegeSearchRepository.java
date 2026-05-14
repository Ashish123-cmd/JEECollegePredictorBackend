package com.example.collegepredictor.search;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface CollegeSearchRepository extends JpaRepository<CollegeSearch, Long> {
  @Query("""
    SELECT c FROM CollegeSearch c
    WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :q, '%'))
       OR LOWER(c.course) LIKE LOWER(CONCAT('%', :q, '%'))
       OR LOWER(c.quota) LIKE LOWER(CONCAT('%', :q, '%'))
       OR LOWER(c.gender) LIKE LOWER(CONCAT('%', :q, '%'))
       OR LOWER(c.examType) LIKE LOWER(CONCAT('%', :q, '%'))
  """)
  List<CollegeSearch> search(String q);
}
