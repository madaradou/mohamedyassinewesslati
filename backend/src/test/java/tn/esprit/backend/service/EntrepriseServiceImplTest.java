package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.service.impl.EntrepriseServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock
    EntrepriseRepository entrepriseRepository;

    @InjectMocks
    EntrepriseServiceImpl service;

    private final Entreprise entreprise = Entreprise.builder().id(1L).nom("Acme").adresse("Tunis").build();

    @Test
    void addSavesAndReturnsEntity() {
        when(entrepriseRepository.save(entreprise)).thenReturn(entreprise);

        assertThat(service.addEntreprise(entreprise)).isSameAs(entreprise);

        verify(entrepriseRepository).save(entreprise);
        verifyNoMoreInteractions(entrepriseRepository);
    }

    @Test
    void updateSavesAndReturnsEntity() {
        Entreprise updated = Entreprise.builder().id(1L).nom("Acme 2").build();
        when(entrepriseRepository.save(entreprise)).thenReturn(updated);

        assertThat(service.updateEntreprise(entreprise)).isSameAs(updated);

        verify(entrepriseRepository).save(entreprise);
    }

    @Test
    void deleteDelegatesToRepository() {
        service.deleteEntreprise(1L);

        verify(entrepriseRepository).deleteById(1L);
        verifyNoMoreInteractions(entrepriseRepository);
    }

    @Test
    void getByIdReturnsEntityWhenFound() {
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(entreprise));

        assertThat(service.getEntrepriseById(1L)).isSameAs(entreprise);

        verify(entrepriseRepository).findById(1L);
    }

    @Test
    void getByIdReturnsNullWhenNotFound() {
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(service.getEntrepriseById(99L)).isNull();

        verify(entrepriseRepository).findById(99L);
    }

    @Test
    void getAllReturnsRepositoryList() {
        when(entrepriseRepository.findAll()).thenReturn(List.of(entreprise));

        assertThat(service.getAllEntreprises()).containsExactly(entreprise);

        verify(entrepriseRepository).findAll();
    }
}
