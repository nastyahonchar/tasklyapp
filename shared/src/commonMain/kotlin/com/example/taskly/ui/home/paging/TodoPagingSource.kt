package com.example.taskly.ui.home.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.taskly.domain.common.ApiError
import com.example.taskly.domain.common.ApiResult
import com.example.taskly.domain.model.Todo
import com.example.taskly.domain.usecase.GetTodosPageUseCase
import kotlinx.coroutines.delay

private const val DEBUG_DELAY_MS = 1000L

class TodoPagingSource(
    private val getTodosPage: GetTodosPageUseCase,
) : PagingSource<Int, Todo>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Todo> {
        delay(DEBUG_DELAY_MS)
        val skip = params.key ?: 0
        return when (val result = getTodosPage(limit = params.loadSize, skip = skip)) {
            is ApiResult.Success -> {
                val page = result.data
                val nextSkip = page.skip + page.items.size
                LoadResult.Page(
                    data = page.items,
                    prevKey = null,
                    nextKey = if (page.items.isEmpty() || nextSkip >= page.total) null else nextSkip,
                )
            }
            is ApiResult.Failure -> LoadResult.Error(TodoLoadException(result.error))
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Todo>): Int? = null
}

class TodoLoadException(val error: ApiError) : Exception(error.name)