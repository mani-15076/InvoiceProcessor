package org.example;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Invoice {
    private String vendorName;
    private String invoiceNumber;
    private String invoiceDate;
    private List<LineItem> lineItems;
    private Double totalAmount;
    private String currency;
    private String poReference;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LineItem {
        private String description;
        private Double amount;
        private Integer quantity;
        private String unit;
    }
}

