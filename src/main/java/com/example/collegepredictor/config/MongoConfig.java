package com.example.collegepredictor.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Configuration
public class MongoConfig {
  @Bean
  public MongoCustomConversions mongoCustomConversions() {
    return new MongoCustomConversions(List.of(new StringToIntegerConverter()));
  }

  static class StringToIntegerConverter implements Converter<String, Integer> {
    private static final Pattern INTEGER_PATTERN = Pattern.compile("-?\\d+");

    @Override
    public Integer convert(String source) {
      if (source == null || source.isBlank()) {
        return null;
      }
      Matcher matcher = INTEGER_PATTERN.matcher(source.trim());
      if (!matcher.find()) {
        return null;
      }
      try {
        return Integer.valueOf(matcher.group());
      } catch (NumberFormatException ex) {
        return null;
      }
    }
  }
}
