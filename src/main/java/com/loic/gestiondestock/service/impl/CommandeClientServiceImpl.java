package com.loic.gestiondestock.service.impl;

import com.loic.gestiondestock.dto.CommandeClientRequestDto;
import com.loic.gestiondestock.dto.CommandeClientResponseDto;
import com.loic.gestiondestock.dto.LigneCommandeClientRequestDto;
import com.loic.gestiondestock.dto.LigneCommandeClientResponseDto;
import com.loic.gestiondestock.exception.EntityNotFoundException;
import com.loic.gestiondestock.exception.ErrorCodes;
import com.loic.gestiondestock.exception.InvalidEntityException;
import com.loic.gestiondestock.model.Article;
import com.loic.gestiondestock.model.Client;
import com.loic.gestiondestock.model.CommandeClient;
import com.loic.gestiondestock.model.LigneCommandeClient;
import com.loic.gestiondestock.repository.ArticleRepository;
import com.loic.gestiondestock.repository.ClientRepository;
import com.loic.gestiondestock.repository.CommandeClientRepository;
import com.loic.gestiondestock.repository.LigneCommandeClientRepository;
import com.loic.gestiondestock.service.CommandeClientService;
import com.loic.gestiondestock.validator.CommandeClientValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CommandeClientServiceImpl implements CommandeClientService {

    private final CommandeClientRepository commandeClientRepository;
    private final LigneCommandeClientRepository ligneCommandeClientRepository;
    private final ClientRepository clientRepository;
    private final ArticleRepository articleRepository;

    @Autowired
    public CommandeClientServiceImpl(CommandeClientRepository commandeClientRepository,
                                     LigneCommandeClientRepository ligneCommandeClientRepository, ArticleRepository articleRepository, ClientRepository clientRepository) {
        this.commandeClientRepository = commandeClientRepository;
        this.ligneCommandeClientRepository= ligneCommandeClientRepository;
        this.articleRepository = articleRepository;
        this.clientRepository = clientRepository;
    }

    @Override
    @Transactional
    public CommandeClientResponseDto save(CommandeClientRequestDto dto) {
        if (dto == null) {
            log.error("CommandeClient is null");
            throw new InvalidEntityException(
                    "La commande client ne peut pas être null",
                    ErrorCodes.COMMANDE_CLIENT_NOT_VALID,
                    Collections.emptyList()
            );
        }

        List<String> errors = CommandeClientValidator.validate(dto);
        if (!errors.isEmpty()) {
            log.error("CommandeClient not valid: {}", dto);
            throw new InvalidEntityException(
                    "La commande client n'est pas valide",
                    ErrorCodes.COMMANDE_CLIENT_NOT_VALID,
                    errors
            );
        }

        // Vérification de l'existence du client
        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucun client avec l'ID " + dto.getClientId() + " n'a été trouvé dans la BDD"
                ));

        // Conversion du DTO en entité et association du client
        CommandeClient commandeClient = CommandeClientRequestDto.toEntity(dto);
        commandeClient.setClient(client);

        // Sauvegarde
        CommandeClient savedCommandeClient = commandeClientRepository.save(commandeClient);

        return CommandeClientResponseDto.fromEntity(savedCommandeClient);
    }


    @Override
    public CommandeClientResponseDto findById(Integer id) {
        if (id == null) {
            log.error("CommandeClient ID is null");
            return null;
        }
        return commandeClientRepository.findById(id)
                .map(CommandeClientResponseDto::fromEntity)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucune commande client avec l'ID " + id + " trouvée",
                        ErrorCodes.COMMANDE_CLIENT_NOT_FOUND
                ));
    }

    @Override
    public CommandeClientResponseDto findByCodeCommandeClient(String code) {
        if (!StringUtils.hasLength(code)){
            log.error("Commande client CODE is NULL");
            return null;
        }
        return commandeClientRepository.findCommandeClientByCode(code)
                .map(CommandeClientResponseDto::fromEntity)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucune commande client avec le CODE '" + code + "' trouvée",
                        ErrorCodes.COMMANDE_CLIENT_NOT_FOUND
                ));
    }

    @Override
    public List<CommandeClientResponseDto> findAll() {
        return commandeClientRepository.findAll().stream()
                .map(CommandeClientResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        if (id == null) {
            log.error("CommandeClient ID is null");
            return;
        }
        commandeClientRepository.deleteById(id);
    }

    @Override
    @Transactional
    public CommandeClientResponseDto update(Integer id, CommandeClientRequestDto dto) {
        if (dto == null || id == null) {
            log.error("CommandeClient ou son ID ne peut pas être null");
            throw new InvalidEntityException(
                    "La commande client ou son ID ne peut pas être null",
                    ErrorCodes.COMMANDE_CLIENT_NOT_VALID,
                    Collections.emptyList()
            );
        }

        // Validation du DTO
        List<String> errors = CommandeClientValidator.validate(dto);
        if (!errors.isEmpty()) {
            log.error("CommandeClient not valid: {}", dto);
            throw new InvalidEntityException(
                    "La commande client n'est pas valide",
                    ErrorCodes.COMMANDE_CLIENT_NOT_VALID,
                    errors
            );
        }

        // Vérifier que la commande existe
        CommandeClient existing = commandeClientRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucune commande client avec l'ID " + id + " trouvée",
                        ErrorCodes.COMMANDE_CLIENT_NOT_FOUND
                ));

        // Vérifier que le client existe
        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucun client avec l'ID " + dto.getClientId() + " n'a été trouvé dans la BDD"
                ));

        // Conversion du DTO en entité
        CommandeClient toSave = CommandeClientRequestDto.toEntity(dto);

        // Conserver l'ID et les lignes de commande existantes
        toSave.setId(existing.getId());
        toSave.setClient(client);
        toSave.setLigneCommandeClients(existing.getLigneCommandeClients());

        // Sauvegarde
        CommandeClient saved = commandeClientRepository.save(toSave);

        return CommandeClientResponseDto.fromEntity(saved);
    }

    @Override
    @Transactional
    public CommandeClientResponseDto addLigne(Integer commandeId, LigneCommandeClientRequestDto ligneDto) {
        CommandeClient cmd = commandeClientRepository.findById(commandeId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Commande client non trouvée pour ID " + commandeId,
                        ErrorCodes.COMMANDE_CLIENT_NOT_FOUND
                ));
        LigneCommandeClient ligne = LigneCommandeClientRequestDto.toEntity(ligneDto);
        ligne.setCommandeClient(cmd);
        cmd.getLigneCommandeClients().add(ligne);
        CommandeClient saved = commandeClientRepository.save(cmd);
        return CommandeClientResponseDto.fromEntity(saved);
    }

    @Override
    @Transactional
    public CommandeClientResponseDto updateLigne(Integer commandeId, LigneCommandeClientRequestDto ligneDto) {
        if (ligneDto == null) {
            throw new InvalidEntityException(
                    "LigneCommandeClientRequestDto ne peut pas être null",
                    ErrorCodes.LIGNE_COMMANDE_CLIENT_NOT_VALID,
                    Collections.emptyList()
            );
        }
        CommandeClient cmd = commandeClientRepository.findById(commandeId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Commande client non trouvée pour ID " + commandeId,
                        ErrorCodes.COMMANDE_CLIENT_NOT_FOUND
                ));
        Integer ligneId = null;
        try { ligneId = (Integer) ligneDto.getClass().getMethod("getId").invoke(ligneDto); } catch (Exception ignored) {}
        if (ligneId == null) {
            throw new InvalidEntityException(
                    "LigneCommandeClient doit avoir un ID pour mise à jour",
                    ErrorCodes.LIGNE_COMMANDE_CLIENT_NOT_VALID,
                    Collections.emptyList()
            );
        }
        LigneCommandeClient ligne = null;
        for (LigneCommandeClient l : cmd.getLigneCommandeClients()) {
            if (l.getId().equals(ligneId)) {
                ligne = l;
                break;
            }
        }
        if (ligne == null) {
            throw new EntityNotFoundException(
                    "LigneCommandeClient non trouvée pour ID " + ligneId,
                    ErrorCodes.LIGNE_COMMANDE_CLIENT_NOT_FOUND
            );
        }
        ligne.setQuantite(ligneDto.getQuantite());
        ligne.setPrixUnitaire(ligneDto.getPrixUnitaire());
        CommandeClient saved = commandeClientRepository.save(cmd);
        return CommandeClientResponseDto.fromEntity(saved);
    }

    @Override
    @Transactional
    public CommandeClientResponseDto removeLigne(Integer commandeId, Integer ligneId) {
        CommandeClient cmd = commandeClientRepository.findById(commandeId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Commande client non trouvée pour ID " + commandeId,
                        ErrorCodes.COMMANDE_CLIENT_NOT_FOUND
                ));
        cmd.getLigneCommandeClients().removeIf(l -> l.getId().equals(ligneId));
        CommandeClient saved = commandeClientRepository.save(cmd);
        return CommandeClientResponseDto.fromEntity(saved);
    }
}
