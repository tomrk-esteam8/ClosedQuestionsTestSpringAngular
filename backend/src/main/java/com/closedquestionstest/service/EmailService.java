package com.closedquestionstest.service;

import com.closedquestionstest.config.AppProperties;
import org.springframework.lang.Nullable;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
  private final JavaMailSender mailSender;
  private final AppProperties properties;

  public EmailService(@Nullable JavaMailSender mailSender, AppProperties properties) {
    this.mailSender = mailSender;
    this.properties = properties;
  }

  public void sendResultEmail(String to, String subject, String body) {
    if (mailSender == null || !properties.getMail().isEnabled()) {
      return;
    }
    SimpleMailMessage message = new SimpleMailMessage();
    if (properties.getMail().getFrom() != null && !properties.getMail().getFrom().isBlank()) {
      message.setFrom(properties.getMail().getFrom());
    }
    message.setTo(to);
    message.setSubject(subject);
    message.setText(body);
    mailSender.send(message);
  }
}
