package com.isninfo.resafacile.controller;

import com.isninfo.resafacile.dto.SalleRequest;
import com.isninfo.resafacile.dto.SalleResponse;
import com.isninfo.resafacile.mapper.SalleMapper;
import com.isninfo.resafacile.model.Salle;
import com.isninfo.resafacile.service.SalleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Épisode 9 : GET et POST sur /api/salles.
 */
@RestController
@RequestMapping("/api/salles")
public class SalleController {

    private final SalleService salleService;

    public SalleController(SalleService salleService) {
        this.salleService = salleService;
    }

    @GetMapping
    public List<SalleResponse> toutes() {
        return salleService.trouverToutes().stream()
                .map(SalleMapper::toResponse)
                .toList();
    }

    @PostMapping
    public ResponseEntity<SalleResponse> creer(@Valid @RequestBody SalleRequest requete) {
        Salle creee = salleService.creerSalle(SalleMapper.toEntity(requete));
        return ResponseEntity.status(HttpStatus.CREATED).body(SalleMapper.toResponse(creee));
    }
}
