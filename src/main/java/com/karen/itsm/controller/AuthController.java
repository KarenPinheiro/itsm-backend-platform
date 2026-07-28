package com.karen.itsm.controller;

import com.karen.itsm.dto.AuthResponseDto;
import com.karen.itsm.dto.LoginRequestDto;
import com.karen.itsm.dto.UserRequestDto;
import com.karen.itsm.dto.UserResponseDto;
import com.karen.itsm.security.CustomUserDetails;
import com.karen.itsm.security.JwtService;
import com.karen.itsm.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserService userService;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtService jwtService,
                          UserService userService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userService = userService;
    }

    // Reuses the existing UserService.createUser() - same duplicate-check
    // and password-hashing logic as before, just exposed under /auth now.
    @PostMapping("/register")
    public UserResponseDto register(@Valid @RequestBody UserRequestDto dto) {
        return userService.createUser(dto);
    }

    @PostMapping("/login")
    public AuthResponseDto login(@Valid @RequestBody LoginRequestDto dto) {

        // Delegates to Spring Security's AuthenticationManager, which uses
        // the DaoAuthenticationProvider configured in SecurityConfig -
        // that provider loads the user via CustomUserDetailsService and
        // checks the password using PasswordEncoder.matches(). Throws
        // BadCredentialsException automatically on a wrong password,
        // which GlobalExceptionHandler converts to a clean 401.
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword())
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(userDetails);

        return new AuthResponseDto(
                token,
                userDetails.getUsername(),
                userDetails.getUser().getRole().name()
        );
    }
}