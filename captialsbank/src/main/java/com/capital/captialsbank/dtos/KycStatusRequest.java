package com.capital.captialsbank.dtos;

import com.capital.captialsbank.constants.KycStatus;

public class KycStatusRequest {

    private KycStatus kycStatus;

    public KycStatus getKycStatus() {
        return kycStatus;
    }

    public void setKycStatus(KycStatus kycStatus) {
        this.kycStatus = kycStatus;
    }
}
