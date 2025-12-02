package com.example.APItrimestre.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.APItrimestre.persistance.model.Developer;
import com.example.APItrimestre.persistance.repository.DeveloperRepository;
import com.example.APItrimestre.service.DeveloperService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class DeveloperServiceImpl implements DeveloperService{
    
    private final DeveloperRepository developerRepository;

    // Devuelve todos los developers
    @Override
    public List<Developer> getAllDevelopers() {
        return developerRepository.findAll();
    }

    // Devuelve developer por id (o null si no existe)
    @Override
    public Developer getDeveloperById(Integer id) {
        return developerRepository.findById(id).orElse(null); // devuelve null si no existe
    }

    // Busca developers cuyo nombre contenga el texto (case-insensitive)
    @Override
    public List<Developer> getDevelopersByName(String name) {
        return developerRepository.findByNameContainingIgnoreCase(name);
    }

    // Crea un developer nuevo
    @Override
    public Developer createDeveloper(Developer developer) {
        return developerRepository.save(developer);
    }

    // Actualiza un developer existente; null si no existe
    @Override
    public Developer updateDeveloper(Integer id, Developer developer) {
        Developer existing = developerRepository.findById(id).orElse(null);
        if (existing != null) {
            existing.setName(developer.getName());
            existing.setSurname(developer.getSurname());
            existing.setEmail(developer.getEmail());
            existing.setLinUrl(developer.getLinUrl());
            existing.setGitUrl(developer.getGitUrl());
            return developerRepository.save(existing);
        }
        return null;
    }

    // Borra un developer por id
    @Override
    public void deleteDeveloper(Integer id) {
        developerRepository.deleteById(id);
    }

}
