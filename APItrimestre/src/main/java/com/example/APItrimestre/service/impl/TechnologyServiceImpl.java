package com.example.APItrimestre.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.APItrimestre.persistance.model.Technology;
import com.example.APItrimestre.persistance.repository.TechnologyRepository;
import com.example.APItrimestre.service.TechnologyService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class TechnologyServiceImpl implements TechnologyService {

    private final TechnologyRepository technologyRepository;

    // Devuelve todas las tecnologias
    @Override
    public List<Technology> getAllTechnologies() {
        return technologyRepository.findAll();
    }

    // Devuelve tecnologia por id (o null si no existe)
    @Override
    public Technology getTechnologyById(Integer id) {
        return technologyRepository.findById(id).orElse(null);
    }

    // Busca tecnologias por nombre (contains, case-insensitive)
    @Override
    public List<Technology> getTechnologiesByName(String name) {
        return technologyRepository.findByTechNameContainingIgnoreCase(name);
    }

    // Crea una tecnologia nueva
    @Override
    public Technology createTechnology(Technology technology) {
        return technologyRepository.save(technology);
    }

    // Borra una tecnologia por id
    @Override
    public void deleteTechnology(Integer id) {
        technologyRepository.deleteById(id);
    }
}
