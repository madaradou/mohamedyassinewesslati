package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.dto.EntrepriseDTO;
import tn.esprit.backend.dto.EquipeDTO;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EquipeControllerTest {

    @Mock
    IEquipeService service;

    @InjectMocks
    EquipeController controller;

    private final Equipe saved = Equipe.builder().id(2L).nom("Dev").specialite("Java").build();

    @Test
    void addMapsDtoWithEntrepriseAndReturnsSaved() {
        when(service.addEquipe(any())).thenReturn(saved);

        assertThat(controller.addEquipe(new EquipeDTO(null, "Dev", "Java", new EntrepriseDTO(1L, null, null))))
                .isSameAs(saved);

        ArgumentCaptor<Equipe> captor = ArgumentCaptor.forClass(Equipe.class);
        verify(service).addEquipe(captor.capture());
        assertThat(captor.getValue().getNom()).isEqualTo("Dev");
        assertThat(captor.getValue().getSpecialite()).isEqualTo("Java");
        assertThat(captor.getValue().getEntreprise().getId()).isEqualTo(1L);
    }

    @Test
    void updateMapsDtoWithoutEntrepriseAndReturnsSaved() {
        when(service.updateEquipe(any())).thenReturn(saved);

        assertThat(controller.updateEquipe(new EquipeDTO(2L, "Dev", "Java", null))).isSameAs(saved);

        ArgumentCaptor<Equipe> captor = ArgumentCaptor.forClass(Equipe.class);
        verify(service).updateEquipe(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(2L);
        assertThat(captor.getValue().getEntreprise()).isNull();
    }

    @Test
    void deleteDelegates() {
        controller.deleteEquipe(2L);
        verify(service).deleteEquipe(2L);
    }

    @Test
    void getByIdReturnsServiceResult() {
        when(service.getEquipeById(2L)).thenReturn(saved);
        assertThat(controller.getEquipeById(2L)).isSameAs(saved);
        verify(service).getEquipeById(2L);
    }

    @Test
    void getAllReturnsServiceResult() {
        when(service.getAllEquipes()).thenReturn(List.of(saved));
        assertThat(controller.getAllEquipes()).containsExactly(saved);
        verify(service).getAllEquipes();
    }

    @Test
    void getByEntrepriseReturnsServiceResult() {
        when(service.getEquipesByEntreprise(1L)).thenReturn(List.of(saved));
        assertThat(controller.getEquipesByEntreprise(1L)).containsExactly(saved);
        verify(service).getEquipesByEntreprise(1L);
    }

    @Test
    void assignToEntrepriseReturnsServiceResult() {
        when(service.assignEquipeToEntreprise(2L, 1L)).thenReturn(saved);
        assertThat(controller.assignEquipeToEntreprise(2L, 1L)).isSameAs(saved);
        verify(service).assignEquipeToEntreprise(2L, 1L);
    }

    @Test
    void assignToProjetReturnsServiceResult() {
        when(service.assignEquipeToProjet(2L, 3L)).thenReturn(saved);
        assertThat(controller.assignEquipeToProjet(2L, 3L)).isSameAs(saved);
        verify(service).assignEquipeToProjet(2L, 3L);
    }
}
