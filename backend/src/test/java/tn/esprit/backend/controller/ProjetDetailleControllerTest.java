package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.dto.ProjetDetailleDTO;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetDetailleService;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleControllerTest {

    @Mock
    IProjetDetailleService service;

    @InjectMocks
    ProjetDetailleController controller;

    private static final LocalDate DATE = LocalDate.of(2026, 1, 15);
    private final ProjetDetaille saved = ProjetDetaille.builder().id(4L).description("Module RH").build();

    @Test
    void addMapsDtoAndReturnsSaved() {
        when(service.addProjetDetaille(any())).thenReturn(saved);

        assertThat(controller.addProjetDetaille(new ProjetDetailleDTO(null, "Module RH", "Angular", 1500.5, DATE)))
                .isSameAs(saved);

        ArgumentCaptor<ProjetDetaille> captor = ArgumentCaptor.forClass(ProjetDetaille.class);
        verify(service).addProjetDetaille(captor.capture());
        ProjetDetaille sent = captor.getValue();
        assertThat(sent.getId()).isNull();
        assertThat(sent.getDescription()).isEqualTo("Module RH");
        assertThat(sent.getTechnologie()).isEqualTo("Angular");
        assertThat(sent.getCoutProvisoire()).isEqualTo(1500.5);
        assertThat(sent.getDateDebut()).isEqualTo(DATE);
    }

    @Test
    void updateMapsDtoAndReturnsSaved() {
        when(service.updateProjetDetaille(any())).thenReturn(saved);

        assertThat(controller.updateProjetDetaille(new ProjetDetailleDTO(4L, "Module RH", "Angular", 1500.5, DATE)))
                .isSameAs(saved);

        ArgumentCaptor<ProjetDetaille> captor = ArgumentCaptor.forClass(ProjetDetaille.class);
        verify(service).updateProjetDetaille(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(4L);
        assertThat(captor.getValue().getDateDebut()).isEqualTo(DATE);
    }

    @Test
    void deleteDelegates() {
        controller.deleteProjetDetaille(4L);
        verify(service).deleteProjetDetaille(4L);
    }

    @Test
    void getByIdReturnsServiceResult() {
        when(service.getProjetDetailleById(4L)).thenReturn(saved);
        assertThat(controller.getProjetDetailleById(4L)).isSameAs(saved);
        verify(service).getProjetDetailleById(4L);
    }

    @Test
    void getAllReturnsServiceResult() {
        when(service.getAllProjetsDetailles()).thenReturn(List.of(saved));
        assertThat(controller.getAllProjetsDetailles()).containsExactly(saved);
        verify(service).getAllProjetsDetailles();
    }

    @Test
    void getByProjetReturnsServiceResult() {
        when(service.getProjetDetaillesByProjet(3L)).thenReturn(List.of(saved));
        assertThat(controller.getProjetDetaillesByProjet(3L)).containsExactly(saved);
        verify(service).getProjetDetaillesByProjet(3L);
    }

    @Test
    void assignToProjetReturnsServiceResult() {
        when(service.assignProjetDetailleToProjet(4L, 3L)).thenReturn(saved);
        assertThat(controller.assignProjetDetailleToProjet(4L, 3L)).isSameAs(saved);
        verify(service).assignProjetDetailleToProjet(4L, 3L);
    }
}
