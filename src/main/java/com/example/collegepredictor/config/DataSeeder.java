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
        repo.save(new College(null, "IIT Bombay", "Computer Science", "General", "General", "Co-ed", "JEE Main", 1, 10));
        repo.save(new College(null, "IIT Delhi", "Electrical Engineering", "OBC", "OBC", "Co-ed", "JEE Advanced", 11, 20));
        repo.save(new College(null, "IIT Madras", "Mechanical Engineering", "SC", "SC", "Co-ed", "JEE Main", 21, 30));
      }
    };
  }
}
