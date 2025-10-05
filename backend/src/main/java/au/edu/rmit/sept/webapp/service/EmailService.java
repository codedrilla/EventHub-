package au.edu.rmit.sept.webapp.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

@Service
public class EmailService {
  private final JavaMailSender mailSender;

  @Value("${spring.mail.from}")
  private String from;

  public EmailService(JavaMailSender mailSender) {
    this.mailSender = mailSender;
  }

  public void sendRSVPConfirmation(String to, String subject, String text) {
    if (to == null || to.endsWith("@example.com") || to.endsWith("@gmail.com")) {
      System.out.println("🧪 Skipping email send during test: " + to);
      return;
    }

    SimpleMailMessage message = new SimpleMailMessage();
    message.setTo(to);
    message.setSubject(subject);
    message.setText(text);
    message.setFrom(from);
    mailSender.send(message);

    System.out.println("Email Sent");
  }
}
