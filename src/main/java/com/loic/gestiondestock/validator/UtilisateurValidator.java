package com.loic.gestiondestock.validator;

import ch.qos.logback.core.util.StringUtil;
import com.loic.gestiondestock.dto.UtilisateurRequestDto;
import com.loic.gestiondestock.dto.AdresseRequestDto;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class UtilisateurValidator {

    public static List<String> validate(UtilisateurRequestDto utilisateurDto){
        List<String> errors = new ArrayList<>();

        if (utilisateurDto == null){
            errors.add("Veillez renseigner le nom d'utilisateur");
            errors.add("Veillez renseigner le prenom d'utilisateur");
            errors.add("Veillez renseigner l'email de d'utilisateur");
            errors.add("Veillez renseigner le mot de passe de l'utilisateur");
            errors.add("Veillez renseigner la date de naissance de d'utilisateur");
            errors.add("Veillez renseigner l'adresse d'utilisateur");
            return errors;
        }

        if (!StringUtils.hasLength(utilisateurDto.getNom())) {
            errors.add("Veillez renseigner le nom d'utilisateur");
        }
        if (!StringUtils.hasLength(utilisateurDto.getPrenom())) {
            errors.add("Veillez renseigner le prenom d'utilisateur");
        }
        if (!StringUtils.hasLength(utilisateurDto.getEmail())) {
            errors.add("Veillez renseigner l'email de d'utilisateur");
        }
        if (!StringUtils.hasLength(utilisateurDto.getMotDePasse())) {
            errors.add("Veillez renseigner le mot de passe de l'utilisateur");
        }

        if (utilisateurDto.getDateDeNaissance() == null) {
            errors.add("Veillez renseigner la date de naissance de d'utilisateur");
        }
        if (utilisateurDto.getAdresse() == null) {
            errors.add("Veillez renseigner l'adresse d'utilisateur");
        }else {
            AdresseRequestDto adresse = utilisateurDto.getAdresse();
            if (!StringUtils.hasLength(adresse.getAdresse1())) {
                errors.add("Le champs 'Adresse 1' est obligatoir");
            }
            if (!StringUtils.hasLength(adresse.getVille())) {
                errors.add("Le champs 'Ville' est obligatoir");
            }
            if (!StringUtils.hasLength(adresse.getCodePostal())) {
                errors.add("Le champs 'Code postale' est obligatoir");
            }
            if (!StringUtils.hasLength(adresse.getPays())) {
                errors.add("Le champs 'Pays' est obligatoir");
            }
        }

        return errors;
    }
}
