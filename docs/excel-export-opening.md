# Export Excel — téléchargement et ouverture native

## Objectif

Réduire la mémoire retenue par l’UI lors des exports, ouvrir le fichier après succès réseau, et mieux résister aux réponses volumineuses / réseau instable.

## Changements principaux

1. **`DashBoardViewModel`** — après `Result.Success` du use case, appelle `openFile(...)` puis met à jour `downloadingReportId` / `reportError`. Plus de `pendingReport` ni `ExcelReportPayload` dans `DashBoardUisState`.

2. **`openFile` (expect/actual)** — `suspend fun ... : Result<Unit>` : écriture disque sur `Dispatchers.IO`, ouverture native, erreurs remontées au ViewModel.

3. **`ktorModule`** — `HttpTimeout` (120s requête/socket, 15s connexion) et `HttpRequestRetry` (2 retries, délai exponentiel, 5xx + `IOException`).

4. **UI rapports** — `ReportListItem` prend `isLoading` ; visible quand `downloadingReportId == item.id` (petit `CircularProgressIndicator` à la place de l’icône imprimer).

## Limites

Le corps HTTP est encore chargé en `ByteArray` via `safeApiCall`. Pour des fichiers très lourds, l’étape suivante est un téléchargement stream vers fichier.

## Fichiers touchés (résumé)

- `composeApp/.../utilis/openFile.kt` (+ `.android.kt`, `.jvm.kt`)
- `composeApp/.../DashBoardViewModel.kt`
- `composeApp/.../DashBoardScreen.kt` (suppression `LaunchedEffect` / callback Excel)
- `composeApp/.../ReportSection.kt`
- `composeApp/.../di/ktorModule.kt`
