package com.example.collegepredictor.config;

import com.example.collegepredictor.college.College;
import com.example.collegepredictor.college.CollegeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {
  @Bean
  CommandLineRunner seed(CollegeRepository repo) {
    return args -> {
      if (repo.count() == 0) {
        repo.save(new College(null, "Tech University", "Boston", "MA", 92.5, "CS"));
        repo.save(new College(null, "Lakeside Institute", "Chicago", "IL", 88.0, "ECE"));
        repo.save(new College(null, "Coastal College", "San Diego", "CA", 85.0, "ME"));
      }
    };
  }
}
