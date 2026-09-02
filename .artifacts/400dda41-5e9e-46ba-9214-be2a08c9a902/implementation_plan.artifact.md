# Plan d'implémentation des DAOs pour les Certificats de Naissance (CRUD & Recherche)

Ce plan détaille la création de l'interface `CertificatNaissanceDao` pour gérer le cycle de vie complet des certificats de naissance en local, incluant le CRUD, la recherche avancée et la synchronisation.

## Proposed Changes

### [Component] Local DAOs

#### [MODIFY] [CertificatNaissanceDao.kt](file:///C:/Users/jospin/IdeaProjects/Rdc_etat_civil_app/composeApp/src/commonMain/kotlin/org/megamind/rdc_etat_civil_app/data/local/dao/CertificatNaissanceDao.kt)

L'interface inclura les opérations suivantes :

**1. Création et Mise à jour (Upsert)**
- `@Insert(onConflict = OnConflictStrategy.REPLACE)` pour les entités de base (`PersonneEntity`, `EtablissementSanteEntity`).
- `@Transaction` `upsertCertificatComplet` : Une méthode qui prend un `CertificatNaissance` (domaine), convertit et sauvegarde toutes les pièces (enfant, parents, établissement) avant de sauvegarder le certificat lui-même.

**2. Lecture (Read)**
- `getCertificatById(id: Long)` : Retourne un `CertificatNaissanceWithDetails`.
- `getAllCertificats()` : Retourne une `Flow<PagingSource<Int, CertificatNaissanceWithDetails>>` pour le support Paging 3.

**3. Recherche (Search)**
- `searchCertificats(query: String)` : Recherche par nom de l'enfant, du père ou de la mère.
- `searchCertificatsAdvanced(etablissementId, dateDebut, dateFin, naissanceDomicile)` : Filtres avancés correspondant aux critères du ViewModel.

**4. Suppression (Delete)**
- `deleteCertificatById(id: Long)` : Suppression d'un certificat (déclenchera les ForeignKeys configurées).

**5. Synchronisation**
- `updateSyncStatus(id: Long, isSynced: Boolean)` : Marque un certificat comme synchronisé.
- `getUnsyncedCertificats()` : Liste pour l'envoi vers le serveur.

### [Component] Database Configuration

#### [MODIFY] [AppDatabase.kt](file:///C:/Users/jospin/IdeaProjects/Rdc_etat_civil_app/composeApp/src/commonMain/kotlin/org/megamind/rdc_etat_civil_app/data/local/db/AppDataBase.kt)
- Ajouter `abstract fun certificatNaissanceDao(): CertificatNaissanceDao`.

#### [MODIFY] [rommModule.kt](file:///C:/Users/jospin/IdeaProjects/Rdc_etat_civil_app/composeApp/src/commonMain/kotlin/org/megamind/rdc_etat_civil_app/di/rommModule.kt)
- Enregistrer le nouveau DAO dans le module Koin.

## Verification Plan

### Automated Tests
- Vérifier la compilation.
- (Futur) Tests Room pour valider que les recherches complexes retournent les bons résultats.
