package org.dpp.backend.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.dpp.backend.user.AppUser;
import org.dpp.backend.user.RegisterRequestDto;
import org.dpp.backend.user.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    private final AuthenticationManager authenticationManager;
    private final UserService userService;

    // Speichert den SecurityContext in der HTTP-Session, damit der Login über diese Anfrage hinaus gilt.
    // Selbst mit new erzeugt, weil Spring dafür keine fertige Bean bereitstellt.
    private final SecurityContextRepository securityContextRepository =
            new HttpSessionSecurityContextRepository();

    public AuthController(AuthenticationManager authenticationManager, UserService userService, AuthService authService) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
        this.authService = authService;
    }

    @PostMapping("/login")
    public CurrentUserResponseDto login(@RequestBody
                                        @Valid
                                        LoginRequestDto loginRequestDto,
                                        HttpServletRequest httpServletRequest,
                                        HttpServletResponse httpServletResponse) {

        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                loginRequestDto.username(),
                loginRequestDto.password()
        );

        Authentication authentication = authenticationManager.authenticate(authToken);

        authService.recordLogin(authentication.getName());

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        // In der Session speichern; Spring setzt dabei das Cookie JSESSIONID,
        // damit die nächsten Anfragen den Benutzer wiedererkennen
        securityContextRepository.saveContext(context, httpServletRequest, httpServletResponse);

        return toCurrentUser(authentication.getName());
    }

    @GetMapping("/me")
    public CurrentUserResponseDto getCurrentUser(Authentication authentication) {
        return toCurrentUser(authentication.getName());
    }

    private CurrentUserResponseDto toCurrentUser(String username) {
        AppUser appUser = userService.getUserByUsername(username);

        return new CurrentUserResponseDto(appUser.username(), appUser.role(),
                appUser.email(), appUser.company(),
                appUser.accountStatus(), appUser.verificationStatus(),
                Boolean.TRUE.equals(appUser.mustChangePassword()));
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@RequestBody @Valid RegisterRequestDto registerRequestDto) {
        authService.register(registerRequestDto);
    }

    @PostMapping("/activate")
    public void activate(@RequestBody @Valid ActivateCodeRequestDto activateCodeRequestDto) {
        authService.activate(activateCodeRequestDto);
    }

    @PutMapping("/password")
    public void changePassword(Authentication authentication,
                               @RequestBody @Valid ChangePasswordRequestDto dto) {
        authService.changePassword(authentication.getName(), dto);
    }

    @PostMapping("/forgot-password")
    public void forgotPassword(@RequestBody @Valid ForgotPasswordRequestDto dto) {
        authService.requestPasswordReset(dto);
    }

    @PostMapping("/reset-password")
    public void resetPassword(@RequestBody @Valid ResetPasswordRequestDto dto) {
        authService.resetPassword(dto);
    }
}

