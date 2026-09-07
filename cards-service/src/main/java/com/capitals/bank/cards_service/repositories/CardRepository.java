package com.capitals.bank.cards_service.repositories;

import com.capitals.bank.cards_service.entity.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CardRepository extends JpaRepository<Card, Long> {

    Optional<Card> findByAccountId(Long accountId);
    Optional<Card> findByCardNumber(String cardNumber);
}
