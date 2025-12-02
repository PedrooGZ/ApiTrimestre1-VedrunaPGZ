package com.example.APItrimestre.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;

import com.example.APItrimestre.persistance.model.Project;
import com.example.APItrimestre.persistance.repository.ProjectRepository;
import com.example.APItrimestre.service.ProjectService;

import com.example.APItrimestre.persistance.model.Status;
import com.example.APItrimestre.persistance.model.Developer;
import com.example.APItrimestre.persistance.model.Technology;
import com.example.APItrimestre.persistance.repository.DeveloperRepository;
import com.example.APItrimestre.persistance.repository.TechnologyRepository;
import lombok.AllArgsConstructor;

@AllArgsConstructor
@Service
public class ProjectServiceImpl implements ProjectService{

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final TechnologyRepository technologyRepository;

    // Devuelve todos los proyectos
    @Override
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    // Devuelve proyecto por id (o null si no existe)
    @Override
    public Project getProjectById(Integer id) {
        return projectRepository.findById(id).orElse(null);
    }

    // Busca proyectos por palabra en el nombre (contains, case-insensitive)
    @Override
    public List<Project> searchProjectsByName(String word) {
        return projectRepository.findByNameContainingIgnoreCase(word);
    }

    // Crea proyecto y sincroniza lado propietario de las relaciones many-to-many
    @Override
    public Project createProject(Project project) {
        Project saved = projectRepository.save(project);
        syncDevelopers(saved, List.of(), saved.getDevelopersWorking());
        syncTechnologies(saved, List.of(), saved.getTechnologiesUsed());
        return saved;
    }

    // Actualiza proyecto y sincroniza altas/bajas en relaciones many-to-many
    @Override
    public Project updateProject(Integer id, Project project) {
        Project existing = projectRepository.findById(id).orElse(null);
        if (existing != null) {
            List<Developer> oldDevs = existing.getDevelopersWorking() == null ? List.of() : new ArrayList<>(existing.getDevelopersWorking());
            List<Technology> oldTechs = existing.getTechnologiesUsed() == null ? List.of() : new ArrayList<>(existing.getTechnologiesUsed());

            existing.setName(project.getName());
            existing.setDescription(project.getDescription());
            existing.setStarDate(project.getStarDate());
            existing.setEndDate(project.getEndDate());
            existing.setRepUrl(project.getRepUrl());
            existing.setDemUrl(project.getDemUrl());
            existing.setPicture(project.getPicture());
            existing.setStatus(project.getStatus());
            existing.setDevelopersWorking(project.getDevelopersWorking());
            existing.setTechnologiesUsed(project.getTechnologiesUsed());

            Project saved = projectRepository.save(existing);
            syncDevelopers(saved, oldDevs, saved.getDevelopersWorking());
            syncTechnologies(saved, oldTechs, saved.getTechnologiesUsed());
            return saved;
        }
        return null;
    }

    // Borra proyecto por id
    @Override
    public void deleteProject(Integer id) {
        projectRepository.deleteById(id);
    }


    // -----------------------------------------------------
    // Helpers: sincronizar lado propietario ManyToMany (Developer.projects, Technology.projects)
    // -----------------------------------------------------

    // Ajusta Developer.projects para reflejar el Project actual (añadir/quitar)
    private void syncDevelopers(Project project, List<Developer> oldDevs, List<Developer> newDevs) {
        List<Developer> current = newDevs == null ? List.of() : newDevs;
        List<Developer> previous = oldDevs == null ? List.of() : oldDevs;

        // añadir proyecto en devs actuales
        for (Developer d : current) {
            List<Project> list = d.getProjects() == null ? new ArrayList<>() : new ArrayList<>(d.getProjects());
            if (project.getId() != null && list.stream().noneMatch(p -> Objects.equals(p.getId(), project.getId()))) {
                list.add(project);
            }
            d.setProjects(list);
            developerRepository.save(d);
        }
        // quitar proyecto de devs que ya no estan
        for (Developer d : previous) {
            if (current.stream().noneMatch(x -> Objects.equals(x.getId(), d.getId()))) {
                if (d.getProjects() != null) {
                    List<Project> list = new ArrayList<>(d.getProjects());
                    list.removeIf(p -> Objects.equals(p.getId(), project.getId()));
                    d.setProjects(list);
                    developerRepository.save(d);
                }
            }
        }
    }

    // Ajusta Technology.projects para reflejar el Project actual (añadir/quitar)
    private void syncTechnologies(Project project, List<Technology> oldTechs, List<Technology> newTechs) {
        List<Technology> current = newTechs == null ? List.of() : newTechs;
        List<Technology> previous = oldTechs == null ? List.of() : oldTechs;

        // añadir proyecto en techs actuales
        for (Technology t : current) {
            List<Project> list = t.getProjects() == null ? new ArrayList<>() : new ArrayList<>(t.getProjects());
            if (project.getId() != null && list.stream().noneMatch(p -> Objects.equals(p.getId(), project.getId()))) {
                list.add(project);
            }
            t.setProjects(list);
            technologyRepository.save(t);
        }
        // quitar proyecto de techs que ya no estan
        for (Technology t : previous) {
            if (current.stream().noneMatch(x -> Objects.equals(x.getTechId(), t.getTechId()))) {
                if (t.getProjects() != null) {
                    List<Project> list = new ArrayList<>(t.getProjects());
                    list.removeIf(p -> Objects.equals(p.getId(), project.getId()));
                    t.setProjects(list);
                    technologyRepository.save(t);
                }
            }
        }
    }
}
