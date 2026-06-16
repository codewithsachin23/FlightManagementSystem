package com.flightbookingsystem.bookingservice.config;

import com.flightbookingsystem.bookingservice.filter.JwtFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Autowired
private JwtFilter jwtFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**","/actuator/health","actuator/circuitbreaker","/bookings/success").permitAll()
                        .requestMatchers( "/bookings/viewAllBooking/**").hasRole("ADMIN")
                        .requestMatchers( "/bookings/searchBooking/**", "/bookings/**", "/bookings/bookingCancel/**","/bookings/updateCheckInStatus/**").hasRole("PASSENGER")
                        .requestMatchers("/bookings/getBookingByUser/**").hasAnyRole("ADMIN", "PASSENGER")
                        .anyRequest().authenticated()
                )
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .formLogin(form -> form.disable())
                .httpBasic(httpBasic -> httpBasic.disable());

        return http.build();
    }

}
