package com.example.APItrimestre.service;

import java.util.List;

import com.example.APItrimestre.persistance.model.Developer;

public interface DeveloperService {

    // Listar todos los developers
    List<Developer> getAllDevelopers();

    // Obtener developer por id
    Developer getDeveloperById(Integer id);

    // Buscar developers por nombre
    List<Developer> getDevelopersByName(String name);

    // Crear developer
    Developer createDeveloper(Developer developer);

    // Actualizar developer
    Developer updateDeveloper(Integer id, Developer developer);

    // Eliminar developer
    void deleteDeveloper(Integer id);
    
}
