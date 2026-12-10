# Atelier 4 — Notes sur la couche Service

## A. Modes d'injection comparés

| Critère | Constructeur | Attribut (`@Autowired`) |
|---|---|---|
| Champ `final` possible | Oui | Non |
| Dépendance visible dans la signature de la classe | Oui | Non |
| Utilisable avec `new` hors conteneur sans dépendance `null` | Oui | Non |
| Signalé par SonarQube | Non | Oui (S6813) |

## B. Services

Tous les services utilisent l'injection par constructeur (`@RequiredArgsConstructor`, champs `final`) :
les dépendances sont obligatoires, immuables et visibles.

| Service | Dépendances injectées |
|---|---|
| `AgenceServiceImpl` | `IAgenceRepository`, `AgenceMapper` |
| `EmployeServiceImpl` | `IEmployeRepository`, `IAgenceRepository`, `EmployeMapper` |
| `VehiculeServiceImpl` | `IVehiculeRepository`, `IAgenceRepository`, `IEquipementRepository`, `IMaintenanceRepository`, `VehiculeMapper` |
| `EquipementServiceImpl` | `IEquipementRepository`, `EquipementMapper` |
| `ClientServiceImpl` | `IClientRepository`, `ClientMapper` |
| `ReservationServiceImpl` | `IReservationRepository`, `IClientRepository`, `IVehiculeRepository`, `IContratRepository`, `ReservationMapper` |
| `ContratServiceImpl` | `IContratRepository`, `IReservationRepository`, `ContratMapper`, `PaiementMapper` |
| `PaiementServiceImpl` | `IPaiementRepository`, `PaiementMapper` |
| `MaintenanceServiceImpl` | `IMaintenanceRepository`, `IVehiculeRepository`, `MaintenanceMapper` |

## C. Messages d'erreur du conteneur

1. **Aucun bean `IContratService`** : `@Service` oublié sur `ContratServiceImpl`, ou classe placée hors de
   `tn.esprit.autoloc` (donc jamais scannée).
2. **Deux beans `emailNotificateur` / `smsNotificateur`** : mettre `@Primary` sur la classe à choisir par défaut,
   ou `@Qualifier("smsNotificateur")` sur le paramètre du constructeur.
3. **Cycle `clientServiceImpl` ↔ `reservationServiceImpl`** : avec l'injection par constructeur, chaque bean a besoin
   de l'autre pour être créé. Solution : extraire la responsabilité commune dans un troisième composant, ou faire
   dépendre l'un des services du repository plutôt que de l'autre service.

## D. Anomalies SonarQube for IDE

À confirmer dans le panneau SonarQube for IDE d'IntelliJ (l'analyse n'a pas été lancée) :

| Règle | Explication | Correction |
|---|---|---|
| S6813 | Injection par attribut | Injection par constructeur |
| S112 | Exception générique (`RuntimeException`) levée | `ResourceNotFoundException` |
| _à relever_ | | |

## E. Questions de compréhension

1. Il n'y a aucun `new ContratServiceImpl` dans le code : c'est le conteneur Spring qui l'exécute au démarrage.
2. Dépendre de `IContratService` découple le contrôleur de l'implémentation, qui peut être remplacée ou simulée.
3. Un singleton est partagé par tous les threads. Avec un attribut « contrat courant », la requête d'un utilisateur
   pourrait écraser celle d'un autre.
4. `update` charge l'existant pour ne recopier que les champs modifiables. Sauvegarder l'objet reçu écraserait les
   autres colonnes et, avec `orphanRemoval`, supprimerait les paiements.
5. `@Component` s'applique à une classe détectée par le scan ; `@Bean` à une méthode qui construit l'objet.
   `@Primary` désigne le candidat par défaut ; `@Qualifier` en choisit un explicitement. `IPaiementService` est en
   lecture seule car les paiements sont créés et supprimés à travers leur contrat (composition).
