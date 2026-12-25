package com.hybridpayment.payment.utility;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

import com.hybridpayment.payment.dto.PaymentRequest;

public class PaymentHashUtil {

    public static String calculateHash(PaymentRequest paymentRequest) {
       
          String data =  paymentRequest.customerId() + "+" +
            paymentRequest.merchantId() + "+" +
            paymentRequest.amount() + "+" +
            paymentRequest.currency() + "+" +
            paymentRequest.paymentMethod() + "+" +
            paymentRequest.description();

        MessageDigest digest = MessageDigest.getInstance("SHA-256");

        byte[] hashBytes =  digest.digest(data.getBytes(StandardCharsets.UTF_8));
      
        return HexFormat.of().formatHex(hashBytes);

}

    private static String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }



}
