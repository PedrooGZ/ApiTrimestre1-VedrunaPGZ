package com.example.APItrimestre.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.APItrimestre.controller.converter.Converter;
import com.example.APItrimestre.controller.dto.TechnologyBasicDto;
import com.example.APItrimestre.controller.dto.TechnologyFullDto;
import com.example.APItrimestre.persistance.model.Technology;
import com.example.APItrimestre.service.TechnologyService;

import lombok.AllArgsConstructor;

@CrossOrigin
@RestController
@RequestMapping("/api/v1/technologies")
@AllArgsConstructor
public class TechnologyController {
    
    private final TechnologyService technologyService;
    private final Converter converter;

    // GET /technologies -> listado (BASIC DTO)
    @GetMapping
    public ResponseEntity<List<TechnologyBasicDto>> getAllTechnologies() {
        List<Technology> techs = technologyService.getAllTechnologies();
        return techs.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(
                        techs.stream()
                            .map(converter::toTechnologyBasicDto)
                            .toList()
                  );
    }

    // GET /technologies/search/{name} -> busqueda por nombre (BASIC DTO)
    @GetMapping("/search/{name}")
    public ResponseEntity<List<TechnologyBasicDto>> getTechnologiesByName(@PathVariable String name) {
        List<Technology> techs = technologyService.getTechnologiesByName(name);
        return techs.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(
                        techs.stream()
                            .map(converter::toTechnologyBasicDto)
                            .toList()
                  );
    }

    // POST /technologies -> crea tecnologia (recibe/devuelve FULL DTO)
    @PostMapping
    public ResponseEntity<TechnologyFullDto> createTechnology(@RequestBody TechnologyFullDto techDto) {
        Technology tech = converter.toTechnologyEntity(techDto);
        Technology created = technologyService.createTechnology(tech);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(converter.toTechnologyFullDto(created));
    }

    // DELETE /technologies/{id} -> elimina tecnologia
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTechnology(@PathVariable Integer id) {
        Technology tech = technologyService.getTechnologyById(id);
        if (tech == null) return ResponseEntity.notFound().build();
        technologyService.deleteTechnology(id);
        return ResponseEntity.noContent().build();
    }
}
