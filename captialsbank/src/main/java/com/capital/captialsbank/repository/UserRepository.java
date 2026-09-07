package com.capital.captialsbank.repository;

import com.capital.captialsbank.constants.KycStatus;
import com.capital.captialsbank.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByMobileNumber(String mobileNumber);
    List<User> findByKycStatus(KycStatus kycStatus);


}
