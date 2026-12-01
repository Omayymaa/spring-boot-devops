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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Tests unitaires du service Projet (JUnit 5 + Mockito)
@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock ProjetRepository projetRepository;      // faux repository
    @InjectMocks ProjetServiceImpl projetService; // service testé

    @Test
    void testAddProjet() {
        Projet p = new Projet();
        p.setSujet("Pipeline CI/CD");
        when(projetRepository.save(p)).thenReturn(p);

        assertEquals("Pipeline CI/CD", projetService.addProjet(p).getSujet());
    }

    @Test
    void testUpdateProjet() {
        Projet p = new Projet();
        when(projetRepository.save(p)).thenReturn(p);

        assertNotNull(projetService.updateProjet(p));
        verify(projetRepository).save(p);
    }

    @Test
    void testDeleteProjet() {
        projetService.deleteProjet(1L);
        verify(projetRepository).deleteById(1L);
    }

    @Test
    void testGetProjetById() {
        when(projetRepository.findById(9L)).thenReturn(Optional.empty());

        // Retourne null si le projet n'existe pas
        assertNull(projetService.getProjetById(9L));
    }

    @Test
    void testGetAllProjets() {
        when(projetRepository.findAll()).thenReturn(List.of(new Projet(), new Projet(), new Projet()));

        assertEquals(3, projetService.getAllProjets().size());
    }
}
