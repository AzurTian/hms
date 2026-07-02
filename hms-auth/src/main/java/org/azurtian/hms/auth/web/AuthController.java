package org.azurtian.hms.auth.web;

import org.azurtian.hms.auth.service.AuthService;
import org.azurtian.hms.common.api.ApiResponse;
import org.azurtian.hms.framework.security.CurrentUserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Authentication entrypoints shared by the admin console and staff workbench.
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Login and logout APIs")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Login", description = "Authenticates a user and returns a JWT plus the resolved current-user payload.")
    public ApiResponse<?> login(@RequestBody @Valid LoginRequest request) {
        return ApiResponse.ok(authService.login(request.username(), request.password()));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout", description = "Invalidates the current user's token where Redis-backed session state is available.")
    public ApiResponse<?> logout() {
        authService.logout(CurrentUserContext.requiredUserId());
        return ApiResponse.ok();
    }

    @Schema(name = "LoginRequest", description = "Credentials used by the management console and staff workbench.")
    public record LoginRequest(
            @Schema(description = "Login username or seeded account name.", example = "manager")
            @NotBlank String username,
            @Schema(description = "Plain-text password submitted over HTTPS.", example = "Manager@123")
            @NotBlank String password
    ) {
    }
}
