package com.example.skilop.service;

import com.example.skilop.dto.MissionCreateDto;
import com.example.skilop.entity.Mission;
import com.example.skilop.entity.User;
import com.example.skilop.entity.enums.MissionStatus;
import com.example.skilop.repository.MissionRepository;
import jakarta.persistence.criteria.Path;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MissionService {


    private final MissionRepository missionRepository;
    private final UserService userService;
    private final TransactionService transactionService;

    // 1. CREATE (Создание задачи заказчиком)
    public Mission createMission(Long creatorId, MissionCreateDto dto) {
        User creator = userService.getById(creatorId);

        if (creator.getBalance() < dto.getReward()) {
            throw new RuntimeException("Недостаточно SkillCoins для создания задачи!");
        }

        Mission mission = Mission.builder()
                .creator(creator)
                .title(dto.getTitle())
                .description(dto.getDescription())
                .reward(dto.getReward())
                .status(MissionStatus.OPEN)
                .build();

        return missionRepository.save(mission);
    }

    // 2. GET OPEN (Лента доступных задач)
    public List<Mission> getOpenMissions() {
        return missionRepository.findAllByStatus(MissionStatus.OPEN);
    }

    // 3. GET MY MISSIONS (Получить задачи, где я заказчик ИЛИ исполнитель)
    public List<Mission> getMissionsForUser(Long userId) {
        // Для MVP используем простую фильтрацию через Stream API
        List<Mission> allMissions = missionRepository.findAll();
        return allMissions.stream()
                .filter(m -> m.getCreator().getId().equals(userId) ||
                        (m.getHelper() != null && m.getHelper().getId().equals(userId)))
                .collect(Collectors.toList());
    }

    // 4. ACCEPT (Исполнитель берет задачу в работу)
    public Mission acceptMission(Long missionId, Long helperId) {
        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new RuntimeException("Mission not found"));

        if (mission.getStatus() != MissionStatus.OPEN) {
            throw new RuntimeException("Задача уже занята или закрыта!");
        }

        User helper = userService.getById(helperId);

        mission.setHelper(helper);
        mission.setStatus(MissionStatus.IN_PROGRESS);

        return missionRepository.save(mission);
    }

    // 5. COMPLETE (Исполнитель заявляет, что выполнил работу)
    // Сдать работу (Helper нажимает Submit)
    // Внутри MissionService.java

    public Mission completeMission(Long missionId, Long helperId, org.springframework.web.multipart.MultipartFile file) {
        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new RuntimeException("Миссия не найдена"));

        if (mission.getHelper() == null || !mission.getHelper().getId().equals(helperId)) {
            throw new RuntimeException("Вы не исполнитель этой задачи!");
        }

        try {
            // Генерируем уникальное имя
            String fileName = java.util.UUID.randomUUID().toString() + "_" + file.getOriginalFilename();

            // Создаем путь к папке uploads
            java.nio.file.Path uploadPath = java.nio.file.Paths.get("uploads");
            if (!java.nio.file.Files.exists(uploadPath)) {
                java.nio.file.Files.createDirectories(uploadPath);
            }

            // Сохраняем физический файл
            java.nio.file.Path filePath = uploadPath.resolve(fileName);
            java.nio.file.Files.copy(file.getInputStream(), filePath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            // Обновляем данные в БД
            mission.setResultFileName(fileName);
            mission.setStatus(MissionStatus.PENDING); // Меняем статус на "Ожидание проверки"

            return missionRepository.save(mission);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка сохранения файла: " + e.getMessage());
        }
    }

    // Удалить миссию (Заказчик передумал)
    public void deleteMission(Long missionId, Long creatorId) {
        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new RuntimeException("Миссия не найдена"));

        if (!mission.getCreator().getId().equals(creatorId)) {
            throw new RuntimeException("Чужую миссию нельзя удалить!");
        }

        if (mission.getStatus() != MissionStatus.OPEN) {
            throw new RuntimeException("Нельзя удалить миссию, которую уже взяли в работу!");
        }

        missionRepository.delete(mission);
    }

    // 6. CONFIRM + PAYMENT (Заказчик проверяет работу и платит)
    @Transactional
    public Mission confirmMission(Long missionId, Long creatorId, Integer rating, String feedback) {
        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new RuntimeException("Миссия не найдена"));

        if (!mission.getCreator().getId().equals(creatorId)) {
            throw new RuntimeException("Нет прав");
        }

        // Записываем отзыв в миссию
        mission.setRating(rating);
        mission.setFeedback(feedback);
        mission.setStatus(MissionStatus.DONE);

        // Логика оплаты (твой существующий код перевода денег...)
        // ...

        // ОБНОВЛЕНИЕ РЕЙТИНГА ИСПОЛНИТЕЛЯ (Helper)
        User helper = mission.getHelper();
        // Простая формула: (текущий_рейтинг + новая_оценка) / 2
        // Для более сложной системы можно считать среднее арифметическое всех миссий
        double currentRating = helper.getRating() != null ? helper.getRating() : 0.0;
        if (currentRating == 0) {
            helper.setRating((double) rating);
        } else {
            helper.setRating((currentRating + rating) / 2.0);
        }

        return missionRepository.save(mission);
    }
    // В файле MissionService.java

    public Mission rejectWork(Long missionId, Long creatorId) {
        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new RuntimeException("Миссия не найдена"));

        // Проверяем, что отказывается именно хозяин миссии
        if (!mission.getCreator().getId().equals(creatorId)) {
            throw new RuntimeException("У вас нет прав для этого действия");
        }

        // Логика отказа:
        mission.setHelper(null);             // Удаляем исполнителя
        mission.setResultFileName(null);     // Удаляем ссылку на плохой файл
        mission.setStatus(MissionStatus.OPEN); // Возвращаем в поиск

        return missionRepository.save(mission);
    }

}