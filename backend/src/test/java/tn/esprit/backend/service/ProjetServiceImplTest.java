package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetServiceImpl service;

    private final Projet projet = Projet.builder().id(3L).sujet("ERP").build();

    @Test
    void addSavesAndReturnsEntity() {
        when(projetRepository.save(projet)).thenReturn(projet);

        assertThat(service.addProjet(projet)).isSameAs(projet);

        verify(projetRepository).save(projet);
        verifyNoMoreInteractions(projetRepository);
    }

    @Test
    void updateSavesAndReturnsEntity() {
        Projet updated = Projet.builder().id(3L).sujet("CRM").build();
        when(projetRepository.save(projet)).thenReturn(updated);

        assertThat(service.updateProjet(projet)).isSameAs(updated);

        verify(projetRepository).save(projet);
    }

    @Test
    void deleteDelegatesToRepository() {
        service.deleteProjet(3L);

        verify(projetRepository).deleteById(3L);
        verifyNoMoreInteractions(projetRepository);
    }

    @Test
    void getByIdReturnsEntityWhenFound() {
        when(projetRepository.findById(3L)).thenReturn(Optional.of(projet));

        assertThat(service.getProjetById(3L)).isSameAs(projet);

        verify(projetRepository).findById(3L);
    }

    @Test
    void getByIdReturnsNullWhenNotFound() {
        when(projetRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(service.getProjetById(99L)).isNull();

        verify(projetRepository).findById(99L);
    }

    @Test
    void getAllReturnsRepositoryList() {
        when(projetRepository.findAll()).thenReturn(List.of(projet));

        assertThat(service.getAllProjets()).containsExactly(projet);

        verify(projetRepository).findAll();
    }
}
