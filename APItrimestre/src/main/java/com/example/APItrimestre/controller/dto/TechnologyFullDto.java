package com.example.APItrimestre.controller.dto;

import lombok.Data;
import java.util.List;

@Data
// DTO completo de tecnologia: incluye proyectos basicos asociados
public class TechnologyFullDto {
    private Integer techId;
    private String techName;

    private List<ProjectBasicDto> projects;
}
