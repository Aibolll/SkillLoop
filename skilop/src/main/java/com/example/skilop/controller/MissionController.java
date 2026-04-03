package com.example.skilop.controller;

import com.example.skilop.dto.MissionCreateDto;
import com.example.skilop.entity.Mission;
import com.example.skilop.service.MissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/missions")
@CrossOrigin("*")
@RequiredArgsConstructor
public class MissionController {

    private final MissionService missionService;

    // 1. Создать миссию
    @PostMapping
    public ResponseEntity<Mission> createMission(
            @RequestHeader("X-User-Id") Long creatorId,
            @RequestBody MissionCreateDto dto) {
        return ResponseEntity.ok(missionService.createMission(creatorId, dto));
    }

    // 2. Получить все открытые задачи (Лента)
    @GetMapping
    public ResponseEntity<List<Mission>> getOpenMissions() {
        return ResponseEntity.ok(missionService.getOpenMissions());
    }

    // 3. Получить МОИ задачи (Dashboard) - где я создатель или исполнитель
    @GetMapping("/my")
    public ResponseEntity<List<Mission>> getMyMissions(
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(missionService.getMissionsForUser(userId));
    }

    // 4. Исполнитель берет задачу (IN_PROGRESS)
    @PostMapping("/{id}/accept")
    public ResponseEntity<Mission> acceptMission(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long helperId) {
        return ResponseEntity.ok(missionService.acceptMission(id, helperId));
    }

    // 5. Исполнитель сдает работу (PENDING)
    // 5. Исполнитель сдает работу (PENDING) с прикрепленным файлом
    @PostMapping("/{id}/complete")
    public ResponseEntity<Mission> completeMission(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long helperId,
            @RequestParam("file") org.springframework.web.multipart.MultipartFile file) {

        // Теперь передаем все три параметра: id задачи, id помощника и сам файл
        return ResponseEntity.ok(missionService.completeMission(id, helperId, file));
    }

    // 6. Заказчик подтверждает и переводит деньги (DONE)
    @PostMapping("/{id}/confirm")
    public ResponseEntity<Mission> confirmMission(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long creatorId,
            @RequestParam Integer rating,
            @RequestParam String feedback) {
        return ResponseEntity.ok(missionService.confirmMission(id, creatorId, rating, feedback));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMission(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId) {
        missionService.deleteMission(id, userId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/download/{fileName}")
    public ResponseEntity<org.springframework.core.io.Resource> downloadFile(@PathVariable String fileName) {
        try {
            java.nio.file.Path path = java.nio.file.Paths.get("uploads").resolve(fileName);
            org.springframework.core.io.Resource resource = new org.springframework.core.io.UrlResource(path.toUri());

            return org.springframework.http.ResponseEntity.ok()
                    .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
        } catch (Exception e) {
            return org.springframework.http.ResponseEntity.notFound().build();
        }
    }
    // В файле MissionController.java

    @PostMapping("/{id}/reject")
    public ResponseEntity<Mission> rejectWork(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long creatorId) {
        return ResponseEntity.ok(missionService.rejectWork(id, creatorId));
    }
}
