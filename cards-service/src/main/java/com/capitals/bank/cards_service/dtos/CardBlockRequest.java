package com.capitals.bank.cards_service.dtos;

import com.capitals.bank.cards_service.enums.BlockReason;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CardBlockRequest {

    @NotNull(message = "block reason is required")
    private BlockReason blockReason;

    private String blockRemarks;

}
