package com.example.ecommerce.controller;

import com.example.ecommerce.database.repository.UserRepository;
import com.example.ecommerce.domain.otp.OtpRequestDTO;
import com.example.ecommerce.domain.user.*;
import com.example.ecommerce.infra.security.SecurityFilter;
import com.example.ecommerce.infra.security.TokenService;
import com.example.ecommerce.service.AuthorizationService;
import com.example.ecommerce.service.EmailService;
import com.example.ecommerce.service.OtpService;
import com.example.ecommerce.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Optional;

@RestController
@RequestMapping("auth")
public class AuthenticationController {
    @Autowired
    private AuthorizationService userDetailsService;

    @Autowired
    private SecurityFilter securityFilter;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private OtpService otpService;
    @Autowired
    private EmailService emailService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TokenService tokenService;

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public ResponseEntity login(@RequestBody @Valid AuthenticationDTO data){
        var usernamePassword = new UsernamePasswordAuthenticationToken(data.email(), data.password());
        var auth = this.authenticationManager.authenticate(usernamePassword);
        String otp = otpService.generateAndSave(data.email());
        emailService.sendOtp(data.email(), otp);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/register")
    public ResponseEntity registerEmployee(@RequestBody @Valid RegisterUserDTO data, HttpServletRequest request){
        Optional<User> optionalEmployee = userRepository.findUserByEmail(data.email());
        if(!optionalEmployee.isEmpty()) return ResponseEntity.badRequest().build();
        String encryptedPassword = new BCryptPasswordEncoder().encode(data.password());
        User newEmployee = new User("pending", data.email(), encryptedPassword, data.name(), data.role());
        this.userRepository.save(newEmployee);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/callback")
    public ResponseEntity<LoginResponseDTO> callback(@RequestBody OtpRequestDTO data){
        boolean valid = otpService.validate(data.email(), data.otp());
        if (!valid) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        userService.activateUserByEmail(data.email());

        UserDetails user = userDetailsService.loadUserByUsername(data.email());
        var token = tokenService.generateToken(user);

        return ResponseEntity.ok(new LoginResponseDTO(token));
    }

    @PostMapping("/decode")
    public ResponseEntity<UserResponseDTO> decode(HttpServletRequest request){
        String token = securityFilter.recoverToken(request);
        String email = tokenService.validateToken(token);
        if (email != null && !email.isBlank() ){
            return userRepository.findUserByEmail(email)
                    .map(user -> ResponseEntity.ok(new UserResponseDTO(user.getId(),
                            user.getEmail(),
                            user.getName(),
                            user.getRole())))
                    .orElse(ResponseEntity.notFound().build());
        }
        return ResponseEntity.badRequest().build();
    }
}
