package com.example.APItrimestre.service;

import java.util.List;

import com.example.APItrimestre.persistance.model.Project;
import com.example.APItrimestre.persistance.model.Status;



public interface ProjectService {

     // Listar todos los proyectos
    List<Project> getAllProjects();

    // Obtener proyecto por Id
    Project getProjectById(Integer id);

    // Buscar proyectos por palabra en el nombre
    List<Project> searchProjectsByName(String word);

    // Crear un proyecto
    Project createProject(Project project);

    // Actualizar proyecto
    Project updateProject(Integer id, Project project);

    // Eliminar proyecto
    void deleteProject(Integer id);
}
