package com.trianglz.movieapp.common.extensions

import androidx.paging.CombinedLoadStates
import androidx.paging.LoadState
import androidx.paging.LoadStates
import com.trianglz.movieapp.R
import com.trianglz.movieapp.common.paging.ListContent
import com.trianglz.movieapp.domain.error.AppException
import org.junit.Assert.assertEquals
import org.junit.Test

class PagingExtensionsTest {
    private val idle = LoadState.NotLoading(endOfPaginationReached = false)
    private val end = LoadState.NotLoading(endOfPaginationReached = true)

    private fun states(
        refresh: LoadState,
        append: LoadState = idle,
    ) = CombinedLoadStates(
        refresh = refresh,
        prepend = end,
        append = append,
        source = LoadStates(refresh, end, append),
    )

    @Test
    fun `items on screen are always success`() {
        assertEquals(ListContent.Success, states(idle).toListContent(itemCount = 3))
        assertEquals(ListContent.Success, states(LoadState.Loading).toListContent(itemCount = 3))
        assertEquals(
            ListContent.Success,
            states(LoadState.Error(AppException.Network.NoConnection())).toListContent(itemCount = 3),
        )
    }

    @Test
    fun `no items while loading is loading`() {
        assertEquals(ListContent.Loading, states(LoadState.Loading).toListContent(itemCount = 0))
    }

    @Test
    fun `no items before the first result is loading`() {
        assertEquals(ListContent.Loading, states(idle).toListContent(itemCount = 0))
    }

    @Test
    fun `no items at the end of pagination is empty`() {
        assertEquals(ListContent.Empty, states(idle, append = end).toListContent(itemCount = 0))
    }

    @Test
    fun `a failed first load is an error with the matching message`() {
        val offline = states(LoadState.Error(AppException.Network.NoConnection())).toListContent(itemCount = 0)
        val server = states(LoadState.Error(AppException.Http.Server(500, "x"))).toListContent(itemCount = 0)

        assertEquals(ListContent.Error(R.string.error_no_internet_title), offline)
        assertEquals(ListContent.Error(R.string.error_server), server)
    }
}
