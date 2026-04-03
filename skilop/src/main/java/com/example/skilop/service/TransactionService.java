package com.example.skilop.service;

import com.example.skilop.entity.Mission;
import com.example.skilop.entity.Transaction;
import com.example.skilop.entity.User;
import com.example.skilop.repository.TransactionRepository;
import com.example.skilop.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @Transactional
    public void processReward(User sender, User receiver, Mission mission, Integer amount) {
        // 1. Расчет по ТЗ: 10% комиссия платформы
        int fee = (int) (amount * 0.1);
        int payout = amount - fee;

        if (sender.getBalance() < amount) {
            throw new RuntimeException("Недостаточно средств у заказчика!");
        }

        // 2. Движение средств
        sender.setBalance(sender.getBalance() - amount);
        receiver.setBalance(receiver.getBalance() + payout);

        userRepository.save(sender);
        userRepository.save(receiver);

        // 3. Запись транзакции для истории (Wallet)
        Transaction tx = Transaction.builder()
                .sender(sender)
                .receiver(receiver)
                .mission(mission)
                .amount(payout)
                .build();
        transactionRepository.save(tx);
    }
}