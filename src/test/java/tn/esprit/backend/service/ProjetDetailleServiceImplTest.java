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

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Tests unitaires du service ProjetDetaille (JUnit 5 + Mockito)
@ExtendWith(MockitoExtension.class)
class ProjetDetailleServiceImplTest {

    @Mock ProjetDetailleRepository projetDetailleRepository; // faux repositories
    @Mock ProjetRepository projetRepository;
    @InjectMocks ProjetDetailleServiceImpl projetDetailleService; // service testé

    @Test
    void testAddProjetDetaille() {
        ProjetDetaille pd = new ProjetDetaille();
        pd.setTechnologie("Spring Boot");
        when(projetDetailleRepository.save(pd)).thenReturn(pd);

        assertEquals("Spring Boot", projetDetailleService.addProjetDetaille(pd).getTechnologie());
    }

    @Test
    void testUpdateProjetDetaille() {
        ProjetDetaille pd = new ProjetDetaille();
        when(projetDetailleRepository.save(pd)).thenReturn(pd);

        assertNotNull(projetDetailleService.updateProjetDetaille(pd));
    }

    @Test
    void testDeleteProjetDetaille() {
        projetDetailleService.deleteProjetDetaille(1L);
        verify(projetDetailleRepository).deleteById(1L);
    }

    @Test
    void testGetProjetDetailleById() {
        ProjetDetaille pd = new ProjetDetaille();
        pd.setId(4L);
        when(projetDetailleRepository.findById(4L)).thenReturn(Optional.of(pd));

        assertEquals(4L, projetDetailleService.getProjetDetailleById(4L).getId());
    }

    @Test
    void testGetAllProjetsDetailles() {
        when(projetDetailleRepository.findAll()).thenReturn(List.of(new ProjetDetaille()));

        assertEquals(1, projetDetailleService.getAllProjetsDetailles().size());
    }

    @Test
    void testGetProjetDetaillesByProjet() {
        when(projetDetailleRepository.findByProjetId(2L)).thenReturn(List.of(new ProjetDetaille(), new ProjetDetaille()));

        assertEquals(2, projetDetailleService.getProjetDetaillesByProjet(2L).size());
    }

    @Test
    void testAssignProjetDetailleToProjet() {
        ProjetDetaille pd = new ProjetDetaille();
        Projet projet = new Projet();
        projet.setSujet("DevOps");
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(pd));
        when(projetRepository.findById(2L)).thenReturn(Optional.of(projet));
        when(projetDetailleRepository.save(pd)).thenReturn(pd);

        // Le projet doit être affecté au détail
        assertEquals("DevOps", projetDetailleService.assignProjetDetailleToProjet(1L, 2L).getProjet().getSujet());
    }
}
