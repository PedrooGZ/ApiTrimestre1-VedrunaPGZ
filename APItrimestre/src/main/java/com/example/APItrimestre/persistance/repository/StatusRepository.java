package com.example.APItrimestre.persistance.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.APItrimestre.persistance.model.Status;

@Repository
// Repositorio de Status con busqueda por nombre (contains, case-insensitive)
public interface StatusRepository extends JpaRepository<Status, Integer> {
    List<Status> findByStatusNameContainingIgnoreCase(String name);
}
