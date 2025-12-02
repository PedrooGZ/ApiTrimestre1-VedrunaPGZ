package com.example.APItrimestre.persistance.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.APItrimestre.persistance.model.Technology;

@Repository
// Repositorio de Technology con busqueda por nombre (contains, case-insensitive)
public interface TechnologyRepository extends JpaRepository<Technology,Integer>{
    List<Technology> findByTechNameContainingIgnoreCase(String name);
}
