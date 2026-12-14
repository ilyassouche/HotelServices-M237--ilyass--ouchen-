package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RechercheServiceTestIsole {
    @Mock private DisponibiliteService mockDispo;
    private final RechercheService service = new RechercheService();

    private Demande demande(boolean valide) {
        return valide
            ? new Demande(LocalDate.of(2027, 6, 8), LocalDate.of(2027, 6, 12), 2)
            : new Demande(LocalDate.of(2027, 6, 15), LocalDate.of(2027, 6, 10), 2);
    }

    @Test
    void seuleLaChambreSansConflitEstRetournee() {
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        Demande d = demande(true);
        when(mockDispo.disponible(eq(ch101), eq(d), anyList())).thenReturn(false);
        when(mockDispo.disponible(eq(ch102), eq(d), anyList())).thenReturn(true);

        List<Chambre> resultat = service.rechercher(List.of(ch101, ch102), d, List.of(), mockDispo);

        assertEquals(1, resultat.size());
        assertEquals("CH102", resultat.get(0).getNumero());
    }

    @Test
    void aucuneChambreDisponible_verifieAppelsSurToutesLesChambres() {
        Chambre a = new Chambre("CH101", 2);
        Chambre b = new Chambre("CH102", 2);
        Chambre c = new Chambre("CH103", 2);
        Demande d = demande(true);
        when(mockDispo.disponible(any(Chambre.class), eq(d), anyList())).thenReturn(false);

        List<Chambre> resultat = service.rechercher(List.of(a, b, c), d, List.of(), mockDispo);

        assertTrue(resultat.isEmpty());
        verify(mockDispo, times(3)).disponible(any(Chambre.class), eq(d), anyList());
    }

    @Test
    void demandeInvalide_neSollicitePasDisponibiliteService() {
        Chambre chambre = new Chambre("CH101", 2);
        Demande invalide = demande(false);

        List<Chambre> resultat = service.rechercher(List.of(chambre), invalide, List.of(), mockDispo);

        assertTrue(resultat.isEmpty());
        verifyNoInteractions(mockDispo);
    }
}
