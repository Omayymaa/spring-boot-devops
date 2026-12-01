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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Tests unitaires du service Equipe (JUnit 5 + Mockito)
@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    // Faux repositories simulés par Mockito
    @Mock EquipeRepository equipeRepository;
    @Mock EntrepriseRepository entrepriseRepository;
    @Mock ProjetRepository projetRepository;

    // Service testé avec les faux repositories injectés
    @InjectMocks EquipeServiceImpl equipeService;

    @Test
    void testAddEquipe() {
        Equipe e = new Equipe();
        e.setNom("DevOps");
        when(equipeRepository.save(e)).thenReturn(e);

        assertEquals("DevOps", equipeService.addEquipe(e).getNom());
    }

    @Test
    void testUpdateEquipe() {
        Equipe e = new Equipe();
        when(equipeRepository.save(e)).thenReturn(e);

        assertNotNull(equipeService.updateEquipe(e));
        verify(equipeRepository).save(e);
    }

    @Test
    void testDeleteEquipe() {
        equipeService.deleteEquipe(1L);
        verify(equipeRepository).deleteById(1L);
    }

    @Test
    void testGetEquipeById() {
        Equipe e = new Equipe();
        e.setId(1L);
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(e));

        assertEquals(1L, equipeService.getEquipeById(1L).getId());
    }

    @Test
    void testGetAllEquipes() {
        when(equipeRepository.findAll()).thenReturn(List.of(new Equipe(), new Equipe()));

        assertEquals(2, equipeService.getAllEquipes().size());
    }

    @Test
    void testGetEquipesByEntreprise() {
        when(equipeRepository.findByEntrepriseId(5L)).thenReturn(List.of(new Equipe()));

        assertEquals(1, equipeService.getEquipesByEntreprise(5L).size());
    }

    @Test
    void testAssignEquipeToEntreprise() {
        Equipe equipe = new Equipe();
        Entreprise entreprise = new Entreprise();
        entreprise.setNom("ESPRIT");
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(entrepriseRepository.findById(2L)).thenReturn(Optional.of(entreprise));
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe resultat = equipeService.assignEquipeToEntreprise(1L, 2L);

        // L'entreprise doit être affectée à l'équipe
        assertEquals("ESPRIT", resultat.getEntreprise().getNom());
    }

    @Test
    void testAssignEquipeToProjet() {
        Equipe equipe = new Equipe(); // constructeur vide : la liste projets est initialisée
        Projet projet = new Projet();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(projetRepository.findById(3L)).thenReturn(Optional.of(projet));
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe resultat = equipeService.assignEquipeToProjet(1L, 3L);

        // Le projet doit être ajouté à la liste des projets de l'équipe
        assertTrue(resultat.getProjets().contains(projet));
    }
}
