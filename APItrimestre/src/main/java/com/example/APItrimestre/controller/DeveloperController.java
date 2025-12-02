package com.example.APItrimestre.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.APItrimestre.controller.converter.Converter;
import com.example.APItrimestre.controller.dto.DeveloperBasicDto;
import com.example.APItrimestre.controller.dto.DeveloperFullDto;
import com.example.APItrimestre.persistance.model.Developer;
import com.example.APItrimestre.service.DeveloperService;

import lombok.AllArgsConstructor;

@CrossOrigin
@RestController
@RequestMapping("/api/v1/developers")
@AllArgsConstructor
public class DeveloperController {

    private final DeveloperService developerService;
    private final Converter converter;

    // GET /developers -> listado de developers (BASIC DTO)
    @GetMapping
    public ResponseEntity<List<DeveloperBasicDto>> getAllDevelopers() {
        List<Developer> developers = developerService.getAllDevelopers();
        return developers.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(
                        developers.stream()
                                .map(converter::toDeveloperBasicDto)
                                .toList()
                  );
    }

    // GET /developers/{id} -> developer por id (FULL DTO)
    @GetMapping("/{id}")
    public ResponseEntity<DeveloperFullDto> getDeveloperById(@PathVariable Integer id) {
        Developer developer = developerService.getDeveloperById(id);
        return (developer != null)
                ? ResponseEntity.ok(converter.toDeveloperFullDto(developer))
                : ResponseEntity.notFound().build();
    }

    // GET /developers/search/{name} -> developers cuyo nombre contiene name (BASIC DTO)
    @GetMapping("/search/{name}")
    public ResponseEntity<List<DeveloperBasicDto>> getDevelopersByName(@PathVariable String name) {
        List<Developer> developers = developerService.getDevelopersByName(name);
        return developers.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(
                        developers.stream()
                                .map(converter::toDeveloperBasicDto)
                                .toList()
                  );
    }

    // POST /developers -> crea developer (recibe/devuelve FULL DTO)
    @PostMapping
    public ResponseEntity<DeveloperFullDto> createDeveloper(@RequestBody DeveloperFullDto developerDto) {
        Developer developer = converter.toDeveloperEntity(developerDto);
        Developer created = developerService.createDeveloper(developer);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(converter.toDeveloperFullDto(created));
    }

    // PUT /developers/{id} -> actualiza developer (recibe/devuelve FULL DTO)
    @PutMapping("/{id}")
    public ResponseEntity<DeveloperFullDto> updateDeveloper(@RequestBody DeveloperFullDto developerDto,
                                                            @PathVariable Integer id) {
        Developer developer = converter.toDeveloperEntity(developerDto);
        Developer updated = developerService.updateDeveloper(id, developer);
        return (updated != null)
                ? ResponseEntity.ok(converter.toDeveloperFullDto(updated))
                : ResponseEntity.notFound().build();
    }

    // DELETE /developers/{id} -> elimina developer
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDeveloper(@PathVariable Integer id) {
        Developer developer = developerService.getDeveloperById(id);
        if (developer == null) {
            return ResponseEntity.notFound().build();
        }
        developerService.deleteDeveloper(id);
        return ResponseEntity.noContent().build();
    }
}
