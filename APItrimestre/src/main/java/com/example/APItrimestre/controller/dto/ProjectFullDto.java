package com.example.APItrimestre.controller.dto;

import java.time.LocalDate;
import java.util.List;

import lombok.Data;

@Data
// DTO completo de proyecto: datos principales + status y relaciones basicas
public class ProjectFullDto {
    private Integer id;
    private String name;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private String repUrl;
    private String demUrl;
    private String picture;

    private StatusDto status;

    private List<DeveloperBasicDto> developers;
    private List<TechnologyBasicDto> technologies;
}
