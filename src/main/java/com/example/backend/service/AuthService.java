package com.example.backend.service;

import com.example.backend.config.AppProperties;
import com.example.backend.config.JwtUtils;
import com.example.backend.dto.request.ForgotPasswordRequest;
import com.example.backend.dto.request.LoginRequest;
import com.example.backend.dto.request.RegisterRequest;
import com.example.backend.dto.request.ResetPasswordRequest;
import com.example.backend.dto.response.ApiResponse;
import com.example.backend.entity.User;
import com.example.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final AppProperties appProperties;
    private final JwtUtils jwtUtils;

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^(\\d+)@sv1\\.dut\\.udn\\.vn$");

    public ApiResponse register(RegisterRequest request) {
        String email = request.getEmailStudent().trim().toLowerCase();
        Matcher matcher = EMAIL_PATTERN.matcher(email);

        if (!matcher.matches()) {
            throw new RuntimeException("Email phải có dạng MSSV@sv1.dut.udn.vn");
        }

        String studentCode = matcher.group(1);

        if (userRepository.existsByEmailStudent(email)) {
            throw new RuntimeException("Email sinh viên đã tồn tại");
        }

        if (userRepository.existsByStudentCode(studentCode)) {
            throw new RuntimeException("MSSV đã tồn tại");
        }

        String verificationToken = UUID.randomUUID().toString();
        LocalDateTime expiredAt = LocalDateTime.now()
                .plusMinutes(appProperties.getVerification().getExpiredMinutes());

        User user = User.builder()
                .studentCode(studentCode)
                .fullName(request.getFullName().trim())
                .emailStudent(email)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .faculty(request.getFaculty())
                .className(request.getClassName())
                .avatarUrl(request.getAvatarUrl())
                .isActive(false)
                .verificationToken(verificationToken)
                .verificationExpiredAt(expiredAt)
                .build();

        userRepository.save(user);

        String verifyLink = appProperties.getFrontendUrl()
                + "/verify-email?token=" + verificationToken;

        emailService.sendVerificationEmail(
                user.getEmailStudent(),
                user.getFullName(),
                verifyLink);

        return new ApiResponse("Đăng ký thành công. Vui lòng kiểm tra email để xác thực tài khoản.");
    }

    public ApiResponse verifyEmail(String token) {
        User user = userRepository.findByVerificationToken(token)
                .orElseThrow(() -> new RuntimeException("Token xác thực không hợp lệ"));

        if (user.getVerificationExpiredAt() == null ||
                user.getVerificationExpiredAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Token xác thực đã hết hạn");
        }

        user.setIsActive(true);
        user.setVerificationToken(null);
        user.setVerificationExpiredAt(null);

        userRepository.save(user);

        return new ApiResponse("Xác thực email thành công. Bạn có thể đăng nhập.");
    }

    public ApiResponse login(LoginRequest request) {
        String email = request.getEmailStudent().trim().toLowerCase();

        User user = userRepository.findByEmailStudent(email)
                .orElseThrow(() -> new RuntimeException("Tài khoản không tồn tại"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Sai mật khẩu");
        }

        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new RuntimeException("Tài khoản chưa xác thực email hoặc đã bị khóa");
        }

        //thêm phần tạo token người đăng nhập
        String token = jwtUtils.generateToken(user.getEmailStudent());

        return ApiResponse.builder()
            .message("Đăng nhập thành công")
            .data(token)
            .build();
    }

    public ApiResponse forgotPassword(ForgotPasswordRequest request) {
        String email = request.getEmailStudent().trim().toLowerCase();

        User user = userRepository.findByEmailStudent(email)
                .orElseThrow(() -> new RuntimeException("Tài khoản không tồn tại"));

        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new RuntimeException("Tài khoản chưa được xác thực email");
        }

        String resetToken = UUID.randomUUID().toString();
        LocalDateTime expiredAt = LocalDateTime.now().plusMinutes(15);

        user.setResetPasswordToken(resetToken);
        user.setResetPasswordExpiredAt(expiredAt);
        userRepository.save(user);

        String resetLink = appProperties.getFrontendUrl()
                + "/reset-password?token=" + resetToken;

        emailService.sendPasswordResetEmail(user.getEmailStudent(), user.getFullName(), resetLink);

        return new ApiResponse("Email đặt lại mật khẩu đã được gửi. Vui lòng kiểm tra hộp thư.");
    }

    public ApiResponse resetPassword(String token, ResetPasswordRequest request) {
        String resetToken = StringUtils.hasText(token) ? token : request.getToken();

        if (!StringUtils.hasText(resetToken)) {
            throw new RuntimeException("Thiếu token đặt lại mật khẩu");
        }

        User user = userRepository.findByResetPasswordToken(resetToken)
                .orElseThrow(() -> new RuntimeException("Token không hợp lệ"));

        if (user.getResetPasswordExpiredAt() == null ||
                user.getResetPasswordExpiredAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Token đã hết hạn");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        user.setResetPasswordToken(null);
        user.setResetPasswordExpiredAt(null);
        userRepository.save(user);

        return new ApiResponse("Đặt lại mật khẩu thành công. Bạn có thể đăng nhập.");
    }

    public ApiResponse logout() {
        
        return new ApiResponse("Đăng xuất thành công");
    }
}