package com.klu.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.klu.entity.User;
import com.klu.repo.UserRepo;

import io.jsonwebtoken.JwtException;

@Service
public class UserService {

    @Autowired
    UserRepo repo;

    @Autowired
    JWTService jwtService;

    // Signup
    public Object signupService(User u1) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = repo.findByUsername(u1.getUsername());

            if (user != null) {
                response.put("code", 501);
                response.put("message", "User already exists");
            } else {
                u1.setRole(1);
                repo.save(u1);
                response.put("code", 200);
                response.put("message", "User Registered Successfully");
            }
            return response;

        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", e.getMessage());
            return response;
        }
    }

    // Signin - returns a JWT
    public Object signinService(Map<String, String> u1) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = repo.findByUsername(u1.get("username"));

            if (user == null || !user.getPassword().equals(u1.get("password"))) {
                response.put("code", 401);
                response.put("message", "Authentication Failed");
            } else {
                response.put("code", 200);
                response.put("message", "Login Successful");
                response.put("jwt", jwtService.generateJWT(
                        user.getUsername(), user.getRole(), user.getId()));
            }
            return response;

        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", e.getMessage());
            return response;
        }
    }

    // Validate - other services (e.g. sensor-service) can call this
    public Object validateService(String authHeader) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                response.put("code", 401);
                response.put("message", "Missing or malformed Authorization header");
                return response;
            }
            String token = authHeader.substring(7);
            response.put("code", 200);
            response.putAll(jwtService.validateJWT(token));
            return response;

        } catch (JwtException e) {
            response.put("code", 401);
            response.put("message", "Token Invalid or Expired");
            return response;
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", e.getMessage());
            return response;
        }
    }
}