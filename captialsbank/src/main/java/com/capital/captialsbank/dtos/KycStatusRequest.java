package com.capital.captialsbank.dtos;

import com.capital.captialsbank.constants.KycStatus;
import jakarta.validation.constraints.NotNull;

public class KycStatusRequest {

    @NotNull(message = "KYC status is required")
    private KycStatus kycStatus;

    public KycStatus getKycStatus() {
        return kycStatus;
    }

    public void setKycStatus(KycStatus kycStatus) {
        this.kycStatus = kycStatus;
    }
}
