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
import com.example.APItrimestre.controller.dto.StatusDto;
import com.example.APItrimestre.persistance.model.Status;
import com.example.APItrimestre.service.StatusService;

import lombok.AllArgsConstructor;

@CrossOrigin
@RestController
@RequestMapping("/api/v1/status")
@AllArgsConstructor
public class StatusController {

    private final StatusService statusService;
    private final Converter converter;

    // GET /status -> listado de status (DTO)
    @GetMapping
    public ResponseEntity<List<StatusDto>> getAllStatus() {
        List<Status> statuses = statusService.getAllStatus();
        return statuses.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(
                        statuses.stream()
                                .map(converter::toStatusDto)
                                .toList()
                  );
    }

    // GET /status/{id} -> status por id (DTO)
    @GetMapping("/{id}")
    public ResponseEntity<StatusDto> getStatusById(@PathVariable Integer id) {
        Status status = statusService.getStatusById(id);
        return (status != null)
                ? ResponseEntity.ok(converter.toStatusDto(status))
                : ResponseEntity.notFound().build();
    }

    // GET /status/search/{name} -> status que contienen name (DTO)
    @GetMapping("/search/{name}")
    public ResponseEntity<List<StatusDto>> getStatusByName(@PathVariable String name) {
        List<Status> statuses = statusService.getStatusByName(name);
        return statuses.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(
                        statuses.stream()
                                .map(converter::toStatusDto)
                                .toList()
                  );
    }

    // POST /status -> crea status (recibe/devuelve DTO)
    @PostMapping
    public ResponseEntity<StatusDto> createStatus(@RequestBody StatusDto statusDto) {
        Status status = converter.toStatusEntity(statusDto);
        Status created = statusService.createStatus(status);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(converter.toStatusDto(created));
    }

    // PUT /status/{id} -> actualiza status
    @PutMapping("/{id}")
    public ResponseEntity<StatusDto> updateStatus(@PathVariable Integer id,
                                                  @RequestBody StatusDto statusDto) {
        Status status = converter.toStatusEntity(statusDto);
        Status updated = statusService.updateStatus(id, status);
        return (updated != null)
                ? ResponseEntity.ok(converter.toStatusDto(updated))
                : ResponseEntity.notFound().build();
    }

    // DELETE /status/{id} -> elimina status
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStatus(@PathVariable Integer id) {
        Status status = statusService.getStatusById(id);
        if (status == null) return ResponseEntity.notFound().build();
        statusService.deleteStatus(id);
        return ResponseEntity.noContent().build();
    }
}
