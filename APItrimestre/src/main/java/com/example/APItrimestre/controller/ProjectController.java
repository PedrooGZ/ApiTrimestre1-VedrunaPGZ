package com.example.APItrimestre.controller;

import com.example.APItrimestre.controller.converter.Converter;
import com.example.APItrimestre.controller.dto.DeveloperBasicDto;
import com.example.APItrimestre.controller.dto.ProjectFullDto;
import com.example.APItrimestre.controller.dto.StatusDto;
import com.example.APItrimestre.controller.dto.TechnologyBasicDto;
import com.example.APItrimestre.persistance.model.Developer;
import com.example.APItrimestre.persistance.model.Project;
import com.example.APItrimestre.persistance.model.Status;
import com.example.APItrimestre.persistance.model.Technology;
import com.example.APItrimestre.service.DeveloperService;
import com.example.APItrimestre.service.ProjectService;
import com.example.APItrimestre.service.StatusService;
import com.example.APItrimestre.service.TechnologyService;

import lombok.AllArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@CrossOrigin
@RestController
@RequestMapping("/api/v1/projects")
@AllArgsConstructor
public class ProjectController {

    private final ProjectService projectService;
    private final Converter converter;
    private final DeveloperService developerService;
    private final TechnologyService technologyService;
    private final StatusService statusService;

    // GET /projects -> devuelve todos los proyectos como FULL DTO (incluye status/devs/techs)
    @GetMapping
    @Transactional(readOnly = true) // mantiene la session abierta para cargar relaciones LAZY
    public ResponseEntity<List<ProjectFullDto>> getAllProjects() {
        List<Project> projects = projectService.getAllProjects();
        return projects.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(
                        projects.stream()
                                .map(converter::toProjectFullDto)
                                .toList()
                );
    }

    // GET /projects/id/{id} -> obtiene un proyecto concreto (FULL DTO)
    @GetMapping("/id/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<ProjectFullDto> getProjectById(@PathVariable Integer id) {
        Project project = projectService.getProjectById(id);
        return (project == null)
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(converter.toProjectFullDto(project));
    }

    // GET /projects/search/{word} -> busca proyectos por palabra en nombre (FULL DTO)
    @GetMapping("/search/{word}")
    @Transactional(readOnly = true)
    public ResponseEntity<List<ProjectFullDto>> getProjectsByWord(@PathVariable String word) {
        List<Project> projects = projectService.searchProjectsByName(word);
        return projects.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(
                        projects.stream()
                                .map(converter::toProjectFullDto)
                                .toList()
                );
    }

    // POST /projects -> crea un proyecto nuevo (recibe y devuelve FULL DTO)
    @PostMapping
    @Transactional // mantiene la session para resolver/sincronizar relaciones
    public ResponseEntity<ProjectFullDto> createProject(@RequestBody ProjectFullDto projectDto) {
        Project project = converter.toProjectEntity(projectDto);
        // Resolver status/developers/technologies con entidades gestionadas
        project.setStatus(resolveStatus(projectDto.getStatus()));
        project.setDevelopersWorking(resolveDevelopers(projectDto.getDevelopers()));
        project.setTechnologiesUsed(resolveTechnologies(projectDto.getTechnologies()));
        Project saved = projectService.createProject(project);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(converter.toProjectFullDto(saved));
    }

    // PUT /projects/{id} -> edita un proyecto existente (recibe y devuelve FULL DTO)
    @PutMapping("/{id}")
    @Transactional // mantiene la session para resolver/sincronizar relaciones
    public ResponseEntity<ProjectFullDto> updateProject(
            @PathVariable Integer id,
            @RequestBody ProjectFullDto projectDto) {

        Project current = projectService.getProjectById(id); // necesitamos estado actual
        if (current == null) {
            return ResponseEntity.notFound().build();
        }

        Project project = converter.toProjectEntity(projectDto);
        // Resolver status/developers/technologies con entidades gestionadas.
        // Si no vienen en el DTO, conservamos las relaciones actuales.
        Status resolvedStatus = resolveStatus(projectDto.getStatus());
        project.setStatus(resolvedStatus != null ? resolvedStatus : current.getStatus());

        // Si el DTO trae lista vacia -> borrar relaciones; si es null -> conservar lo actual
        List<Developer> resolvedDevs = (projectDto.getDevelopers() == null)
                ? new java.util.ArrayList<>(current.getDevelopersWorking() == null ? java.util.List.of() : current.getDevelopersWorking())
                : resolveDevelopers(projectDto.getDevelopers());
        project.setDevelopersWorking(resolvedDevs);

        // Mismo criterio para tecnologias
        List<Technology> resolvedTechs = (projectDto.getTechnologies() == null)
                ? new java.util.ArrayList<>(current.getTechnologiesUsed() == null ? java.util.List.of() : current.getTechnologiesUsed())
                : resolveTechnologies(projectDto.getTechnologies());
        project.setTechnologiesUsed(resolvedTechs);

        Project updated = projectService.updateProject(id, project);

        return (updated == null)
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(converter.toProjectFullDto(updated));
    }

    // DELETE /projects/{id} -> elimina un proyecto
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Integer id) {
        Project project = projectService.getProjectById(id);
        if (project == null) {
            return ResponseEntity.notFound().build();
        }
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }

    // Helpers: resolver IDs a entidades gestionadas antes de persistir
    private List<Developer> resolveDevelopers(List<DeveloperBasicDto> list) {
        if (list == null) return new java.util.ArrayList<>();
        return list.stream()
                .map(d -> developerService.getDeveloperById(d.getId()))
                .filter(Objects::nonNull)
                .collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new));
    }

    private List<Technology> resolveTechnologies(List<TechnologyBasicDto> list) {
        if (list == null) return new java.util.ArrayList<>();
        return list.stream()
                .map(t -> technologyService.getTechnologyById(t.getTechId()))
                .filter(Objects::nonNull)
                .collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new));
    }

    private Status resolveStatus(StatusDto dto) {
        if (dto == null || dto.getStatusId() == null) return null;
        return statusService.getStatusById(dto.getStatusId());
    }
}
