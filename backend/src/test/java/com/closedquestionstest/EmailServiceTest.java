package com.closedquestionstest;

import static org.assertj.core.api.Assertions.assertThatCode;

import com.closedquestionstest.config.AppProperties;
import com.closedquestionstest.service.EmailService;
import org.junit.jupiter.api.Test;

class EmailServiceTest {
  @Test
  void skipsSendingWhenNoMailer() {
    AppProperties properties = new AppProperties();
    properties.getMail().setEnabled(false);
    EmailService service = new EmailService(null, properties);
    assertThatCode(() -> service.sendResultEmail("mail@mail.pl", "Subject", "Body"))
        .doesNotThrowAnyException();
  }
}
