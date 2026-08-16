package org.example.backend.email;

import org.example.backend.dto.MealPlanDto;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;

@Service
public class MealPlanEmailService {

    private final JavaMailSender mailSender;
    private final MealPlanEmailTemplate template;
    private final String fromAddress;
    private final String fromName;

    public MealPlanEmailService(JavaMailSender mailSender,
                                MealPlanEmailTemplate template,
                                @Value("${pantrychef.mail.from}") String fromAddress,
                                @Value("${pantrychef.mail.from-name}") String fromName) {
        this.mailSender = mailSender;
        this.template = template;
        this.fromAddress = fromAddress;
        this.fromName = fromName;
    }

    public void sendMealPlan(String recipientEmail, MealPlanDto plan) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");

            helper.setFrom(fromAddress, fromName);
            helper.setTo(recipientEmail);
            helper.setSubject("Your %d-day PantryChef meal plan".formatted(plan.days().size()));
            helper.setText(template.render(plan), true);

            mailSender.send(message);
        } catch (MessagingException | UnsupportedEncodingException e) {
            throw new IllegalStateException("Failed to build the meal plan email", e);
        } catch (MailException e) {
            throw new IllegalStateException(
                    "Failed to send the email. Check spring.mail.* credentials in application.properties.", e);
        }
    }
}
