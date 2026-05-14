package com.example.collegepredictor.search;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "college_search")
@Data
public class CollegeSearch {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String mongoId;
  private String name;
  private String course;
  private String quota;
  private String category;
  private String gender;
  private String examType;
  private Integer openingRank;
  private Integer closingRank;
}
