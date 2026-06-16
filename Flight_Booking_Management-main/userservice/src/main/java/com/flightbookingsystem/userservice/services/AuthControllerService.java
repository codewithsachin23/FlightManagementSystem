package com.flightbookingsystem.userservice.services;

import com.flightbookingsystem.userservice.exception.InvalidTokenException;
import com.flightbookingsystem.userservice.exception.UserAlreadyExistsException;
import com.flightbookingsystem.userservice.exception.UserNotFoundException;
import com.flightbookingsystem.userservice.model.AuthenticationResponse;
import com.flightbookingsystem.userservice.model.Roles;
import com.flightbookingsystem.userservice.model.Token;
import com.flightbookingsystem.userservice.model.Users;
import com.flightbookingsystem.userservice.repository.TokenRepository;
import com.flightbookingsystem.userservice.repository.UsersRepository;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
@RequiredArgsConstructor
@Service
@Slf4j
public class AuthControllerService {
    @Autowired
    private UsersRepository usersRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JWTService jwtService;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private TokenRepository tokenRepository;

    public AuthenticationResponse registerUser(Users user) throws UserAlreadyExistsException{
        log.info("Attempting registration for email: {}", user.getEmail());
        if(usersRepository.existsByEmail(user.getEmail())){
            log.warn("Registration failed — user already exists with email: {}", user.getEmail());
            throw new UserAlreadyExistsException("User already exist for Email: "+user.getEmail());
        }else {
            log.debug("Encoding password and saving user: {}", user.getEmail());
            Users users = new Users();
            users.setFullName(user.getFullName());
            users.setEmail(user.getEmail());
            users.setPassword(passwordEncoder.encode(user.getPassword()));
            users.setRole(Roles.PASSENGER);

            users = usersRepository.save(users);

            String accessToken = jwtService.generateAccessToken(users);
            String refreshToken = jwtService.generateRefreshToken(users);

            saveUserToken(accessToken, refreshToken, users);
            log.info("User registered successfully: {}", users.getEmail());
            return new AuthenticationResponse(accessToken, refreshToken, "User registration was successful",users.getId(),users.getFullName(),users.getEmail());
        }
}
    @PostConstruct
    public void createAdminIfNotExist() {
        if (usersRepository.countByRole(Roles.ADMIN) == 0) {
            // Create an admin user
            Users admin = new Users();
            admin.setFullName("Admin Sachin Shukla");
            admin.setEmail("admin@gmail.com");
            admin.setPassword(passwordEncoder.encode("Admin@2003"));
            // Set the role to ADMIN
            admin.setRole(Roles.ADMIN);

            // Save the admin user in the database
            usersRepository.save(admin);
        }
    }
    public AuthenticationResponse authenticate(Users request) throws UserNotFoundException {
        log.info("Authenticating user with email: {}", request.getEmail());
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        Users user = usersRepository.findByEmail(request.getEmail()).orElseThrow(()-> new UserNotFoundException("User Not exists with email: "+ request.getEmail()));
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        revokeAllTokenByUser(user);
        saveUserToken(accessToken, refreshToken, user);
        log.info("User login successful: {}", user.getEmail());

        return new AuthenticationResponse(accessToken, refreshToken, "User login was successful",user.getId(),user.getFullName(),user.getEmail());

    }
    private void revokeAllTokenByUser(Users user) {
        List<Token> validTokens = tokenRepository.findAllAccessTokensByUser(user.getId());
        if(validTokens.isEmpty()) {
            return;
        }

        validTokens.forEach(t-> {
            t.setLoggedOut(true);
        });
        log.info("All previous tokens marked as logged out for user: {}", user.getEmail());
        tokenRepository.saveAll(validTokens);
    }
    private void saveUserToken(String accessToken, String refreshToken, Users user) {
        Token token = new Token();
        token.setAccessToken(accessToken);
        token.setRefreshToken(refreshToken);
        token.setLoggedOut(false);
        token.setUser(user);
        log.debug("Token saved for user: {}", user.getEmail());
        tokenRepository.save(token);
    }

    public ResponseEntity refreshToken (HttpServletRequest request, HttpServletResponse response) throws InvalidTokenException {
        // extract the token from authorization header
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new InvalidTokenException("Missing or malformed Authorization header");

        }

        String token = authHeader.substring(7);

        // extract username from token
        String email = jwtService.extractUsername(token);

        // check if the user exist in database
        Users user = usersRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("No user found for email: " + email));
        // check if the token is valid
        if (!jwtService.isValidRefreshToken(token, user)) {
            throw new InvalidTokenException("Invalid or expired refresh token");
        } else {
            // generate access token
            String accessToken = jwtService.generateAccessToken(user);
            String refreshToken = jwtService.generateRefreshToken(user);

            revokeAllTokenByUser(user);
            saveUserToken(accessToken, refreshToken, user);

            return new ResponseEntity(new AuthenticationResponse(accessToken, refreshToken, "New token generated",user.getId(),user.getFullName(),user.getEmail()),HttpStatus.OK);
        }

    }


    public List<Users> getAllUser() {
        return usersRepository.findAll();
    }

    public Users getProfileByEmail(String email) {
        return usersRepository.findByEmail(email).get();
    }

}
