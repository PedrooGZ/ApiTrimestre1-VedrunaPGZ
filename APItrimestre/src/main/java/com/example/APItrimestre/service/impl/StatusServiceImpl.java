package com.example.APItrimestre.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.APItrimestre.persistance.model.Status;
import com.example.APItrimestre.persistance.repository.StatusRepository;
import com.example.APItrimestre.service.StatusService;


import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class StatusServiceImpl implements StatusService{
    
    private final StatusRepository statusRepository;

    // Devuelve todos los status
    @Override
    public List<Status> getAllStatus() {
        return statusRepository.findAll();
    }

    // Devuelve status por id (o null si no existe)
    @Override
    public Status getStatusById(Integer id) {
        return statusRepository.findById(id).orElse(null);
    }

    // Busca status por nombre (contains, case-insensitive)
    @Override
    public List<Status> getStatusByName(String name) {
        return statusRepository.findByStatusNameContainingIgnoreCase(name);
    }

    // Crea un status nuevo
    @Override
    public Status createStatus(Status status) {
        return statusRepository.save(status);
    }

    // Actualiza un status existente; null si no existe
    @Override
    public Status updateStatus(Integer id, Status status) {
        Status existing = statusRepository.findById(id).orElse(null);
        if (existing != null) {
            existing.setStatusName(status.getStatusName());
            return statusRepository.save(existing);
        }
        return null;
    }

    // Borra un status por id
    @Override
    public void deleteStatus(Integer id) {
        statusRepository.deleteById(id);

    }
}
