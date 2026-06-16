package com.flightbookingsystem.userservice.services;

import com.flightbookingsystem.userservice.model.Users;
import com.flightbookingsystem.userservice.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
@RequiredArgsConstructor
@Service
public class UserDetailsImpl implements UserDetailsService {
    @Autowired
    private UsersRepository usersRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
      return usersRepository.findByEmail(email).orElseThrow(()->new UsernameNotFoundException("User not found"));
    }


//    // Check if the entered email is "admin"
//        if ("admin".equals(email)) {
//        return User.builder()
//                .username("admin")
//                .password(passwordEncoder.encode("admin123")) // Admin password (change it securely)
//                .authorities(List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))) // Assign admin role
//                .build();
//    }

}
