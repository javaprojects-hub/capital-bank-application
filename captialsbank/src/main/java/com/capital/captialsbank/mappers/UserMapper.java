package com.capital.captialsbank.mappers;

import com.capital.captialsbank.constants.KycStatus;
import com.capital.captialsbank.constants.Role;
import com.capital.captialsbank.constants.Status;
import com.capital.captialsbank.dtos.UserRequest;
import com.capital.captialsbank.dtos.UserResponse;
import com.capital.captialsbank.model.User;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;

@Component
public class UserMapper {

    public static UserResponse mapsToResponse(User user) {
        if (user == null) {
            return null;
        }
        
        return new UserResponse(
                user.getFirstName(),
                user.getLastName(),
                user.getMobileNumber(),
                user.getEmail(),
                user.getStatus() != null ? user.getStatus().name() : null,
                user.getRole() != null ? user.getRole().name() : null,
                user.getKycStatus() != null ? user.getKycStatus().name() : null,
                user.getCreatedAt(),
                user.getAccounts() != null 
                    ? user.getAccounts().stream().map(AccountMapper::mapsToResponse).toList()
                    : Collections.emptyList()
        );
    }

    public static User mapsToEntity(UserRequest userRequest) {
        if (userRequest == null) {
            return null;
        }

        User user = new User();
        user.setFirstName(userRequest.getFirstName());
        user.setLastName(userRequest.getLastName());
        user.setDateOfBirth(userRequest.getDateOfBirth());
        user.setGender(userRequest.getGender());
        user.setMobileNumber(userRequest.getMobileNumber());
        user.setEmail(userRequest.getEmail());
        user.setPassword(userRequest.getPassword());
        user.setStatus(Status.ACTIVE);
        user.setRole(Role.USER);
        user.setKycStatus(userRequest.getKycStatus());
        user.setAccounts(new ArrayList<>());
        
        return user;
    }

    public static void updateEntityFromRequest(UserRequest userRequest, User user) {
        if (userRequest == null || user == null) {
            return;
        }

        if (userRequest.getFirstName() != null) {
            user.setFirstName(userRequest.getFirstName());
        }
        if (userRequest.getLastName() != null) {
            user.setLastName(userRequest.getLastName());
        }
        if (userRequest.getDateOfBirth() != null) {
            user.setDateOfBirth(userRequest.getDateOfBirth());
        }
        if (userRequest.getGender() != null) {
            user.setGender(userRequest.getGender());
        }
        if (userRequest.getMobileNumber() != null) {
            user.setMobileNumber(userRequest.getMobileNumber());
        }
        if (userRequest.getEmail() != null) {
            user.setEmail(userRequest.getEmail());
        }
        if (userRequest.getPassword() != null) {
            user.setPassword(userRequest.getPassword());
        }
    }



}
