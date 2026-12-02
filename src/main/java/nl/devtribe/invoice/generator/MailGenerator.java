package nl.devtribe.invoice.generator;

import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Component
public class MailGenerator {

    private final Configuration freemarker;

    public MailGenerator(Configuration freemarker) {
        this.freemarker = freemarker;
    }

    public String render(InvoiceMessage invoice) throws IOException, TemplateException {
        Template template = freemarker.getTemplate("mail_invoice.ftlh");

        Map<String, Object> model = Map.of(
                "customer", Map.of(
                        "fullName", invoice.fullName(),
                        "email",    invoice.emailAddress(),
                        "street",   invoice.address().street(),
                        "city",     invoice.address().city()
                ),
                "invoiceNumber", invoice.id(),
                "invoiceDate", LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")),
                "items", invoice.products().stream()
                        .map(p -> Map.of(
                                "manufacturer", p.brand(),
                                "productName",  p.equipment(),
                                "price",        p.price()))
                        .toList(),
                "totalPrice", invoice.products().stream()
                        .map(InvoiceMessage.Product::price)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
        );

        StringWriter result = new StringWriter(1024);
        template.process(model, result);

        return result.toString();
    }
}
