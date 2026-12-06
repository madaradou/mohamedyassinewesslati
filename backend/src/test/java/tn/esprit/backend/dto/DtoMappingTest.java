package tn.esprit.backend.dto;

import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class DtoMappingTest {

    @Test
    void entrepriseToEntityCopiesAllFields() {
        Entreprise e = new EntrepriseDTO(1L, "Acme", "Tunis").toEntity();

        assertThat(e.getId()).isEqualTo(1L);
        assertThat(e.getNom()).isEqualTo("Acme");
        assertThat(e.getAdresse()).isEqualTo("Tunis");
        assertThat(e.getEquipes()).isNotNull().isEmpty();
    }

    @Test
    void equipeToEntityCopiesAllFieldsAndNestedEntreprise() {
        Equipe e = new EquipeDTO(2L, "Dev", "Java", new EntrepriseDTO(1L, "Acme", "Tunis")).toEntity();

        assertThat(e.getId()).isEqualTo(2L);
        assertThat(e.getNom()).isEqualTo("Dev");
        assertThat(e.getSpecialite()).isEqualTo("Java");
        assertThat(e.getEntreprise()).isNotNull();
        assertThat(e.getEntreprise().getId()).isEqualTo(1L);
        assertThat(e.getEntreprise().getNom()).isEqualTo("Acme");
        assertThat(e.getEntreprise().getAdresse()).isEqualTo("Tunis");
        assertThat(e.getProjets()).isNotNull().isEmpty();
    }

    @Test
    void equipeToEntityWithoutEntrepriseLeavesItNull() {
        Equipe e = new EquipeDTO(null, "Dev", "Java", null).toEntity();

        assertThat(e.getId()).isNull();
        assertThat(e.getEntreprise()).isNull();
    }

    @Test
    void projetToEntityCopiesAllFields() {
        Projet p = new ProjetDTO(3L, "ERP").toEntity();

        assertThat(p.getId()).isEqualTo(3L);
        assertThat(p.getSujet()).isEqualTo("ERP");
        assertThat(p.getEquipes()).isNotNull().isEmpty();
        assertThat(p.getProjetsDetailles()).isNotNull().isEmpty();
    }

    @Test
    void projetDetailleToEntityCopiesAllFields() {
        LocalDate date = LocalDate.of(2026, 1, 15);
        ProjetDetaille pd = new ProjetDetailleDTO(4L, "Module RH", "Angular", 1500.5, date).toEntity();

        assertThat(pd.getId()).isEqualTo(4L);
        assertThat(pd.getDescription()).isEqualTo("Module RH");
        assertThat(pd.getTechnologie()).isEqualTo("Angular");
        assertThat(pd.getCoutProvisoire()).isEqualTo(1500.5);
        assertThat(pd.getDateDebut()).isEqualTo(date);
        assertThat(pd.getProjet()).isNull();
    }
}
