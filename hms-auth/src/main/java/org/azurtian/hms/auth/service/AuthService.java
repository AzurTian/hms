package org.azurtian.hms.auth.service;

import org.azurtian.hms.common.enums.OperationType;
import org.azurtian.hms.common.exception.UnauthenticatedException;
import org.azurtian.hms.framework.audit.AuditRecorder;
import org.azurtian.hms.framework.security.HmsUserDetails;
import org.azurtian.hms.framework.security.JwtService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class AuthService {
    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final StringRedisTemplate redisTemplate;
    private final AuditRecorder auditRecorder;

    public AuthService(UserDetailsService userDetailsService, PasswordEncoder passwordEncoder, JwtService jwtService,
                       StringRedisTemplate redisTemplate, AuditRecorder auditRecorder) {
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.redisTemplate = redisTemplate;
        this.auditRecorder = auditRecorder;
    }

    public LoginResult login(String username, String password) {
        HmsUserDetails user = (HmsUserDetails) userDetailsService.loadUserByUsername(username);
        if (!user.isEnabled() || !passwordEncoder.matches(password, user.getPassword())) {
            auditRecorder.record(OperationType.LOGIN, username, "login failed", false);
            throw new UnauthenticatedException("Invalid username or password");
        }
        String token = jwtService.issue(user.currentUser().id(), user.currentUser().username());
        try {
            redisTemplate.opsForValue().set("hms:token:" + user.currentUser().id(), token, Duration.ofHours(12));
        } catch (RuntimeException ignored) {
            // Local development can run without Redis; Docker production persists tokens in Redis.
        }
        auditRecorder.record(OperationType.LOGIN, username, "login success", true);
        return new LoginResult(token, user.currentUser());
    }

    public void logout(Long userId) {
        try {
            redisTemplate.delete("hms:token:" + userId);
        } catch (RuntimeException ignored) {
        }
        auditRecorder.record(OperationType.LOGOUT, "user:" + userId, "logout", true);
    }
}
