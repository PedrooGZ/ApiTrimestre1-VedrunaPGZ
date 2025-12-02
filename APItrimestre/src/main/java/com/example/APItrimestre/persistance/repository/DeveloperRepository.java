package com.example.APItrimestre.persistance.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.APItrimestre.persistance.model.Developer;

@Repository
// Repositorio de Developer con busqueda por nombre (contains, case-insensitive)
public interface DeveloperRepository extends JpaRepository<Developer,Integer>{

    List<Developer> findByNameContainingIgnoreCase(String name);
}
