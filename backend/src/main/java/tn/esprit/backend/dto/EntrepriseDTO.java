package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Entreprise;

public record EntrepriseDTO(Long id, String nom, String adresse) {

    // no-arg constructor + setters keeps the entity's collection initializers (the builder would leave them null)
    public Entreprise toEntity() {
        Entreprise entreprise = new Entreprise();
        entreprise.setId(id);
        entreprise.setNom(nom);
        entreprise.setAdresse(adresse);
        return entreprise;
    }
}
