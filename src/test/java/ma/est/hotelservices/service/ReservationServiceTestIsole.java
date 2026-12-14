package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTestIsole {
    @Mock private DisponibiliteService mockDispo;
    @Mock private NotificationService mockNotif;
    private ReservationService reservationService;

    @BeforeEach
    void prepare() {
        reservationService = new ReservationService(mockDispo, mockNotif);
    }

    private Demande demande() {
        return new Demande(LocalDate.of(2027, 6, 8), LocalDate.of(2027, 6, 12), 2);
    }

    @Test
    void reservationReussie_declencheUneNotification() {
        Chambre chambre = new Chambre("CH101", 2);
        Demande d = demande();
        when(mockDispo.disponible(eq(chambre), eq(d), anyList())).thenReturn(true);

        Reservation r = reservationService.reserver(chambre, d, "C01");

        assertNotNull(r);
        assertEquals(1, reservationService.getReservations().size());
        verify(mockNotif, times(1)).simuler(eq("C01"), anyString());
    }

    @Test
    void reservationRefusee_neDeclencheAucuneNotification() {
        Chambre chambre = new Chambre("CH101", 2);
        Demande d = demande();
        when(mockDispo.disponible(eq(chambre), eq(d), anyList())).thenReturn(false);

        Reservation r = reservationService.reserver(chambre, d, "C01");

        assertNull(r);
        assertTrue(reservationService.getReservations().isEmpty());
        verify(mockNotif, never()).simuler(anyString(), anyString());
    }

    @Test
    void annulationReussie_declencheNotificationAnnulation() {
        Chambre chambre = new Chambre("CH101", 2);
        Demande d = demande();
        when(mockDispo.disponible(eq(chambre), eq(d), anyList())).thenReturn(true);
        Reservation r = reservationService.reserver(chambre, d, "C01");

        boolean annulee = reservationService.annuler(r.getId(), "C01", false);

        assertTrue(annulee);
        verify(mockNotif, times(2)).simuler(eq("C01"), anyString());
        verify(mockNotif).simuler(eq("C01"), contains("annulée"));
    }
}
