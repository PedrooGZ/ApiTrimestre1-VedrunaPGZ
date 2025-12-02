package com.example.APItrimestre.controller.dto;

import lombok.Data;

@Data
// DTO basico de developer: id, nombre y apellidos
public class DeveloperBasicDto {
    private Integer id;
    private String name;
    private String surname;
}
