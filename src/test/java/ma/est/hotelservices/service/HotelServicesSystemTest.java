package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.Test;

class HotelServicesSystemTest {
    private Demande demande(int annee, int mois, int debut, int fin, int personnes) {
        return new Demande(LocalDate.of(annee, mois, debut),
                LocalDate.of(annee, mois, fin), personnes);
    }

    @Test
    void parcoursCompletClientEtReception() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservations = new ReservationService(dispo, notif);
        List<Chambre> catalogue = List.of(
                new Chambre("CH101", 2), new Chambre("CH102", 4));
        Demande sejour = demande(2027, 8, 10, 15, 2);

        List<Chambre> avant = recherche.rechercher(catalogue, sejour,
                reservations.getReservations(), dispo);
        Reservation r1 = reservations.reserver(avant.get(0), sejour, "C01");
        Reservation r2 = reservations.reserver(catalogue.get(0), sejour, "C02");
        boolean annulee = reservations.annuler(r1.getId(), "REC01", true);
        List<Chambre> apres = recherche.rechercher(catalogue, sejour,
                reservations.getReservations(), dispo);

        assertAll(
                () -> assertEquals(2, avant.size()),
                () -> assertNotNull(r1),
                () -> assertNull(r2),
                () -> assertTrue(annulee),
                () -> assertEquals(2, apres.size()),
                () -> assertEquals(2, notif.getNotifications().size())
        );
    }

    @Test
    void parcoursClientAvecErreursMetier_puisReservationAlternative() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservations = new ReservationService(dispo, notif);
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        List<Chambre> catalogue = List.of(ch101, ch102);

        List<Chambre> rechercheInvalide = recherche.rechercher(catalogue,
                demande(2027, 9, 15, 10, 4), reservations.getReservations(), dispo);
        Demande valide = demande(2027, 9, 10, 14, 4);
        List<Chambre> rechercheValide = recherche.rechercher(catalogue, valide,
                reservations.getReservations(), dispo);
        Reservation refus = reservations.reserver(ch101, valide, "C03");
        Reservation succes = reservations.reserver(ch102, valide, "C03");

        assertAll(
                () -> assertEquals(0, rechercheInvalide.size()),
                () -> assertEquals(List.of("CH102"),
                        rechercheValide.stream().map(Chambre::getNumero).toList()),
                () -> assertNull(refus),
                () -> assertNotNull(succes),
                () -> assertEquals(1, notif.getNotifications().size())
        );
    }

    @Test
    void performanceRechercheCatalogueVolumineux_moinsDe100ms() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservations = new ReservationService(dispo, notif);
        RechercheService recherche = new RechercheService();
        List<Chambre> catalogue = new ArrayList<>();
        Demande sejour = demande(2027, 10, 1, 5, 2);

        for (int i = 1; i <= 500; i++) {
            Chambre chambre = new Chambre(String.format("CH%03d", i), 2);
            catalogue.add(chambre);
            if (i <= 200) {
                reservations.reserver(chambre, sejour, "C" + i);
            }
        }

        List<Chambre> resultat = assertTimeout(
                Duration.ofMillis(100),
                () -> recherche.rechercher(catalogue, sejour,
                        reservations.getReservations(), dispo)
        );

        assertEquals(300, resultat.size());
    }
}
