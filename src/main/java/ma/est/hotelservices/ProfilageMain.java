package ma.est.hotelservices;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.service.DisponibiliteService;
import ma.est.hotelservices.service.NotificationService;
import ma.est.hotelservices.service.RechercheService;
import ma.est.hotelservices.service.ReservationService;

/** Point d'entrée pour les tests de charge et de profilage mémoire. */
public class ProfilageMain {
    private static final int NOMBRE_CHAMBRES = 2000;
    private static final int NOMBRE_RESERVATIONS = 1000;
    private static final int MODULO_CAPACITE = 4;
    private static final int NOMBRE_TOURS = 5000;
    private static final int PAS_AFFICHAGE = 100;
    private static final long PAUSE_MS = 500L;
    private static final int ANNEE_PROFILAGE = 2027;
    private static final int MOIS_JUILLET = 7;
    private static final int JOUR_DEBUT_OCCUPE = 1;
    private static final int JOUR_FIN_OCCUPE = 10;
    private static final int JOUR_DEBUT_REQUETE = 5;
    private static final int JOUR_FIN_REQUETE = 8;
    private static final int PERSONNES_DEFAUT = 2;

    /**
     * Lance la boucle de simulation et de profilage.
     *
     * @param args arguments de la ligne de commande
     * @throws InterruptedException si la pause est interrompue
     */
    public static void main(String[] args) throws InterruptedException {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservationService = new ReservationService(dispo, notif);

        List<Chambre> catalogue = new ArrayList<>();
        for (int i = 1; i <= NOMBRE_CHAMBRES; i++) {
            catalogue.add(new Chambre("CH" + i, (i % MODULO_CAPACITE) + 1));
        }

        Demande periodeOccupee = new Demande(
                LocalDate.of(ANNEE_PROFILAGE, MOIS_JUILLET, JOUR_DEBUT_OCCUPE),
                LocalDate.of(ANNEE_PROFILAGE, MOIS_JUILLET, JOUR_FIN_OCCUPE),
                PERSONNES_DEFAUT);
        for (int i = 0; i < NOMBRE_RESERVATIONS; i++) {
            reservationService.reserver(catalogue.get(i), periodeOccupee, "CLIENT_" + i);
        }

        System.out.println("Démarrage de la boucle de charge pour profilage...");
        Demande requete = new Demande(
                LocalDate.of(ANNEE_PROFILAGE, MOIS_JUILLET, JOUR_DEBUT_REQUETE),
                LocalDate.of(ANNEE_PROFILAGE, MOIS_JUILLET, JOUR_FIN_REQUETE),
                PERSONNES_DEFAUT);

        for (int tour = 0; tour < NOMBRE_TOURS; tour++) {
            recherche.rechercher(catalogue, requete, reservationService.getReservations(), dispo);
            if (tour % PAS_AFFICHAGE == 0) {
                System.out.println("Itération : " + tour);
                Thread.sleep(PAUSE_MS);
            }
        }
        System.out.println("Profilage terminé.");
    }
}