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
public class CommandeClientRequestDto {
    private String code;
    private Instant dateCommande;
    private Integer entrepriseId;
    private Integer clientId;

    // Méthode utilitaire pour convertir en entité
    public static com.loic.gestiondestock.model.CommandeClient toEntity(CommandeClientRequestDto dto) {
        if (dto == null) return null;
        com.loic.gestiondestock.model.CommandeClient commandeClient = new com.loic.gestiondestock.model.CommandeClient();
        commandeClient.setCode(dto.getCode());
        commandeClient.setDateCommande(dto.getDateCommande());
        commandeClient.setEntreprise_id(dto.getEntrepriseId());
        // L'association du client se fait dans le service à partir de l'id
        return commandeClient;
    }
} 