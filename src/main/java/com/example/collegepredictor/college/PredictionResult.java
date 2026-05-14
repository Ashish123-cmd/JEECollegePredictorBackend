package com.example.collegepredictor.college;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PredictionResult {
  private String id;
  private String name;
  private String course;
  private String quota;
  private String gender;
  private String examType;
  private Integer openingRank;
  private Integer closingRank;
  private String status;
}
