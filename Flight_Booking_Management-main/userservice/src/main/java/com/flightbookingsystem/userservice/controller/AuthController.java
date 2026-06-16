package com.flightbookingsystem.userservice.controller;

import com.flightbookingsystem.userservice.model.AuthenticationResponse;
import com.flightbookingsystem.userservice.model.Users;
import com.flightbookingsystem.userservice.model.ValidationResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.User;
import com.flightbookingsystem.userservice.services.AuthControllerService;
import com.flightbookingsystem.userservice.services.JWTService;
import com.flightbookingsystem.userservice.services.UserDetailsImpl;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
public class AuthController {
    @Autowired
   private AuthControllerService authControllerService;

    @Autowired
    private JWTService jwtService;

    @Autowired
    private UserDetailsImpl userDetailService;

    @PostMapping("/signup")
    public ResponseEntity<AuthenticationResponse> register(@Valid @RequestBody Users request) {
        log.info("Signup request received for user: {}", request.getUsername());
        return ResponseEntity.ok(authControllerService.registerUser(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(
           @RequestBody Users request
    ) {
        log.info("Login request received for user: {}", request.getUsername());
        return ResponseEntity.ok(authControllerService.authenticate(request));
    }

    @PostMapping("/refresh_token")
    public ResponseEntity refreshToken(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        log.info("Token refresh request received.");
        return authControllerService.refreshToken(request, response);
    }
    // UserController in UserService
    @GetMapping("/validate")
    public ResponseEntity<ValidationResponse> validateToken(@RequestHeader("Authorization") String token) {
        log.debug("Token validation initiated.");
        String jwt = token.substring(7);
        String username = jwtService.extractUsername(jwt);
        String role = jwtService.extractRole(jwt);
        log.debug("Extracted username: {}, role: {}", username, role);

        if (jwtService.isValid(jwt, new User(username, "", List.of(new SimpleGrantedAuthority("ROLE_" + role))))) {
            log.info("Token validated successfully for user: {}", username);
            return ResponseEntity.ok(new ValidationResponse(username, role));
        } else {
            log.warn("Token validation failed for user: {}", username);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

    }
    @GetMapping("/getAllUser")
    public ResponseEntity<List<Users>> getAllUser(){
        return new ResponseEntity<>(authControllerService.getAllUser(),HttpStatus.OK);
    }
    @GetMapping("/getProfileByEmail/{email}")
    public ResponseEntity<Users>getProfileByEmail(@PathVariable String email){
        return new ResponseEntity<>(authControllerService.getProfileByEmail(email),HttpStatus.OK);
    }

}
