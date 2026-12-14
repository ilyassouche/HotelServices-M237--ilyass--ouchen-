package ma.est.hotelservices.service;

import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Vérifie si une chambre peut accepter une demande. */
public class DisponibiliteService {

    /**
     * Indique si la chambre est disponible pour la demande.
     *
     * @param chambre chambre à vérifier
     * @param demande demande de séjour
     * @param reservations réservations existantes
     * @return true si disponible
     */
    public boolean disponible(Chambre chambre, Demande demande,
                              List<Reservation> reservations) {
        if (!aCapaciteSuffisante(chambre, demande)) {
            return false;
        }
        return !aConflitReservation(chambre, demande, reservations);
    }

    private boolean aCapaciteSuffisante(Chambre chambre, Demande demande) {
        if (chambre == null || demande == null || !demande.datesValides()) {
            return false;
        }
        return demande.getNombrePersonnes() > 0
                && demande.getNombrePersonnes() <= chambre.getCapacite();
    }

    private boolean aConflitReservation(Chambre chambre, Demande demande,
                                         List<Reservation> reservations) {
        if (reservations == null) {
            return false;
        }
        for (Reservation reservation : reservations) {
            if (reservation != null && reservation.estEnConflit(chambre, demande)) {
                return true;
            }
        }
        return false;
    }
}