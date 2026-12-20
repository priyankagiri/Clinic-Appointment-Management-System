package com.airtribe.meditrack.entity;

import java.io.Serializable;

public record BillSummary(String billId, String patientName, double subtotal, double tax, double amount)
        implements Serializable {
}
