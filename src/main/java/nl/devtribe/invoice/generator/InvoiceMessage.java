package nl.devtribe.invoice.generator;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record InvoiceMessage(UUID id, String fullName, String emailAddress, Address address, List<Product> products) {

    public record Address(String street, String city){}


    public record Product(String brand, String equipment, BigDecimal price) {
    }

}