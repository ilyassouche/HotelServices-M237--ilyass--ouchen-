package ma.est.hotelservices.service;

import java.util.ArrayList;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Recherche les chambres qui satisfont une demande. */
public class RechercheService {

    /**
     * Filtre les chambres disponibles pour la demande.
     *
     * @param chambres liste des chambres
     * @param demande demande de séjour
     * @param reservations réservations existantes
     * @param disponibiliteService service de disponibilité
     * @return liste des chambres disponibles
     */
    public List<Chambre> rechercher(List<Chambre> chambres, Demande demande,
                                    List<Reservation> reservations,
                                    DisponibiliteService disponibiliteService) {
        List<Chambre> resultat = new ArrayList<>();
        if (chambres == null || disponibiliteService == null) {
            return resultat;
        }

        for (Chambre chambre : chambres) {
            if (disponibiliteService.disponible(chambre, demande, reservations)) {
                resultat.add(chambre);
            }
        }
        return resultat;
    }

    /**
     * Convertit une chaîne en capacité entière ou retourne 0 si invalide.
     *
     * @param texte texte à convertir
     * @return capacité convertie ou 0
     */
    public int convertirCapacite(String texte) {
        if (texte == null) {
            return 0;
        }
        try {
            return Integer.parseInt(texte.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}