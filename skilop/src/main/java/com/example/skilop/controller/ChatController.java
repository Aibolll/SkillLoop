package com.example.skilop.controller;

import com.example.skilop.entity.ChatMessage;
import com.example.skilop.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @GetMapping("/{missionId}")
    public ResponseEntity<List<ChatMessage>> getMessages(@PathVariable Long missionId) {
        return ResponseEntity.ok(chatService.getMessagesByMission(missionId));
    }

    @PostMapping("/{missionId}")
    public ResponseEntity<ChatMessage> sendMessage(
            @PathVariable Long missionId,
            @RequestHeader("X-User-Id") Long senderId,
            @RequestParam String senderName,
            @RequestBody String text) {

        return ResponseEntity.ok(chatService.saveMessage(missionId, senderId, senderName, text));
    }
}