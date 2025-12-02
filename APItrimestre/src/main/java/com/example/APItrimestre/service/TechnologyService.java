package com.example.APItrimestre.service;

import java.util.List;

import com.example.APItrimestre.persistance.model.Technology;

public interface TechnologyService {

    // Listar todas las tecnologias
    List<Technology> getAllTechnologies();

    // Obtener tecnologia por id
    Technology getTechnologyById(Integer id);

    // Buscar tecnologias por nombre
    List<Technology> getTechnologiesByName(String name);

    // Crear tecnologia
    Technology createTechnology(Technology technology);

    // Eliminar tecnologia
    void deleteTechnology(Integer id);
    
}
