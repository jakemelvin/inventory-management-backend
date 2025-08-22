package com.loic.gestiondestock.controller;

import com.loic.gestiondestock.controller.api.CommandeClientApi;
import com.loic.gestiondestock.dto.CommandeClientRequestDto;
import com.loic.gestiondestock.dto.CommandeClientResponseDto;
import com.loic.gestiondestock.service.CommandeClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'ENTREPRISE', 'USER')")
@RestController
public class CommandeClientController implements CommandeClientApi {

    private final CommandeClientService commandeClientService;

    @Autowired
    public CommandeClientController(CommandeClientService commandeClientService) {
        this.commandeClientService = commandeClientService;
    }

    @Override
    public ResponseEntity<CommandeClientResponseDto> save(@RequestBody CommandeClientRequestDto commandeClientDto) {
        CommandeClientResponseDto savedCommande = commandeClientService.save(commandeClientDto);
        return ResponseEntity.ok(savedCommande);
    }

    @Override
    public ResponseEntity<CommandeClientResponseDto> update(
            @PathVariable("idCommandeClient") Integer idCommandeClient,
            @RequestBody CommandeClientRequestDto commandeClientDto) {
        CommandeClientResponseDto updatedCommande = commandeClientService.update(idCommandeClient, commandeClientDto);
        return ResponseEntity.ok(updatedCommande);
    }

    @Override
    public CommandeClientResponseDto findById(@PathVariable("idCommandeClient") Integer id) {
        return commandeClientService.findById(id);
    }

    @Override
    public CommandeClientResponseDto findByCodeCommandeClient(@PathVariable("codeCommandeClient") String codeCommandeClient) {
        return commandeClientService.findByCodeCommandeClient(codeCommandeClient);
    }

    @Override
    public List<CommandeClientResponseDto> findAll() {
        return commandeClientService.findAll();
    }

    @Override
    public void delete(@PathVariable("idCommandeClient") Integer id) {
        commandeClientService.delete(id);
    }
}
