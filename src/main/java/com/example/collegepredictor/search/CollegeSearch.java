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
  private String city;
  private String state;
  private String stream;
  private Double avgCutoff;
}
