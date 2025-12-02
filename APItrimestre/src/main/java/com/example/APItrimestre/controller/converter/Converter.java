package com.example.APItrimestre.controller.converter;

import org.springframework.stereotype.Component;

import com.example.APItrimestre.controller.dto.*;
import com.example.APItrimestre.persistance.model.*;

@Component
public class Converter {
    // Centralizado: mapea entidades <-> DTOs. Relaciones se resuelven null-safe para evitar NPE.
    // Las referencias a otras entidades se resuelven fuera (controller/servicio) para no crear transitorios.

    // PROJECT
    // Convierte Project -> ProjectBasicDto (solo datos minimos)
    public ProjectBasicDto toProjectBasicDto(Project p){
        ProjectBasicDto dto = new ProjectBasicDto();
        dto.setId(p.getId()); 
        dto.setName(p.getName()); 
        dto.setPicture(p.getPicture());
        return dto;
    }

    // Convierte Project -> ProjectFullDto (incluye relaciones, null-safe)
    public ProjectFullDto toProjectFullDto(Project p){
        ProjectFullDto dto = new ProjectFullDto();
        dto.setId(p.getId()); 
        dto.setName(p.getName()); 
        dto.setDescription(p.getDescription());
        dto.setStartDate(p.getStarDate()); 
        dto.setEndDate(p.getEndDate());
        dto.setRepUrl(p.getRepUrl()); 
        dto.setDemUrl(p.getDemUrl()); 
        dto.setPicture(p.getPicture());
        dto.setStatus(toStatusDto(p.getStatus()));
        // null-safe en relaciones para evitar NPE
        dto.setDevelopers(
            (p.getDevelopersWorking() == null)
                ? java.util.List.of()
                : p.getDevelopersWorking().stream().map(this::toDeveloperBasicDto).toList()
        );
        dto.setTechnologies(
            (p.getTechnologiesUsed() == null)
                ? java.util.List.of()
                : p.getTechnologiesUsed().stream().map(this::toTechnologyBasicDto).toList()
        );
        return dto;
    }

    // Convierte ProjectFullDto -> Project (solo atributos simples)
    public Project toProjectEntity(ProjectFullDto dto){
        Project p = new Project();
        p.setId(dto.getId()); 
        p.setName(dto.getName()); 
        p.setDescription(dto.getDescription());
        p.setStarDate(dto.getStartDate()); 
        p.setEndDate(dto.getEndDate());
        p.setRepUrl(dto.getRepUrl()); 
        p.setDemUrl(dto.getDemUrl()); 
        p.setPicture(dto.getPicture());
        // No asignamos status/devs/techs aqui para evitar entidades transitorias; se resuelven en controller/servicio
        return p;
    }


    // Convierte ProjectBasicDto -> Project (solo id/nombre/imagen)
    private Project toProjectEntityFromBasic(ProjectBasicDto dto){
        Project p = new Project();
        p.setId(dto.getId()); 
        p.setName(dto.getName()); 
        p.setPicture(dto.getPicture());
        return p;
    }



    // DEVELOPER
    // Convierte Developer -> DeveloperBasicDto
    public DeveloperBasicDto toDeveloperBasicDto(Developer d){
        DeveloperBasicDto dto = new DeveloperBasicDto();
        dto.setId(d.getId()); 
        dto.setName(d.getName()); 
        dto.setSurname(d.getSurname());
        return dto;
    }

    // Convierte Developer -> DeveloperFullDto
    public DeveloperFullDto toDeveloperFullDto(Developer d){
        DeveloperFullDto dto = new DeveloperFullDto();
        dto.setId(d.getId()); 
        dto.setName(d.getName()); 
        dto.setSurname(d.getSurname());
        dto.setEmail(d.getEmail()); 
        dto.setLinUrl(d.getLinUrl()); 
        dto.setGitUrl(d.getGitUrl());
        dto.setProjects(d.getProjects().stream().map(this::toProjectBasicDto).toList());
        return dto;
    }

    // Convierte DeveloperBasicDto -> Developer (solo datos basicos)
    public Developer toDeveloperEntityFromBasic(DeveloperBasicDto dto){
        Developer d = new Developer();
        d.setId(dto.getId()); 
        d.setName(dto.getName()); 
        d.setSurname(dto.getSurname());
        return d;
    }

    // Convierte DeveloperFullDto -> Developer (incluye proyectos basicos)
    public Developer toDeveloperEntity(DeveloperFullDto dto){
        Developer d = new Developer();
        d.setId(dto.getId()); 
        d.setName(dto.getName()); 
        d.setSurname(dto.getSurname());
        d.setEmail(dto.getEmail()); 
        d.setLinUrl(dto.getLinUrl()); 
        d.setGitUrl(dto.getGitUrl());
        d.setProjects(dto.getProjects().stream().map(this::toProjectEntityFromBasic).toList());
        return d;
    }


    // STATUS
    // Convierte Status -> StatusDto (null-safe)
    public StatusDto toStatusDto(Status s){
        if (s == null) return null; // null-safe
        StatusDto dto = new StatusDto();
        dto.setStatusId(s.getStatusId()); 
        dto.setStatusName(s.getStatusName());
        return dto;
    }

    // Convierte StatusDto -> Status
    public Status toStatusEntity(StatusDto dto){
        Status s = new Status();
        s.setStatusId(dto.getStatusId()); 
        s.setStatusName(dto.getStatusName());
        return s;
    }


    // TECHNOLOGY
    // Convierte Technology -> TechnologyBasicDto
    public TechnologyBasicDto toTechnologyBasicDto(Technology t){
        TechnologyBasicDto dto = new TechnologyBasicDto();
        dto.setTechId(t.getTechId()); 
        dto.setTechName(t.getTechName());
        return dto;
    }

    // Convierte Technology -> TechnologyFullDto
    public TechnologyFullDto toTechnologyFullDto(Technology t){
        TechnologyFullDto dto = new TechnologyFullDto();
        dto.setTechId(t.getTechId()); 
        dto.setTechName(t.getTechName());
        dto.setProjects(t.getProjects().stream().map(this::toProjectBasicDto).toList());
        return dto;
    }

    // Convierte TechnologyBasicDto -> Technology (solo datos basicos)
    public Technology toTechnologyEntityFromBasic(TechnologyBasicDto dto){
        Technology t = new Technology();
        t.setTechId(dto.getTechId()); 
        t.setTechName(dto.getTechName());
        return t;
    }

    // Convierte TechnologyFullDto -> Technology (incluye proyectos basicos)
    public Technology toTechnologyEntity(TechnologyFullDto dto){
        Technology t = new Technology();
        t.setTechId(dto.getTechId()); 
        t.setTechName(dto.getTechName());
        t.setProjects(dto.getProjects().stream().map(this::toProjectEntityFromBasic).toList());
        return t;
    }

    
}
