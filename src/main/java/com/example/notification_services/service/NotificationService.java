package com.example.notification_services.service;


import com.example.product_service.event.ProductCreatedEvent;
import com.example.order_service.event.OrderEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.MimeMessagePreparator;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final JavaMailSender javaMailSender;
    @KafkaListener(topics = "order-event")
    public  void listen(OrderEvent orderEvent) {
        log.info("Got Message from order-placed topic ", orderEvent );
        log.info("email", orderEvent.getEmail().toString());
        MimeMessagePreparator messagePreparator = mimeMessage -> {
            MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage);
            messageHelper.setFrom("anwarbelhassan@gmail.com");
            messageHelper.setTo("anwarbelhassan@gmail.com");
            messageHelper.setSubject(String.format("Your Order with OrderNumber %s is placed successfully", orderEvent.getOrderNumber()));
            messageHelper.setText(String.format("""
    Hi,

    Your order with order number %s is now placed successfully.

    Best Regards
    Spring Shop
    """,
                    orderEvent.getOrderNumber())) ;
        };
        try {
            javaMailSender.send(messagePreparator);
            log.info("Order Notifcation email sent!!");
        } catch (MailException e) {
            log.error("Exception occurred when sending mail", e);
            throw new RuntimeException("Exception occurred when sending mail to springshop@email.com", e);
        }
    }

    @KafkaListener(topics = "product-notification")
    @KafkaListener(topics = "product-notification")
    public void productListener(ProductCreatedEvent productCreatedEvent) {
        log.info("Received Product Notification Event: {}", productCreatedEvent);

        MimeMessagePreparator messagePreparator = mimeMessage -> {
            MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage);
            messageHelper.setFrom("anwarbelhassan@gmail.com");
            messageHelper.setTo("xepeyar995@nicext.com");  // or a list of stakeholders
            messageHelper.setSubject(String.format("New Product Added: %s", productCreatedEvent.getProductName()));
            messageHelper.setText(String.format("""
            Hello,

            A new product has been added to the catalog.

            Product Name : %s
         
           
            SKU          : %s

            Best Regards,
            Spring Shop Team
            """,
                    productCreatedEvent.getProductName(),

                    productCreatedEvent.getProductCode()));
        };

        try {
            javaMailSender.send(messagePreparator);
            log.info("Product notification email sent successfully!");
        } catch (MailException e) {
            log.error("Exception occurred while sending product notification", e);
            throw new RuntimeException("Failed to send product notification email", e);
        }
    }

}