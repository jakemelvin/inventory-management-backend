package com.loic.gestiondestock.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommandeFournisseurRequestDto {
    private String code;
    private Instant dateCommande;
    private Integer entrepriseId;
    private Integer fournisseurId;

    // Méthode utilitaire pour convertir en entité
    public static com.loic.gestiondestock.model.CommandeFournisseur toEntity(CommandeFournisseurRequestDto dto) {
        if (dto == null) return null;
        com.loic.gestiondestock.model.CommandeFournisseur commandeFournisseur = new com.loic.gestiondestock.model.CommandeFournisseur();
        commandeFournisseur.setCode(dto.getCode());
        commandeFournisseur.setDateCommande(dto.getDateCommande());
        commandeFournisseur.setEntreprise_id(dto.getEntrepriseId());
        // L'association du fournisseur se fait dans le service à partir de l'id
        return commandeFournisseur;
    }
} 