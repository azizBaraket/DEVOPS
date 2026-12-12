package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock
    private EntrepriseRepository entrepriseRepository;

    @InjectMocks
    private EntrepriseServiceImpl service;

    private Entreprise entreprise() {
        return Entreprise.builder().id(1L).nom("Esprit").adresse("Tunis").build();
    }

    @Test
    void addEntreprise_savesAndReturns() {
        Entreprise e = entreprise();
        when(entrepriseRepository.save(e)).thenReturn(e);

        Entreprise result = service.addEntreprise(e);

        assertEquals("Esprit", result.getNom());
        verify(entrepriseRepository).save(e);
    }

    @Test
    void updateEntreprise_savesAndReturns() {
        Entreprise e = entreprise();
        e.setNom("Esprit Updated");
        when(entrepriseRepository.save(e)).thenReturn(e);

        Entreprise result = service.updateEntreprise(e);

        assertEquals("Esprit Updated", result.getNom());
        verify(entrepriseRepository).save(e);
    }

    @Test
    void deleteEntreprise_callsDeleteById() {
        service.deleteEntreprise(1L);

        verify(entrepriseRepository).deleteById(1L);
    }

    @Test
    void getEntrepriseById_whenFound_returnsEntreprise() {
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(entreprise()));

        Entreprise result = service.getEntrepriseById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getEntrepriseById_whenMissing_returnsNull() {
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(service.getEntrepriseById(99L));
    }

    @Test
    void getAllEntreprises_returnsList() {
        when(entrepriseRepository.findAll()).thenReturn(List.of(entreprise(), entreprise()));

        List<Entreprise> result = service.getAllEntreprises();

        assertEquals(2, result.size());
        verify(entrepriseRepository).findAll();
    }
}
