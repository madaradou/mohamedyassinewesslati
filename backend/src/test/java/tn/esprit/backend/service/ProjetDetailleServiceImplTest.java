package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetDetailleServiceImpl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleServiceImplTest {

    @Mock
    ProjetDetailleRepository projetDetailleRepository;

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetDetailleServiceImpl service;

    private final ProjetDetaille detail = ProjetDetaille.builder()
            .id(4L).description("Backend").technologie("Spring")
            .coutProvisoire(1500.0).dateDebut(LocalDate.of(2026, 1, 15)).build();

    @Test
    void addSavesAndReturnsEntity() {
        when(projetDetailleRepository.save(detail)).thenReturn(detail);

        assertThat(service.addProjetDetaille(detail)).isSameAs(detail);

        verify(projetDetailleRepository).save(detail);
        verifyNoInteractions(projetRepository);
    }

    @Test
    void updateSavesAndReturnsEntity() {
        ProjetDetaille updated = ProjetDetaille.builder().id(4L).technologie("Quarkus").build();
        when(projetDetailleRepository.save(detail)).thenReturn(updated);

        assertThat(service.updateProjetDetaille(detail)).isSameAs(updated);

        verify(projetDetailleRepository).save(detail);
    }

    @Test
    void deleteDelegatesToRepository() {
        service.deleteProjetDetaille(4L);

        verify(projetDetailleRepository).deleteById(4L);
        verifyNoMoreInteractions(projetDetailleRepository);
    }

    @Test
    void getByIdReturnsEntityWhenFound() {
        when(projetDetailleRepository.findById(4L)).thenReturn(Optional.of(detail));

        assertThat(service.getProjetDetailleById(4L)).isSameAs(detail);

        verify(projetDetailleRepository).findById(4L);
    }

    @Test
    void getByIdReturnsNullWhenNotFound() {
        when(projetDetailleRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(service.getProjetDetailleById(99L)).isNull();

        verify(projetDetailleRepository).findById(99L);
    }

    @Test
    void getAllReturnsRepositoryList() {
        when(projetDetailleRepository.findAll()).thenReturn(List.of(detail));

        assertThat(service.getAllProjetsDetailles()).containsExactly(detail);

        verify(projetDetailleRepository).findAll();
    }

    @Test
    void getByProjetReturnsRepositoryList() {
        when(projetDetailleRepository.findByProjetId(3L)).thenReturn(List.of(detail));

        assertThat(service.getProjetDetaillesByProjet(3L)).containsExactly(detail);

        verify(projetDetailleRepository).findByProjetId(3L);
    }

    @Test
    void assignToProjetLinksProjetAndSaves() {
        Projet projet = Projet.builder().id(3L).sujet("ERP").build();
        when(projetDetailleRepository.findById(4L)).thenReturn(Optional.of(detail));
        when(projetRepository.findById(3L)).thenReturn(Optional.of(projet));
        when(projetDetailleRepository.save(any(ProjetDetaille.class))).then(returnsFirstArg());

        ProjetDetaille result = service.assignProjetDetailleToProjet(4L, 3L);

        assertThat(result).isSameAs(detail);
        assertThat(result.getProjet()).isSameAs(projet);
        verify(projetDetailleRepository).findById(4L);
        verify(projetRepository).findById(3L);
        verify(projetDetailleRepository).save(detail);
    }

    @Test
    void assignToProjetClearsProjetWhenProjetNotFound() {
        detail.setProjet(Projet.builder().id(7L).build());
        when(projetDetailleRepository.findById(4L)).thenReturn(Optional.of(detail));
        when(projetRepository.findById(99L)).thenReturn(Optional.empty());
        when(projetDetailleRepository.save(any(ProjetDetaille.class))).then(returnsFirstArg());

        assertThat(service.assignProjetDetailleToProjet(4L, 99L).getProjet()).isNull();

        verify(projetDetailleRepository).save(detail);
    }

    @Test
    void assignToProjetThrowsWhenProjetDetailleNotFound() {
        when(projetDetailleRepository.findById(99L)).thenReturn(Optional.empty());
        when(projetRepository.findById(3L)).thenReturn(Optional.of(Projet.builder().id(3L).build()));

        assertThatThrownBy(() -> service.assignProjetDetailleToProjet(99L, 3L))
                .isInstanceOf(NullPointerException.class);

        verify(projetDetailleRepository, never()).save(any());
    }
}
