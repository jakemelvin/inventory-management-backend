package com.loic.gestiondestock.service.impl;

import com.loic.gestiondestock.dto.LigneVenteRequestDto;
import com.loic.gestiondestock.dto.LigneVenteResponseDto;
import com.loic.gestiondestock.dto.VentesRequestDto;
import com.loic.gestiondestock.dto.VentesResponseDto;
import com.loic.gestiondestock.exception.EntityNotFoundException;
import com.loic.gestiondestock.exception.ErrorCodes;
import com.loic.gestiondestock.exception.InvalidEntityException;
import com.loic.gestiondestock.model.Article;
import com.loic.gestiondestock.model.CommandeClient;
import com.loic.gestiondestock.model.LigneVente;
import com.loic.gestiondestock.model.Ventes;
import com.loic.gestiondestock.repository.ArticleRepository;
import com.loic.gestiondestock.repository.CommandeClientRepository;
import com.loic.gestiondestock.repository.LigneVenteRepository;
import com.loic.gestiondestock.repository.VentesRepository;
import com.loic.gestiondestock.service.VentesService;
import com.loic.gestiondestock.validator.VentesValidator;
import io.micrometer.common.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class VentesServiceImpl implements VentesService {

    private final VentesRepository ventesRepository;
    private final ArticleRepository articleRepository;
    private final LigneVenteRepository ligneVenteRepository;
    private final CommandeClientRepository commandeClientRepository;

    @Autowired
    public VentesServiceImpl(VentesRepository ventesRepository,
                             ArticleRepository articleRepository,
                             LigneVenteRepository ligneVenteRepository, CommandeClientRepository commandeClientRepository) {
        this.ventesRepository = ventesRepository;
        this.articleRepository = articleRepository;
        this.ligneVenteRepository = ligneVenteRepository;
        this.commandeClientRepository = commandeClientRepository;
    }

    @Override
    @Transactional
    public VentesResponseDto save(VentesRequestDto dto, Integer commandeId) {

        if (dto == null) {
            log.error("VentesRequestDto is null");
            throw new InvalidEntityException(
                    "La vente ne peut pas être null",
                    ErrorCodes.VENTES_NOT_VALID,
                    Collections.emptyList()
            );
        }

        if (commandeId == null) {
            log.error("Commande ID is null");
            throw new InvalidEntityException(
                    "La commande associée à la vente est obligatoire",
                    ErrorCodes.VENTES_NOT_VALID,
                    Collections.emptyList()
            );
        }

        // 1️⃣ Récupérer la commande
        CommandeClient commande = commandeClientRepository.findById(commandeId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucune commande trouvée avec l'ID " + commandeId,
                        ErrorCodes.COMMANDE_CLIENT_NOT_FOUND
                ));

        // 2️⃣ Validation simple de la vente
        List<String> errors = VentesValidator.validate(dto);
        if (!errors.isEmpty()) {
            log.error("VentesRequestDto non valide: {}", dto);
            throw new InvalidEntityException(
                    "La vente n'est pas valide",
                    ErrorCodes.VENTES_NOT_VALID,
                    errors
            );
        }

        // 3️⃣ Créer l'entité Ventes
        Ventes vente = VentesRequestDto.toEntity(dto);
        vente.setCommandeClient(commande);

        // 4️⃣ Copier les lignes de la commande vers la vente
        List<LigneVente> lignes = commande.getLigneCommandeClients().stream()
                .map(lc -> {
                    LigneVente lv = new LigneVente();
                    lv.setArticle(lc.getArticle());
                    lv.setQuantite(lc.getQuantite());
                    lv.setPrixUnitaire(lc.getPrixUnitaire());
                    lv.setEntreprise_id(dto.getEntrepriseId());
                    lv.setVente(vente);
                    return lv;
                }).collect(Collectors.toList());

        vente.setLigneVentes(lignes);

        // 5️⃣ Sauvegarder la vente (les lignes seront sauvegardées grâce au cascade si configuré)
        Ventes savedVente = ventesRepository.save(vente);

        // 6️⃣ Retourner le DTO
        return VentesResponseDto.fromEntity(savedVente);
    }

    @Override
    public VentesResponseDto findById(Integer id) {
        if (id == null) {
            log.error("Ventes ID is null");
            return null;
        }
        return ventesRepository.findById(id)
                .map(VentesResponseDto::fromEntity)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucune vente avec l'ID " + id + " n'a été trouvée dans la BDD",
                        ErrorCodes.VENTES_NOT_FOUND
                ));
    }

    @Override
    public VentesResponseDto findByCodeVente(String code) {
        if (StringUtils.isBlank(code)) {
            log.error("Ventes CODE is null or blank");
            return null;
        }
        return ventesRepository.findVentesByCode(code.trim())
                .map(VentesResponseDto::fromEntity)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucune vente avec le CODE \"" + code + "\" n'a été trouvée dans la BDD",
                        ErrorCodes.VENTES_NOT_FOUND
                ));
    }

    @Override
    public List<VentesResponseDto> findAll() {
        return ventesRepository.findAll().stream()
                .map(VentesResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(Integer id) {
        if (id == null) {
            log.error("Ventes ID is null");
            return;
        }
        if (!ventesRepository.existsById(id)) {
            throw new EntityNotFoundException(
                    "Aucune vente avec l'ID " + id + " n'a été trouvée dans la BDD",
                    ErrorCodes.VENTES_NOT_FOUND
            );
        }
        ligneVenteRepository.deleteAllByVenteId(id); // supprime d’abord les lignes associées
        ventesRepository.deleteById(id);
    }

    @Override
    @Transactional
    public VentesResponseDto update(Integer id, VentesRequestDto dto) {
        if (dto == null || id == null) {
            log.error("Ventes ou son ID ne peut pas être null");
            throw new InvalidEntityException(
                    "La vente ou son ID ne peut pas être null",
                    ErrorCodes.VENTES_NOT_VALID,
                    Collections.emptyList()
            );
        }

        // Vérification existence vente
        Ventes existing = ventesRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucune vente avec l'ID " + id + " n'a été trouvée dans la BDD",
                        ErrorCodes.VENTES_NOT_FOUND
                ));

        // Mise à jour des champs
        existing.setCode(dto.getCode());
        existing.setDateVente(dto.getDateVente());
        existing.setCommentaire(dto.getCommentaire());
        existing.setEntreprise_id(dto.getEntrepriseId());

        // Option : mettre à jour la commande si dto contient un nouveau commandeId
        if (dto.getCommandeId() != null && (existing.getCommandeClient() == null ||
                !existing.getCommandeClient().getId().equals(dto.getCommandeId()))) {

            CommandeClient commande = commandeClientRepository.findById(dto.getCommandeId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Aucune commande trouvée avec l'ID " + dto.getCommandeId(),
                            ErrorCodes.COMMANDE_CLIENT_NOT_FOUND
                    ));

            existing.setCommandeClient(commande);

            // Supprimer les anciennes lignes et copier celles de la nouvelle commande
            ligneVenteRepository.deleteAllByVenteId(existing.getId());

            List<LigneVente> nouvellesLignes = commande.getLigneCommandeClients().stream()
                    .map(lc -> {
                        LigneVente lv = new LigneVente();
                        lv.setArticle(lc.getArticle());
                        lv.setQuantite(lc.getQuantite());
                        lv.setPrixUnitaire(lc.getPrixUnitaire());
                        lv.setEntreprise_id(dto.getEntrepriseId());
                        lv.setVente(existing);
                        return lv;
                    }).collect(Collectors.toList());

            existing.setLigneVentes(nouvellesLignes);
        }

        Ventes saved = ventesRepository.save(existing);
        return VentesResponseDto.fromEntity(saved);
    }


}
