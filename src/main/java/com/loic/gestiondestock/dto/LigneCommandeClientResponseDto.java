package com.loic.gestiondestock.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LigneCommandeClientResponseDto {
    private Integer id;
    private CommandeClientResponseDto commandeClient;
    private ArticleResponseDto article;
    private BigDecimal quantite;
    private BigDecimal prixUnitaire;
    private Integer entrepriseId;

    // Méthode utilitaire pour convertir une entité en DTO
    public static LigneCommandeClientResponseDto fromEntity(com.loic.gestiondestock.model.LigneCommandeClient ligneCommandeClient) {
        if (ligneCommandeClient == null) return null;
        return LigneCommandeClientResponseDto.builder()
                .id(ligneCommandeClient.getId())
                .quantite(ligneCommandeClient.getQuantite())
                .prixUnitaire(ligneCommandeClient.getPrixUnitaire())
                .entrepriseId(ligneCommandeClient.getEntreprise_id())
                .build();
    }
} 