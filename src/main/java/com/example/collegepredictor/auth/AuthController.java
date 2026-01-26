package com.example.collegepredictor.auth;

import com.example.collegepredictor.auth.dto.AuthResponse;
import com.example.collegepredictor.auth.dto.LoginRequest;
import com.example.collegepredictor.auth.dto.RegisterRequest;
import com.example.collegepredictor.user.User;
import com.example.collegepredictor.user.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final UserRepository userRepo;
  private final JwtService jwt;

  public AuthController(UserRepository userRepo, JwtService jwt) {
    this.userRepo = userRepo;
    this.jwt = jwt;
  }

  @PostMapping("/register")
  public ResponseEntity<?> register(@RequestBody @Validated RegisterRequest req) {
    if (userRepo.existsByEmail(req.getEmail())) {
      return ResponseEntity.badRequest().body("Email already exists");
    }
    User u = new User();
    u.setEmail(req.getEmail());
    u.setFullName(req.getFullName());
    u.setPasswordHash(BCrypt.hashpw(req.getPassword(), BCrypt.gensalt()));
    userRepo.save(u);
    String token = jwt.generate(req.getEmail());
    return ResponseEntity.ok(new AuthResponse(token, req.getEmail(), req.getFullName()));
  }

  @PostMapping("/login")
  public ResponseEntity<?> login(@RequestBody @Validated LoginRequest req) {
    return userRepo.findByEmail(req.getEmail())
      .filter(u -> BCrypt.checkpw(req.getPassword(), u.getPasswordHash()))
      .<ResponseEntity<?>>map(u -> ResponseEntity.ok(new AuthResponse(jwt.generate(u.getEmail()), u.getEmail(), u.getFullName())))
      .orElse(ResponseEntity.status(401).body("Invalid credentials"));
  }
}
