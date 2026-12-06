package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.dto.EntrepriseDTO;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EntrepriseControllerTest {

    @Mock
    IEntrepriseService service;

    @InjectMocks
    EntrepriseController controller;

    private final Entreprise saved = Entreprise.builder().id(1L).nom("Acme").adresse("Tunis").build();

    @Test
    void addMapsDtoAndReturnsSaved() {
        when(service.addEntreprise(any())).thenReturn(saved);

        assertThat(controller.addEntreprise(new EntrepriseDTO(null, "Acme", "Tunis"))).isSameAs(saved);

        ArgumentCaptor<Entreprise> captor = ArgumentCaptor.forClass(Entreprise.class);
        verify(service).addEntreprise(captor.capture());
        assertThat(captor.getValue().getId()).isNull();
        assertThat(captor.getValue().getNom()).isEqualTo("Acme");
        assertThat(captor.getValue().getAdresse()).isEqualTo("Tunis");
    }

    @Test
    void updateMapsDtoAndReturnsSaved() {
        when(service.updateEntreprise(any())).thenReturn(saved);

        assertThat(controller.updateEntreprise(new EntrepriseDTO(1L, "Acme", "Tunis"))).isSameAs(saved);

        ArgumentCaptor<Entreprise> captor = ArgumentCaptor.forClass(Entreprise.class);
        verify(service).updateEntreprise(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(1L);
        assertThat(captor.getValue().getNom()).isEqualTo("Acme");
        assertThat(captor.getValue().getAdresse()).isEqualTo("Tunis");
    }

    @Test
    void deleteDelegates() {
        controller.deleteEntreprise(1L);
        verify(service).deleteEntreprise(1L);
    }

    @Test
    void getByIdReturnsServiceResult() {
        when(service.getEntrepriseById(1L)).thenReturn(saved);
        assertThat(controller.getEntrepriseById(1L)).isSameAs(saved);
        verify(service).getEntrepriseById(1L);
    }

    @Test
    void getAllReturnsServiceResult() {
        when(service.getAllEntreprises()).thenReturn(List.of(saved));
        assertThat(controller.getAllEntreprises()).containsExactly(saved);
        verify(service).getAllEntreprises();
    }
}
