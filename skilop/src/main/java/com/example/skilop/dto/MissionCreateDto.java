package com.example.skilop.dto;

import lombok.Data;

@Data
public class MissionCreateDto {
    private String title;
    private String description;
    private Integer reward;
}