package com.jobzey.auth.delegate;
import com.jobzey.auth.dto.LoginRequestDto;
import com.jobzey.auth.dto.LoginResponseDto;
import com.jobzey.auth.dto.UserRegistrationRequestDto;
import com.jobzey.auth.dto.UserRegistrationResponseDto;
import com.jobzey.auth.entity.AuthUserEntity;
import com.jobzey.auth.entity.RefreshTokenEntity;
import com.jobzey.auth.enums.UserStatusEnum;
import com.jobzey.auth.service.AuthUserService;
import com.jobzey.auth.service.EmailVerificationService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import com.jobzey.auth.security.CustomUserDetails;
import com.jobzey.auth.service.JwtService;
import com.jobzey.auth.service.RefreshTokenService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.Duration;
import java.util.UUID;
import java.time.OffsetDateTime;
import com.jobzey.auth.dto.RefreshTokenRequestDto;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Component
public class AuthServiceDelegateImp implements AuthServiceDelegate {
    private final AuthUserService authUserService;
    private final EmailVerificationService emailVerificationService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    @Value("${jwt.access-token-expiration}")
    private long accessTokenExpiration;

    public AuthServiceDelegateImp(AuthUserService authUserService, EmailVerificationService emailVerificationService, AuthenticationManager authenticationManager, JwtService jwtService, RefreshTokenService refreshTokenService) {
        this.authUserService = authUserService;
        this.emailVerificationService = emailVerificationService;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    @Override
    public UserRegistrationResponseDto registerUser(UserRegistrationRequestDto request) {
        AuthUserEntity user = authUserService.registerUser(request.email(),request.password());
        emailVerificationService.sendVerificationEmail(user);
        return new UserRegistrationResponseDto(true,"Registration successful. Please check your email to verify your account.",OffsetDateTime.now());
    }


    @Override
    public LoginResponseDto login(LoginRequestDto request,HttpServletRequest httpRequest,HttpServletResponse httpResponse) {
        Authentication authentication =authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(),request.password()));
        CustomUserDetails userDetails =(CustomUserDetails) authentication.getPrincipal();
        AuthUserEntity user = userDetails.getUser();
        authUserService.updateLastLogin(user.getId());
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = refreshTokenService.generateRefreshToken();
        UUID sessionId = UUID.randomUUID();
        InetAddress ipAddress = null;
        try {
            ipAddress = InetAddress.getByName(httpRequest.getRemoteAddr());
        } catch (UnknownHostException ignored) {
            // IP address is optional.
        }
        refreshTokenService.saveRefreshToken(user,refreshToken,sessionId,ipAddress,httpRequest.getHeader("User-Agent"));
        ResponseCookie refreshCookie = ResponseCookie.from("refreshToken", refreshToken)
                .httpOnly(true)
                .secure(true)
                .sameSite("Lax")
                .path("/api/v1/auth")
                .maxAge(Duration.ofDays(7))
                .build();
        httpResponse.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());
        return new LoginResponseDto(user.getId(),user.getEmail(),user.getRoles(),accessToken,"Bearer",accessTokenExpiration);
    }

    @Override
    @Transactional
    public LoginResponseDto refreshTokens(HttpServletResponse httpResponse, HttpServletRequest httpRequest) {
        String refreshToken = null;
        if (httpRequest.getCookies() != null) {
            for (Cookie cookie : httpRequest.getCookies()) {
                if ("refreshToken".equals(cookie.getName())) {
                    refreshToken = cookie.getValue();
                    break;
                }
            }
        }

        if (refreshToken == null || refreshToken.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token is missing");
        }

        RefreshTokenEntity oldToken = refreshTokenService.findByToken(refreshToken)
                .filter(refreshTokenService::isTokenValid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired refresh token"));
        AuthUserEntity user = oldToken.getUser();
        if (user.getStatus() != UserStatusEnum.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account is not active");
        }
        String accessToken = jwtService.generateAccessToken(user);
        String newRefreshToken = refreshTokenService.generateRefreshToken();
        InetAddress ipAddress = null;
        try {
            ipAddress = InetAddress.getByName(httpRequest.getRemoteAddr());
        } catch (UnknownHostException ignored) {
            // IP address is optional.
        }
        refreshTokenService.revokeToken(oldToken);
        refreshTokenService.rotateRefreshToken(user,newRefreshToken,
                oldToken.getSessionId(),
                ipAddress,httpRequest.getHeader("User-Agent"),
                oldToken.getSessionExpiresAt());
        ResponseCookie refreshCookie = ResponseCookie.from("refreshToken", newRefreshToken)
                .httpOnly(true)
                .secure(true)
                .sameSite("Lax")
                .path("/api/v1/auth")
                .maxAge(Duration.ofDays(7))
                .build();
        httpResponse.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());
        return new LoginResponseDto(
                user.getId(),
                user.getEmail(),
                user.getRoles(),
                accessToken,
                "Bearer",
                accessTokenExpiration
        );
    }

}
