package org.megamind.rdc_etat_civil_app.data.remote.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import org.megamind.rdc_etat_civil_app.utilis.Result

// commonMain
class GenericPagingSource<Dto : Any, Domain : Any>(
    private val startPage: Int = 0,                                        // 0 pour Spring
    private val mapper: (Dto) -> Domain,                                   // DTO -> domaine
    private val load: suspend (page: Int, pageSize: Int) -> Result<PaginatedResponse<Dto>>,
) : PagingSource<Int, Domain>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Domain> {
        val page = params.key ?: startPage

        return when (val result = load(page, params.loadSize)) {
            is Result.Success -> {
                val response = result.data
                LoadResult.Page(
                    data = response.content.map(mapper),
                    // On se fie directement aux booléens fournis par Spring,
                    // plutôt que de recalculer à partir de pageNumber/totalPages.
                    prevKey = if (response.hasPrevious) response.pageNumber - 1 else null,
                    nextKey = if (response.hasNext) response.pageNumber + 1 else null,
                )
            }
            is Result.Error -> LoadResult.Error(
                result.e ?: IllegalStateException("Erreur inconnue lors du chargement de la page $page"),
            )
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Domain>): Int? =
        state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.let { it.prevKey?.plus(1) ?: it.nextKey?.minus(1) }
        }
}