package com.hybridpayment.payment.utility;

import java.util.UUID;

public class PaymentReferenceId {

    public static String generateReferenceId() {


        return "PAY-" + UUID.randomUUID().toString()
                     .replace("-", "").substring(0, 13);
    }
}
