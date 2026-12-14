package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.Test;

class ReservationIntegrationTest {
    private Demande demande(int debut, int fin) {
        return new Demande(LocalDate.of(2027, 7, debut), LocalDate.of(2027, 7, fin), 2);
    }

    @Test
    void conflitEntreDeuxClients_bloqueLaSecondeReservation() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService service = new ReservationService(dispo, notif);
        Chambre chambre = new Chambre("CH101", 2);

        Reservation r1 = service.reserver(chambre, demande(10, 15), "C01");
        Reservation r2 = service.reserver(chambre, demande(12, 14), "C02");

        assertNotNull(r1);
        assertNull(r2);
        assertEquals(1, service.getReservations().size());
        assertEquals(1, notif.getNotifications().size());
    }

    @Test
    void annulationLibereLaChambre_pourUnAutreClient() {
        NotificationService notif = new NotificationService();
        ReservationService service = new ReservationService(new DisponibiliteService(), notif);
        Chambre chambre = new Chambre("CH101", 2);
        Demande d1 = demande(10, 15);
        Demande d2 = demande(12, 14);

        Reservation r1 = service.reserver(chambre, d1, "C01");
        assertNull(service.reserver(chambre, d2, "C02"));
        assertTrue(service.annuler(r1.getId(), "C01", false));

        Reservation r2 = service.reserver(chambre, d2, "C02");

        assertNotNull(r2);
        assertEquals(2, service.getReservations().size());
        assertEquals(3, notif.getNotifications().size());
    }

    @Test
    void consultationClient_filtreUniquementSesReservations() {
        ReservationService service = new ReservationService(
                new DisponibiliteService(), new NotificationService());
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 2);

        service.reserver(ch101, demande(10, 12), "C01");
        service.reserver(ch102, demande(10, 12), "C01");
        service.reserver(ch101, demande(13, 15), "C02");

        assertEquals(2, service.consulterParClient("C01").size());
        assertEquals(1, service.consulterParClient("C02").size());
        assertEquals(3, service.getReservations().size());
    }
}
