package org.example;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseOrder {
    private String poNumber;
    private String poDate;
    private String vendorName;
    private Double totalAmount;
    private String currency;
    private String status;
}