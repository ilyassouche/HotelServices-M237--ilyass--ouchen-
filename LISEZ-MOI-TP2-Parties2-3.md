# HotelServices_TP2 — Parties 2 & 3

## Contenu ajouté
- RechercheServiceTestIsole : 3 tests Mockito.
- ReservationServiceTestIsole : 3 tests Mockito.
- ReservationIntegrationTest : 3 tests d'intégration sans mocks.
- RechercheIntegrationTest : 2 tests d'intégration sans mocks.
- HotelServicesSystemTest : 3 tests système, dont le test de performance.

Les 5 classes de tests sociables de la Partie 1 sont conservées.

## Adaptations nécessaires au code fourni
- Ajout de `consulterParClient(String idClient)` dans ReservationService, car le scénario 3.1.B demande une consultation filtrée par client, mais cette méthode n'existait pas dans le projet fourni.
- Remplacement de `==` par `.equals()` dans la recherche d'un identifiant de réservation, pour comparer le contenu des chaînes.
- Ajout de la dépendance `mockito-junit-jupiter` dans pom.xml.
- Déplacement de DemandeTest.java vers le dossier correspondant à son package `ma.est.hotelservices.modele`.

## Exécution
Depuis le dossier du projet :
```bash
mvn clean test
mvn jacoco:report
```

Le test de performance impose le seuil de 100 ms demandé dans le sujet. Les temps peuvent varier selon la machine et la charge du système.
