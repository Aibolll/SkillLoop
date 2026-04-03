package com.example.skilop.service;

import com.example.skilop.entity.ChatMessage;
import com.example.skilop.repository.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;

    // Получить историю сообщений
    public List<ChatMessage> getMessagesByMission(Long missionId) {
        return chatMessageRepository.findAllByMissionIdOrderBySentAtAsc(missionId);
    }

    // Сохранить новое сообщение
    @Transactional
    public ChatMessage saveMessage(Long missionId, Long senderId, String senderName, String text) {
        ChatMessage message = ChatMessage.builder()
                .missionId(missionId)
                .senderId(senderId)
                .senderName(senderName)
                .text(text)
                .build();

        return chatMessageRepository.save(message);
    }
}