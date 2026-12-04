package com.example.Library_Management_System.service;

import com.example.Library_Management_System.domain.entity.*;
import com.example.Library_Management_System.dto.request.*;
import com.example.Library_Management_System.dto.response.AuthResponse;
import com.example.Library_Management_System.dto.response.IntrospectResponse;
import com.example.Library_Management_System.exception.AppException;
import com.example.Library_Management_System.exception.ErrorCode;
import com.example.Library_Management_System.repository.*;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.security.SecureRandom;
import java.text.ParseException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.StringJoiner;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final InvalidatedTokenRepository invalidatedTokenRepository;
    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordResetOtpRepository  passwordResetOtpRepository;
    private final EmailService emailService;

    @NonFinal
    @Value("${jwt.signerKey}")
    protected String SIGNER_KEY;

    @NonFinal
    @Value("${jwt.valid-duration}")
    protected long VALID_DURATION;

    @NonFinal
    @Value("${jwt.refreshable-duration}")
    protected long REFRESHABLE_DURATION;

    // Chức năng: Đăng nhập hệ thống
    public AuthResponse authenticate(AuthenticationRequest request) {
        log.info("Service: Authenticate user with username={}", request.getUsername());

        var user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_AUTHENTICATED));

        // Tái sử dụng PasswordEncoder đã được inject
        boolean authenticated = passwordEncoder.matches(request.getPassword(), user.getPassword());

        if (!authenticated) {
            throw new AppException(ErrorCode.INVALID_AUTHENTICATED);
        }

        var token = generateToken(user);

        return AuthResponse.builder()
                .accessToken(token)
                .username(request.getUsername())
                .tokenType("Bearer")
                .build();
    }

    // Chức năng: Tạo cấu trúc và Ký JWT Token
    private String generateToken(User user) {
        log.info("Service: Generate token for username={}", user.getUsername());

        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);

        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .subject(user.getUsername())
                .issuer("QuocVietNguyen")
                .issueTime(new Date())
                .expirationTime(new Date(
                        Instant.now().plus(VALID_DURATION, ChronoUnit.SECONDS).toEpochMilli()))
                .jwtID(UUID.randomUUID().toString())
                .claim("scope", buildScope(user))
                .build();

        Payload payload = new Payload(jwtClaimsSet.toJSONObject());
        JWSObject jwsObject = new JWSObject(header, payload);

        try {
            jwsObject.sign(new MACSigner(SIGNER_KEY.getBytes()));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            log.error("Service: Cannot create token for username={}", user.getUsername(), e);
            throw new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION);
        }
    }

    private String buildScope(User user) {
        StringJoiner stringJoiner = new StringJoiner(" ");

        List<Long> roleIds = userRoleRepository.findByUserId(user.getId())
                .stream()
                .map(UserRole::getRoleId)
                .toList();

        if (!CollectionUtils.isEmpty(roleIds)) {
            List<Role> roles = roleRepository.findAllById(roleIds);
            roles.forEach(role -> stringJoiner.add("ROLE_" + role.getName()));
        }

        return stringJoiner.toString();
    }

    // Chức năng: API Introspect - Kiểm tra tính hợp lệ của Token
    @Transactional(readOnly = true)
    public IntrospectResponse introspect(IntrospectRequest request) {
        log.info("Service: Introspect token validation");
        boolean isValid = true;

        try {
            verifyToken(request.getToken());
        } catch (AppException e) {
            isValid = false;
        }

        return IntrospectResponse.builder()
                .valid(isValid)
                .build();
    }

    private SignedJWT verifyToken(String token) {
        try {
            JWSVerifier verifier = new MACVerifier(SIGNER_KEY.getBytes());
            SignedJWT signedJWT = SignedJWT.parse(token);

            var verified = signedJWT.verify(verifier);
            Date expirytime = signedJWT.getJWTClaimsSet().getExpirationTime();

            if (!verified || expirytime == null || !expirytime.after(new Date())) {
                throw new AppException(ErrorCode.UNAUTHENTICATED);
            }

            if (invalidatedTokenRepository.existsById(signedJWT.getJWTClaimsSet().getJWTID())) {
                throw new AppException(ErrorCode.UNAUTHENTICATED);
            }

            return signedJWT;

        } catch (ParseException e) {
            log.warn("Service: Malformed token");
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        } catch (JOSEException e) {
            log.error("Service: Cannot verify token (check signerKey config)", e);
            throw new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION);
        }
    }

    // Chức năng: Đăng xuất (Logout)
    @Transactional
    public void logout(LogoutRequest request) {
        log.info("Service: Logout request received");
        try {
            var signToken = verifyToken(request.getToken());

            JWTClaimsSet claimsSet = signToken.getJWTClaimsSet();
            String jit = claimsSet.getJWTID();
            Date expiryTime = claimsSet.getExpirationTime();

            InvalidatedToken invalidatedToken = InvalidatedToken.builder()
                    .id(jit)
                    .expiryTime(expiryTime)
                    .build();

            invalidatedTokenRepository.save(invalidatedToken);
            log.info("Service: Successfully invalidated token id={}", jit);

        } catch (AppException e) {
            log.error("Service: Logout failed due to invalid token: {}", e.getMessage());
            throw e;
        } catch (ParseException e) {
            log.error("Service: Cannot parse token during logout", e);
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        String email = request.getEmail().trim();

        // Kiểm tra email có tồn tại trong hệ thống không (tránh spam mail lạ)
        if(!userRepository.existsByEmail(email)){
            throw new AppException(ErrorCode. EMAIL_NOT_EXISTED);
        }

        // Xóa các mã OTP cũ của email này (nếu người dùng bấm gửi lại nhiều lần)
        passwordResetOtpRepository.deleteByEmail(email);

        // Sinh mã OTP ngẫu nhiên gồm 6 chữ số
        String otpCode = String.format("%06d", new SecureRandom().nextInt(1_000_000));

        // Lưu mã OTP mới kèm thời gian hết hạn là 5 phút
        PasswordResetOtp passwordResetOtp = PasswordResetOtp.builder()
                .otpCode(otpCode)
                .email(email)
                .expiryTime(LocalDateTime.now().plusMinutes(5))
                .build();
        passwordResetOtpRepository.save(passwordResetOtp);

        // Gửi email chứa mã OTP
        emailService.sendOtpEmail(email, otpCode);
    }

    public void verifyOtp(VerifyOtpRequest request) {
        String email = request.getEmail().trim();
        // Xác định rõ lỗi nếu email không tồn tại trong hệ thống
        if(!userRepository.existsByEmail(email)){
            throw new AppException(ErrorCode. EMAIL_NOT_EXISTED);
        }
        // Kiểm tra OTP tồn tại, khớp mã và còn hạn 5 phút
        validateOtp(request.getEmail().trim(), request.getOtpCode().trim());
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        String email = request.getEmail().trim();

        // Kiểm tra mật khẩu mới và xác nhận mật khẩu có khớp nhau không
        if(!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new AppException(ErrorCode.PASSWORD_NOT_MATCH);
        }
        // Tìm User theo email
        User user = userRepository.findByEmail(email).orElseThrow(
                () -> new AppException(ErrorCode.EMAIL_NOT_EXISTED)
        );

        // Kiểm tra OTP hợp lệ và chưa hết hạn
        validateOtp(email, request.getOtpCode().trim());

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Xóa OTP
        passwordResetOtpRepository.deleteByEmail(email);
    }

    private PasswordResetOtp validateOtp(String email, String otpCode) {
        PasswordResetOtp passwordResetOtp = passwordResetOtpRepository.findTopByEmailOrderByIdDesc(email).orElseThrow(
                () -> new AppException(ErrorCode.OTP_CODE_NOT_EXISTED)
        );

        if(!passwordResetOtp.getOtpCode().equals(otpCode)){
            throw new AppException(ErrorCode.INVALID_OTP_CODE);
        }

        if(passwordResetOtp.getExpiryTime().isBefore(LocalDateTime.now())){
            throw new AppException(ErrorCode.OTP_EXPIRED);
        }
        return passwordResetOtp;
    }


}