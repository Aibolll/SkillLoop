package com.example.skilop.repository;

import com.example.skilop.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findAllByMissionIdOrderBySentAtAsc(Long missionId);
}