# Plan de séparation des DAOs avec CRUD complet et support Sync

L'objectif est de séparer la gestion des entités `Personne` et `EtablissementSante` dans leurs propres DAOs, en fournissant toutes les opérations CRUD nécessaires et le support pour la synchronisation (statut `isSynced`).

## Modifications proposées

### [Data Layer]

#### [NEW] [PersonneDao.kt](file:///C:/Users/jospin/IdeaProjects/Rdc_etat_civil_app/composeApp/src/commonMain/kotlin/org/megamind/rdc_etat_civil_app/data/local/dao/PersonneDao.kt)
Implémentation CRUD pour `PersonneEntity` :
- **Create/Update** : `upsertPersonne`, `upsertPersonnes`.
- **Read** : `getPersonneById`, `getAllPersonnes` (Flow), `searchPersonnesByName`.
- **Delete** : `deletePersonneById`.
- **Sync** : `updateSyncStatus(id, isSynced)`, `getUnsyncedPersonnes()`.

#### [NEW] [EtablissementSanteDao.kt](file:///C:/Users/jospin/IdeaProjects/Rdc_etat_civil_app/composeApp/src/commonMain/kotlin/org/megamind/rdc_etat_civil_app/data/local/dao/EtablissementSanteDao.kt)
Implémentation CRUD pour `EtablissementSanteEntity` :
- **Create/Update** : `upsertEtablissement`.
- **Read** : `getEtablissementById`, `getAllEtablissements` (Flow).
- **Delete** : `deleteEtablissementById`.
- **Sync** : `updateSyncStatus(id, isSynced)`, `getUnsyncedEtablissements()`.

#### [MODIFY] [CertificatNaissanceDao.kt](file:///C:/Users/jospin/IdeaProjects/Rdc_etat_civil_app/composeApp/src/commonMain/kotlin/org/megamind/rdc_etat_civil_app/data/local/dao/CertificatNaissanceDao.kt)
- Suppression des méthodes `insertPersonne`, `insertEtablissement`.
- Suppression de la transaction `upsertCertificatComplet`.
- Conservation du CRUD et du support Sync pour les certificats.

#### [MODIFY] [AppDatabase.kt](file:///C:/Users/jospin/IdeaProjects/Rdc_etat_civil_app/composeApp/src/commonMain/kotlin/org/megamind/rdc_etat_civil_app/data/local/db/AppDataBase.kt)
- Ajout des accès : `abstract fun personneDao(): PersonneDao` et `abstract fun etablissementSanteDao(): EtablissementSanteDao`.

## Plan de vérification

### Tests Automatisés
- Vérification de la compilation.

### Vérification Manuelle
- S'assurer que chaque DAO possède `updateSyncStatus`.
- Confirmer que `AppDatabase` expose les 4 DAOs.
