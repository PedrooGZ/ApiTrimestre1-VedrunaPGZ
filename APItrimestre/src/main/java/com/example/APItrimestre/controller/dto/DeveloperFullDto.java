package com.example.APItrimestre.controller.dto;

import lombok.Data;
import java.util.List;

@Data
// DTO completo de developer: datos principales y proyectos basicos asociados
public class DeveloperFullDto {
    private Integer id;
    private String name;
    private String surname;
    private String email;
    private String linUrl;
    private String gitUrl;

    private List<ProjectBasicDto> projects;
}
