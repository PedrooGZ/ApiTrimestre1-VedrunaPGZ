package com.example.APItrimestre.controller.dto;

import lombok.Data;

@Data
// DTO basico de proyecto: id, nombre e imagen
public class ProjectBasicDto {
    private Integer id;
    private String name;
    private String picture;
}
