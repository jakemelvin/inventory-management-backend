package com.loic.gestiondestock.controller;

import com.loic.gestiondestock.controller.api.VentesApi;
import com.loic.gestiondestock.dto.VentesRequestDto;
import com.loic.gestiondestock.dto.VentesResponseDto;
import com.loic.gestiondestock.service.VentesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;

@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'VENDEUR', 'ENTREPRISE')")
@RestController
public class VentesController implements VentesApi {

    private final VentesService ventesService;

    @Autowired
    public VentesController(VentesService ventesService) {
        this.ventesService = ventesService;
    }

    @Override
    public ResponseEntity<VentesResponseDto> save(VentesRequestDto ventesDto) {
        VentesResponseDto savedVente = ventesService.save(ventesDto);
        return ResponseEntity.ok(savedVente);
    }

    @Override
    public VentesResponseDto findById(@PathVariable("idVente") Integer id) {
        return ventesService.findById(id);
    }

    @Override
    public VentesResponseDto findByCodeVente(@PathVariable("codeVente") String codeVente) {
        return ventesService.findByCodeVente(codeVente);
    }

    @Override
    public List<VentesResponseDto> findAll() {
        return ventesService.findAll();
    }

    @Override
    public void delete(@PathVariable("idVente") Integer id) {
        ventesService.delete(id);
    }

    @Override
    public ResponseEntity<VentesResponseDto> update(@PathVariable("idVente") Integer idVente, VentesRequestDto ventesDto) {
        VentesResponseDto updatedVente = ventesService.update(idVente, ventesDto);
        return ResponseEntity.ok(updatedVente);
    }
} 