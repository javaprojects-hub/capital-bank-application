package com.capital.captialsbank.dtos;

import com.capital.captialsbank.constants.Status;
import lombok.Getter;

@Getter
public class UpdateUserStatusRequest {
    private Status status;
}
