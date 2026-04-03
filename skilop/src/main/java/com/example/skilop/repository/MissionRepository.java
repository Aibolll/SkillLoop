package com.example.skilop.repository;

import com.example.skilop.entity.Mission;
import com.example.skilop.entity.User;
import com.example.skilop.entity.enums.MissionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MissionRepository extends JpaRepository<Mission, Long> {
    List<Mission> findAllByStatus(MissionStatus status);
    // Находим задачи, где юзер — создатель ИЛИ исполнитель
    List<Mission> findAllByCreatorOrHelper(User creator, User helper);
}