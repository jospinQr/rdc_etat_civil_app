# Walkthrough - Séparation des DAOs et Support Sync

La structure des DAOs a été réorganisée pour suivre une approche plus modulaire. Les entités `Personne` et `EtablissementSante` sont désormais gérées par leurs propres DAOs avec un CRUD complet et un support pour la synchronisation.

## Changements effectués

### [NEW] [PersonneDao.kt](file:///C:/Users/jospin/IdeaProjects/Rdc_etat_civil_app/composeApp/src/commonMain/kotlin/org/megamind/rdc_etat_civil_app/data/local/dao/PersonneDao.kt)
Nouveau DAO dédié à la gestion des personnes (`PersonneEntity`).
- Opérations CRUD (Upsert, Read, Search, Delete).
- Support Sync : `updateSyncStatus` et `getUnsyncedPersonnes`.

### [NEW] [EtablissementSanteDao.kt](file:///C:/Users/jospin/IdeaProjects/Rdc_etat_civil_app/composeApp/src/commonMain/kotlin/org/megamind/rdc_etat_civil_app/data/local/dao/EtablissementSanteDao.kt)
Nouveau DAO dédié à la gestion des établissements de santé (`EtablissementSanteEntity`).
- Opérations CRUD.
- Support Sync : `updateSyncStatus` et `getUnsyncedEtablissements`.

### [MODIFY] [CertificatNaissanceDao.kt](file:///C:/Users/jospin/IdeaProjects/Rdc_etat_civil_app/composeApp/src/commonMain/kotlin/org/megamind/rdc_etat_civil_app/data/local/dao/CertificatNaissanceDao.kt)
- Nettoyage des méthodes qui ne concernaient pas directement les certificats.
- La transaction complexe de création de certificat a été retirée pour être déplacée au niveau du Repository (via `db.withTransaction`).

### [MODIFY] [AppDatabase.kt](file:///C:/Users/jospin/IdeaProjects/Rdc_etat_civil_app/composeApp/src/commonMain/kotlin/org/megamind/rdc_etat_civil_app/data/local/db/AppDataBase.kt)
- Exposition des nouveaux DAOs via des fonctions abstraites.

## Étapes suivantes recommandées

> [!IMPORTANT]
> Dans votre Repository, vous pouvez maintenant injecter l'instance de `AppDatabase` et utiliser la méthode suivante pour sauvegarder un certificat complet :
> ```kotlin
> db.withTransaction {
>     db.personneDao().upsertPersonne(enfant)
>     pere?.let { db.personneDao().upsertPersonne(it) }
>     mere?.let { db.personneDao().upsertPersonne(it) }
>     etablissement?.let { db.etablissementSanteDao().upsertEtablissement(it) }
>     db.certificatNaissanceDao().insertCertificat(certificat)
> }
> ```
