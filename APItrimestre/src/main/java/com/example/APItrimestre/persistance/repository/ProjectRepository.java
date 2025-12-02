package com.example.APItrimestre.persistance.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.APItrimestre.persistance.model.Project;

@Repository
// Repositorio de Project con busqueda por nombre (contains, case-insensitive)
public interface ProjectRepository extends JpaRepository<Project,Integer>{

    List<Project> findByNameContainingIgnoreCase(String word);
}
