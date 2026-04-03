package com.example.skilop.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Убрали @Builder.Default, так как тут нет '= ...'
    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    private String skills;

    // А вот тут @Builder.Default НУЖЕН, потому что есть '= 0'
    @Builder.Default
    @Column(nullable = false)
    private Integer balance = 0;

    @Builder.Default
    @Column(nullable = false)
    private Double rating = 0.0;
}