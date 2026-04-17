package com.example.backend.service;

import com.example.backend.config.ResendProperties;
import com.resend.Resend;
import com.resend.services.emails.model.SendEmailRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final ResendProperties resendProperties;

    public void sendVerificationEmail(String toEmail, String fullName, String verifyLink) {
        Resend resend = new Resend(resendProperties.getApiKey());

        String html = """
                <h2>Xác thực tài khoản</h2>
                <p>Chào %s,</p>
                <p>Bạn vừa đăng ký tài khoản. Vui lòng bấm vào liên kết bên dưới để xác thực email:</p>
                <p><a href="%s">Xác thực tài khoản</a></p>
                <p>Nếu bạn không thực hiện đăng ký, hãy bỏ qua email này.</p>
                """.formatted(fullName, verifyLink);

        SendEmailRequest request = SendEmailRequest.builder()
                .from(resendProperties.getFromEmail())
                .to(toEmail)
                .subject("Xác thực tài khoản sinh viên")
                .html(html)
                .build();

        resend.emails().send(request);
    }

    public void sendPasswordResetEmail(String toEmail, String fullName, String resetLink) {
        Resend resend = new Resend(resendProperties.getApiKey());

        String html = """
                <h2>Đặt lại mật khẩu</h2>
                <p>Chào %s,</p>
                <p>Bạn vừa yêu cầu đặt lại mật khẩu. Vui lòng bấm vào liên kết bên dưới:</p>
                <p><a href="%s">Đặt lại mật khẩu</a></p>
                <p>Liên kết này sẽ hết hạn sau 15 phút.</p>
                <p>Nếu bạn không thực hiện yêu cầu này, hãy bỏ qua email này.</p>
                """.formatted(fullName, resetLink);

        SendEmailRequest request = SendEmailRequest.builder()
                .from(resendProperties.getFromEmail())
                .to(toEmail)
                .subject("Đặt lại mật khẩu tài khoản sinh viên")
                .html(html)
                .build();

        resend.emails().send(request);
    }
}