package com.example.collegepredictor.college;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document("colleges")
public class College {
  @Id
  private String id;
  private String name;
  private String course;
  private String quota;
  private String category;
  private String gender;
  private String examType;
  private Integer openingRank;
  private Integer closingRank;
}
