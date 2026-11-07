package com.trianglz.movieapp.data.paging

import com.trianglz.movieapp.data.remote.dto.PagedResponseDto

internal fun PagedResponseDto<*>.nextPageAfter(currentPage: Int): Int? =
    if (currentPage < totalPages) currentPage + 1 else null
