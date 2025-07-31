package com.loic.gestiondestock.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommandeClientResponseDto {
    private Integer id;
    private String code;
    private Instant dateCommande;
    private Integer entrepriseId;

    @JsonIgnore
    private ClientResponseDto client;

    private List<LigneCommandeClientResponseDto> ligneCommandeClients;

    // Méthode utilitaire pour convertir une entité en DTO
    public static CommandeClientResponseDto fromEntity(com.loic.gestiondestock.model.CommandeClient commandeClient) {
        if (commandeClient == null) return null;
        return CommandeClientResponseDto.builder()
                .id(commandeClient.getId())
                .code(commandeClient.getCode())
                .dateCommande(commandeClient.getDateCommande())
                .entrepriseId(commandeClient.getEntreprise_id())
                .build();
    }
} 