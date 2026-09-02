# Ajout du mécanisme de synchronisation (isSynced)

Le champ `isSynced` a été ajouté aux entités Room pour permettre le suivi de la synchronisation unidirectionnelle vers le serveur.

## Changements effectués

### 1. Mise à jour des entités Room
Le champ `val isSynced: Boolean = false` a été ajouté aux entités suivantes :
- [PersonneEntity.kt](file:///C:/Users/jospin/IdeaProjects/Rdc_etat_civil_app/composeApp/src/commonMain/kotlin/org/megamind/rdc_etat_civil_app/data/local/entity/PersonneEntity.kt)
- [EtablissementSanteEntity.kt](file:///C:/Users/jospin/IdeaProjects/Rdc_etat_civil_app/composeApp/src/commonMain/kotlin/org/megamind/rdc_etat_civil_app/data/local/entity/EtablissementSanteEntity.kt)
- [CertificatNaissanceEntity.kt](file:///C:/Users/jospin/IdeaProjects/Rdc_etat_civil_app/composeApp/src/commonMain/kotlin/org/megamind/rdc_etat_civil_app/data/local/entity/CertificatNaissanceEntity.kt)

### 2. Adaptation des fonctions de mapping
Les fonctions `toEntity()` acceptent désormais un paramètre optionnel `isSynced` (par défaut `false`) pour définir l'état de synchronisation lors de la conversion depuis le modèle de domaine.

### 3. Version de la base de données
- La version de `AppDatabase` a été incrémentée à **4**.
- **Note** : Puisque le projet est en phase de développement, aucune migration Room n'a été ajoutée. Une réinstallation de l'application (ou un effacement des données) est recommandée pour appliquer le nouveau schéma.

## Vérification
- Compilation réussie avec `:composeApp:assembleDebug`.
