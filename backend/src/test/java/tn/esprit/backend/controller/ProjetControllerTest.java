package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.dto.ProjetDTO;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IProjetService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjetControllerTest {

    @Mock
    IProjetService service;

    @InjectMocks
    ProjetController controller;

    private final Projet saved = Projet.builder().id(3L).sujet("ERP").build();

    @Test
    void addMapsDtoAndReturnsSaved() {
        when(service.addProjet(any())).thenReturn(saved);

        assertThat(controller.addProjet(new ProjetDTO(null, "ERP"))).isSameAs(saved);

        ArgumentCaptor<Projet> captor = ArgumentCaptor.forClass(Projet.class);
        verify(service).addProjet(captor.capture());
        assertThat(captor.getValue().getId()).isNull();
        assertThat(captor.getValue().getSujet()).isEqualTo("ERP");
    }

    @Test
    void updateMapsDtoAndReturnsSaved() {
        when(service.updateProjet(any())).thenReturn(saved);

        assertThat(controller.updateProjet(new ProjetDTO(3L, "ERP"))).isSameAs(saved);

        ArgumentCaptor<Projet> captor = ArgumentCaptor.forClass(Projet.class);
        verify(service).updateProjet(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(3L);
        assertThat(captor.getValue().getSujet()).isEqualTo("ERP");
    }

    @Test
    void deleteDelegates() {
        controller.deleteProjet(3L);
        verify(service).deleteProjet(3L);
    }

    @Test
    void getByIdReturnsServiceResult() {
        when(service.getProjetById(3L)).thenReturn(saved);
        assertThat(controller.getProjetById(3L)).isSameAs(saved);
        verify(service).getProjetById(3L);
    }

    @Test
    void getAllReturnsServiceResult() {
        when(service.getAllProjets()).thenReturn(List.of(saved));
        assertThat(controller.getAllProjets()).containsExactly(saved);
        verify(service).getAllProjets();
    }
}
