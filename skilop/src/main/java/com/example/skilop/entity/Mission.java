package com.example.skilop.entity;

import com.example.skilop.entity.enums.MissionStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "missions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Mission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "helper_id")
    private User helper;

    @Column(nullable = false)
    private String title;

    // В файле Mission.java добавь эти поля:

    private Integer rating; // Оценка от 1 до 5

    @Column(columnDefinition = "TEXT")
    private String feedback; // Текст отзыва

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Integer reward;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false)
    private MissionStatus status = MissionStatus.OPEN;

    // НОВОЕ ПОЛЕ ДЛЯ ФАЙЛА
    @Column(name = "result_file_name")
    private String resultFileName;

    @CreationTimestamp
    private LocalDateTime createdAt;
}