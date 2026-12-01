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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Tests unitaires du service Entreprise : JUnit 5 + Mockito (sans base de données)
@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    // Faux repository (simulé par Mockito)
    @Mock
    EntrepriseRepository entrepriseRepository;

    // Service testé, dans lequel Mockito injecte le faux repository
    @InjectMocks
    EntrepriseServiceImpl entrepriseService;

    @Test
    void testAddEntreprise() {
        Entreprise e = Entreprise.builder().nom("ESPRIT").adresse("Tunis").build();
        when(entrepriseRepository.save(e)).thenReturn(e);

        Entreprise resultat = entrepriseService.addEntreprise(e);

        assertEquals("ESPRIT", resultat.getNom());
        verify(entrepriseRepository).save(e); // save() a bien été appelé
    }

    @Test
    void testGetAllEntreprises() {
        when(entrepriseRepository.findAll()).thenReturn(List.of(
                Entreprise.builder().nom("A").build(),
                Entreprise.builder().nom("B").build()));

        assertEquals(2, entrepriseService.getAllEntreprises().size());
    }

    @Test
    void testGetEntrepriseByIdTrouvee() {
        Entreprise e = Entreprise.builder().id(1L).nom("ESPRIT").build();
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(e));

        assertEquals("ESPRIT", entrepriseService.getEntrepriseById(1L).getNom());
    }

    @Test
    void testGetEntrepriseByIdIntrouvable() {
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(entrepriseService.getEntrepriseById(99L)); // retourne null si absente
    }

    @Test
    void testDeleteEntreprise() {
        entrepriseService.deleteEntreprise(1L);

        verify(entrepriseRepository).deleteById(1L); // deleteById() a bien été appelé
    }
}
