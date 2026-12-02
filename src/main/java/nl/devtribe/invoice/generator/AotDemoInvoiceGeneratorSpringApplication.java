package nl.devtribe.invoice.generator;

import freemarker.cache.TemplateLoader;
import freemarker.template.Configuration;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Exchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

@SpringBootApplication
public class AotDemoInvoiceGeneratorSpringApplication {

    static void main(String[] args) {
        SpringApplication.run(AotDemoInvoiceGeneratorSpringApplication.class, args);
    }

    @Bean
    public Queue input() {
        return new Queue("invoice-out-spring");
    }

    @Bean
    public Exchange output() {
        return new DirectExchange("communication");
    }

    @Bean
    public RabbitTemplate rabbitTemplate(CachingConnectionFactory connectionFactory) {
        return new RabbitTemplate(connectionFactory);
    }

    @Bean
    public JacksonJsonMessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
