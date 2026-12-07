package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.EquipeServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.AdditionalAnswers.returnsFirstArg;

@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock
    EquipeRepository equipeRepository;

    @Mock
    EntrepriseRepository entrepriseRepository;

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    EquipeServiceImpl service;

    private Equipe newEquipe() {
        // no-arg constructor keeps the projets list initialized (the builder would leave it null)
        Equipe equipe = new Equipe();
        equipe.setId(2L);
        equipe.setNom("Dev");
        equipe.setSpecialite("Java");
        return equipe;
    }

    @Test
    void addSavesAndReturnsEntity() {
        Equipe equipe = newEquipe();
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        assertThat(service.addEquipe(equipe)).isSameAs(equipe);

        verify(equipeRepository).save(equipe);
        verifyNoInteractions(entrepriseRepository, projetRepository);
    }

    @Test
    void updateSavesAndReturnsEntity() {
        Equipe equipe = newEquipe();
        Equipe updated = newEquipe();
        when(equipeRepository.save(equipe)).thenReturn(updated);

        assertThat(service.updateEquipe(equipe)).isSameAs(updated);

        verify(equipeRepository).save(equipe);
    }

    @Test
    void deleteDelegatesToRepository() {
        service.deleteEquipe(2L);

        verify(equipeRepository).deleteById(2L);
        verifyNoMoreInteractions(equipeRepository);
    }

    @Test
    void getByIdReturnsEntityWhenFound() {
        Equipe equipe = newEquipe();
        when(equipeRepository.findById(2L)).thenReturn(Optional.of(equipe));

        assertThat(service.getEquipeById(2L)).isSameAs(equipe);

        verify(equipeRepository).findById(2L);
    }

    @Test
    void getByIdReturnsNullWhenNotFound() {
        when(equipeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(service.getEquipeById(99L)).isNull();

        verify(equipeRepository).findById(99L);
    }

    @Test
    void getAllReturnsRepositoryList() {
        Equipe equipe = newEquipe();
        when(equipeRepository.findAll()).thenReturn(List.of(equipe));

        assertThat(service.getAllEquipes()).containsExactly(equipe);

        verify(equipeRepository).findAll();
    }

    @Test
    void getByEntrepriseReturnsRepositoryList() {
        Equipe equipe = newEquipe();
        when(equipeRepository.findByEntrepriseId(1L)).thenReturn(List.of(equipe));

        assertThat(service.getEquipesByEntreprise(1L)).containsExactly(equipe);

        verify(equipeRepository).findByEntrepriseId(1L);
    }

    @Test
    void assignToEntrepriseLinksEntrepriseAndSaves() {
        Equipe equipe = newEquipe();
        Entreprise entreprise = Entreprise.builder().id(1L).nom("Acme").build();
        when(equipeRepository.findById(2L)).thenReturn(Optional.of(equipe));
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(entreprise));
        when(equipeRepository.save(any(Equipe.class))).then(returnsFirstArg());

        Equipe result = service.assignEquipeToEntreprise(2L, 1L);

        assertThat(result).isSameAs(equipe);
        assertThat(result.getEntreprise()).isSameAs(entreprise);
        verify(equipeRepository).findById(2L);
        verify(entrepriseRepository).findById(1L);
        verify(equipeRepository).save(equipe);
    }

    @Test
    void assignToEntrepriseClearsEntrepriseWhenEntrepriseNotFound() {
        Equipe equipe = newEquipe();
        equipe.setEntreprise(Entreprise.builder().id(5L).build());
        when(equipeRepository.findById(2L)).thenReturn(Optional.of(equipe));
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());
        when(equipeRepository.save(any(Equipe.class))).then(returnsFirstArg());

        assertThat(service.assignEquipeToEntreprise(2L, 99L).getEntreprise()).isNull();

        verify(equipeRepository).save(equipe);
    }

    @Test
    void assignToEntrepriseThrowsWhenEquipeNotFound() {
        when(equipeRepository.findById(99L)).thenReturn(Optional.empty());
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(Entreprise.builder().id(1L).build()));

        assertThatThrownBy(() -> service.assignEquipeToEntreprise(99L, 1L))
                .isInstanceOf(NullPointerException.class);

        verify(equipeRepository, never()).save(any());
    }

    @Test
    void assignToProjetAddsProjetAndSaves() {
        Equipe equipe = newEquipe();
        Projet projet = Projet.builder().id(3L).sujet("ERP").build();
        when(equipeRepository.findById(2L)).thenReturn(Optional.of(equipe));
        when(projetRepository.findById(3L)).thenReturn(Optional.of(projet));
        when(equipeRepository.save(any(Equipe.class))).then(returnsFirstArg());

        Equipe result = service.assignEquipeToProjet(2L, 3L);

        assertThat(result).isSameAs(equipe);
        assertThat(result.getProjets()).containsExactly(projet);
        verify(equipeRepository).findById(2L);
        verify(projetRepository).findById(3L);
        verify(equipeRepository).save(equipe);
    }

    @Test
    void assignToProjetThrowsWhenEquipeNotFound() {
        when(equipeRepository.findById(99L)).thenReturn(Optional.empty());
        when(projetRepository.findById(3L)).thenReturn(Optional.of(Projet.builder().id(3L).build()));

        assertThatThrownBy(() -> service.assignEquipeToProjet(99L, 3L))
                .isInstanceOf(NullPointerException.class);

        verify(equipeRepository, never()).save(any());
    }
}
