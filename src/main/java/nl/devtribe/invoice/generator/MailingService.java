package nl.devtribe.invoice.generator;

import freemarker.template.TemplateException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Service
public class MailingService {

    private final MailGenerator mailGenerator;
    private final RabbitTemplate rabbitTemplate;

    public MailingService(MailGenerator mailGenerator, RabbitTemplate rabbitTemplate) {
        this.mailGenerator = mailGenerator;
        this.rabbitTemplate = rabbitTemplate;
    }

    @RabbitListener(queues = "invoice-out-spring")
    public void listen(InvoiceMessage input) throws TemplateException, IOException {
        String renderedMail = mailGenerator.render(input);

        Message message = MessageBuilder
                .withBody(renderedMail.getBytes(StandardCharsets.UTF_8))
                .setContentType("application/html")
                .setHeader("message.id", input.id().toString())
                .setHeader("recipient.name", input.fullName())
                .setHeader("recipient.email", input.emailAddress())
                .build();

        rabbitTemplate.send("communication", "mail", message);
    }
}
