package com.example.collegepredictor.college;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PredictRequest {
  private Integer rank;
  private String category;
  private String gender;
  private String examType;
}
