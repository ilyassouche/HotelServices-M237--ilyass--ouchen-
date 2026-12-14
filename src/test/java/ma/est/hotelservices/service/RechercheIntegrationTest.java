package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.Test;

class RechercheIntegrationTest {
    private Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(LocalDate.of(2027, 8, jourArrivee),
                LocalDate.of(2027, 8, jourDepart), personnes);
    }

    @Test
    void rechercheExclutChambreReservee_etFiltreParCapacite() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservations = new ReservationService(dispo, notif);
        RechercheService recherche = new RechercheService();
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        Chambre ch103 = new Chambre("CH103", 2);
        List<Chambre> catalogue = List.of(ch101, ch102, ch103);

        reservations.reserver(ch101, demande(1, 5, 2), "C01");

        List<Chambre> pourDeux = recherche.rechercher(catalogue, demande(2, 4, 2),
                reservations.getReservations(), dispo);
        List<Chambre> pourTrois = recherche.rechercher(catalogue, demande(2, 4, 3),
                reservations.getReservations(), dispo);

        assertEquals(List.of("CH102", "CH103"),
                pourDeux.stream().map(Chambre::getNumero).toList());
        assertEquals(List.of("CH102"),
                pourTrois.stream().map(Chambre::getNumero).toList());
    }

    @Test
    void annulationReintegreLaChambreDansLaRecherche() {
        DisponibiliteService dispo = new DisponibiliteService();
        ReservationService reservations = new ReservationService(dispo, new NotificationService());
        RechercheService recherche = new RechercheService();
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        Chambre ch103 = new Chambre("CH103", 2);
        List<Chambre> catalogue = List.of(ch101, ch102, ch103);
        Reservation r = reservations.reserver(ch101, demande(1, 5, 2), "C01");

        assertTrue(reservations.annuler(r.getId(), "C01", false));
        List<Chambre> resultat = recherche.rechercher(catalogue, demande(2, 4, 2),
                reservations.getReservations(), dispo);

        assertEquals(3, resultat.size());
    }
}
