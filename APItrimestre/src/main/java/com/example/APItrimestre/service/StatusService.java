package com.example.APItrimestre.service;

import java.util.List;

import com.example.APItrimestre.persistance.model.Status;



public interface StatusService {

    // Listar todos los status
    List<Status> getAllStatus();

    // Obtener status por id
    Status getStatusById(Integer id);

    // Buscar status por nombre
    List<Status> getStatusByName(String name);

    // Crear status
    Status createStatus(Status status);

    // Actualizar status
    Status updateStatus(Integer id, Status status);

    // Eliminar status
    void deleteStatus(Integer id);
    
}
