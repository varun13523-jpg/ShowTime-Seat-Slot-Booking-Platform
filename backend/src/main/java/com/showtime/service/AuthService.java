package com.showtime.service;

import com.showtime.dto.Dtos.*;
import com.showtime.entity.User;
import com.showtime.exception.BusinessException;
import com.showtime.repository.UserRepo;
import com.showtime.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepo users;
    private final PasswordEncoder encoder;
    private final JwtUtil jwt;

    public AuthRes register(RegisterReq r) {
        String email = r.email().trim().toLowerCase();
        if (users.existsByEmail(email)) throw new BusinessException(HttpStatus.CONFLICT, "Email already registered");
        User u = new User();
        u.setName(r.name().trim());
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(r.password()));
        u.setRole("USER");
        users.save(u);
        return new AuthRes(jwt.generate(u), u.getName(), u.getRole());
    }

    public AuthRes login(LoginReq r) {
        User u = users.findByEmail(r.email().trim().toLowerCase())
                .filter(x -> encoder.matches(r.password(), x.getPasswordHash()))
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "Invalid email or password")); // generic message
        return new AuthRes(jwt.generate(u), u.getName(), u.getRole());
    }
}
