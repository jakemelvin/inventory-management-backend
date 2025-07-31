package com.loic.gestiondestock.controller;

import com.loic.gestiondestock.controller.api.CommandeFournisseurApi;
import com.loic.gestiondestock.dto.CommandeFournisseurRequestDto;
import com.loic.gestiondestock.dto.CommandeFournisseurResponseDto;
import com.loic.gestiondestock.service.CommandeFournisseurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;

@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'ENTREPRISE')")
@RestController
public class CommandeFournisseurController implements CommandeFournisseurApi {

    private final CommandeFournisseurService commandeFournisseurService;

    @Autowired
    public CommandeFournisseurController(CommandeFournisseurService commandeFournisseurService) {
        this.commandeFournisseurService = commandeFournisseurService;
    }

    @Override
    public ResponseEntity<CommandeFournisseurResponseDto> save(CommandeFournisseurRequestDto commandeFournisseurDto) {
        CommandeFournisseurResponseDto savedCommande = commandeFournisseurService.save(commandeFournisseurDto);
        return ResponseEntity.ok(savedCommande);
    }

    @Override
    public CommandeFournisseurResponseDto findById(@PathVariable("idCommandeFournisseur") Integer id) {
        return commandeFournisseurService.findById(id);
    }

    @Override
    public CommandeFournisseurResponseDto findByCodeCommandeFournisseur(@PathVariable("codeCommandeFournisseur") String codeCommandeFournisseur) {
        return commandeFournisseurService.findByCodeCommandeFournisseur(codeCommandeFournisseur);
    }

    @Override
    public List<CommandeFournisseurResponseDto> findAll() {
        return commandeFournisseurService.findAll();
    }

    @Override
    public void delete(@PathVariable("idCommandeFournisseur") Integer id) {
        commandeFournisseurService.delete(id);
    }

    @Override
    public ResponseEntity<CommandeFournisseurResponseDto> update(@PathVariable("idCommandeFournisseur") Integer idCommandeFournisseur, CommandeFournisseurRequestDto commandeFournisseurDto) {
        CommandeFournisseurResponseDto updatedCommande = commandeFournisseurService.update(idCommandeFournisseur, commandeFournisseurDto);
        return ResponseEntity.ok(updatedCommande);
    }
} 