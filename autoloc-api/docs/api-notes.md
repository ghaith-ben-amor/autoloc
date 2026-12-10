# Ateliers 5 à 9 — Notes sur l'API

Base : `http://localhost:8080/api` — Swagger UI : `/api/swagger-ui.html`

## A. Endpoints

CRUD identique pour `agences`, `employes`, `vehicules`, `equipements`, `clients`, `reservations`, `contrats`,
`maintenances` (service `I<Entité>Service`) :

| Verbe et route | Méthode du service | Succès | Erreurs |
|---|---|---|---|
| `GET /<ressource>` | `findAll` | 200 | |
| `GET /<ressource>/{id}` | `findById` | 200 | 404 |
| `POST /<ressource>` | `create` | 201 | 400, 404 (identifiant lié inconnu) |
| `PUT /<ressource>/{id}` | `update` | 200 | 400, 404 |
| `DELETE /<ressource>/{id}` | `deleteById` | 204 | 404, 409 (ressource encore référencée) |

`paiements` : `GET` uniquement (un `POST` répond 405). `POST /vehicules/lot` et `POST /clients/lot` créent plusieurs véhicules ou clients.

## Affectations (atelier 7)

| Verbe et route | Méthode |
|---|---|
| `PUT /reservations/{idReservation}/client?nom=&prenom=` | `affecterReservationAClient` |
| `PUT /vehicules/{idVehicule}/equipements/{idEquipement}` | `affecterVehiculeAEquipement` |
| `PUT /vehicules/affecter-maintenance?description=&immatriculation=` | `affecterMaintenanceAvehicule` |
| `PUT /contrats/affecter-reservation?dateSignature=&dateDebut=&dateFin=` | `affecterContratAReservation` |
| `POST /reservations/avec-contrat` | `creerReservationEtContratAssocie` |

Choix d'interprétation (les signatures ne précisent pas le comportement) :

- la maintenance (par description) et le véhicule (par immatriculation) doivent déjà exister ;
- le contrat choisi est un contrat signé à `dateSignature` et non affecté ; la réservation, une réservation
  de ces dates sans contrat ;
- `creerReservationEtContratAssocie` crée une réservation `CONFIRMEE` et un contrat valide dans une transaction.

## B. Annotations Jackson

Depuis l'atelier 6, l'API ne renvoie que des DTO : les entités ne sont plus sérialisées. Les annotations de
l'atelier 5 restent sur les entités :

- `@JsonManagedReference` / `@JsonBackReference` sur `Contrat.paiements` / `Paiement.contrat` (composition) ;
- `@JsonIgnore` sur les côtés inverses (`Agence.vehicules`, `Client.reservations`, etc.).

`@JsonBackReference` omet le parent à l'écriture mais le rattache à la lecture ; `@JsonIgnore` ignore la propriété
dans les deux sens.

## C. Postman et Swagger

Postman envoie et rejoue des requêtes et vérifie les réponses ; Swagger UI documente l'API à partir du code et
permet de l'essayer.

## D. Anomalies SonarQube

À compléter après analyse dans IntelliJ (non lancée).

## E. Questions

1. Le `DispatcherServlet` reçoit toutes les requêtes ; le `HandlerMapping` trouve la méthode selon le verbe et la route.
2. Le contrôleur dépend de l'interface du service : pas d'accès direct aux données, implémentation remplaçable.
3. 201 signale une ressource créée, 204 un succès sans corps. Une ressource absente est une erreur du client
   (404), pas une panne du serveur (500).
4. Les paiements passent par leur contrat ; `POST /paiements` répond 405 Method Not Allowed.
5. Exposer les entités couple l'API à la base, divulgue des champs internes et crée des boucles de sérialisation.
   `Contrat.paiements` est une composition (enfants créés avec le parent) ; `Agence.vehicules` est un côté inverse
   que l'on ne veut pas sérialiser.

## Tâches planifiées (atelier 8)

| Classe | Planification | Rôle |
|---|---|---|
| `ContratSchedulerService` | `0 0 7 * * MON-FRI` | liste dans les logs les contrats valides dont la location finit d'ici 2 jours |
| `VehiculeSchedulerService` | `0 0 1 * * *` | passe les locations `CONFIRMEE` échues à `TERMINEE` et libère les véhicules `LOUE` |

- « Tous les jours de la semaine » est compris comme du lundi au vendredi.
- Pour une démonstration, ajouter dans `application.properties` :
  `autoloc.cron.contrats-a-echeance=*/30 * * * * *` et `autoloc.cron.fin-de-location=*/30 * * * * *`.

## Requêtes métier (atelier 9)

| Route | Type | Méthode du repository |
|---|---|---|
| `GET /contrats/client?nom=&prenom=` | mot-clé | `findByReservationClientNomAndReservationClientPrenom` |
| `GET /reservations/recherche?idClient=&idVehicule=&dateDebut=&dateFin=` | mot-clé | `findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc` |
| `GET /agences/contrats-superieurs?montant=` | mot-clé | `findDistinctByVehiculesReservationsContratMontantTotalGreaterThan` |
| `GET /vehicules/disponibles?ville=&categorie=&dateDebut=&dateFin=` | JPQL | `findVehiculesDisponibles` |
| `GET /agences/chiffre-affaires` | JPQL | `calculerChiffreAffairesParAgence` |
| `GET /contrats/echeance?heures=48` | JPQL | `findContratsArrivantAEcheance` |
| `GET /clients/top` | JPQL | `findClientsParNombreDeReservations` |

- Un véhicule « disponible » n'est pas en maintenance et n'a aucune réservation non annulée qui chevauche la période.
- La fin d'un contrat est la date de fin de sa réservation (une date, sans heure) : « sous N heures » retient les
  locations finissant entre aujourd'hui et le jour atteint dans N heures.
