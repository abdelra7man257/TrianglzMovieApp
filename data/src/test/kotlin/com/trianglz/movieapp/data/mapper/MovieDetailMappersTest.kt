package com.trianglz.movieapp.data.mapper

import com.trianglz.movieapp.data.local.entity.MovieDetailEntity
import com.trianglz.movieapp.data.local.entity.MovieEntity
import com.trianglz.movieapp.data.remote.dto.CountryReleaseDatesDto
import com.trianglz.movieapp.data.remote.dto.GenreDto
import com.trianglz.movieapp.data.remote.dto.MovieDetailDto
import com.trianglz.movieapp.data.remote.dto.ReleaseDateDto
import com.trianglz.movieapp.data.remote.dto.ReleaseDatesDto
import com.trianglz.movieapp.domain.model.Genre
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class MovieDetailMappersTest {
    private fun dto(
        tagline: String? = "A tagline",
        runtime: Int? = 120,
        budget: Long = 1_000_000,
        status: String? = "Released",
        language: String? = "en",
        releaseDate: String? = "2024-05-17",
        releaseDates: ReleaseDatesDto? = null,
    ) = MovieDetailDto(
        id = 1,
        title = "Title",
        overview = "Overview",
        tagline = tagline,
        runtime = runtime,
        genres = listOf(GenreDto(1, "Action"), GenreDto(2, "Drama")),
        releaseDate = releaseDate,
        voteAverage = 7.5,
        voteCount = 100,
        originalLanguage = language,
        status = status,
        budget = budget,
        releaseDates = releaseDates,
    )

    private fun entity(
        genresJson: String = """[{"id":1,"name":"Action"}]""",
        releaseDate: String? = "2024-05-17",
    ) = MovieDetailEntity(
        id = 1,
        title = "Title",
        tagline = null,
        overview = "Overview",
        genresJson = genresJson,
        runtimeMinutes = 120,
        posterPath = null,
        backdropPath = null,
        releaseYear = 2024,
        rating = 7.5,
        voteCount = 100,
        releaseDate = releaseDate,
        originalLanguage = "en",
        status = "Released",
        budget = 1_000_000,
        certification = "PG-13",
    )

    @Test
    fun `toEntity keeps meaningful values and derives the release year`() {
        val result = dto().toEntity()

        assertEquals("A tagline", result.tagline)
        assertEquals(120, result.runtimeMinutes)
        assertEquals(1_000_000L, result.budget)
        assertEquals(2024, result.releaseYear)
        assertEquals("2024-05-17", result.releaseDate)
    }

    @Test
    fun `toEntity turns blank or zero values into null`() {
        val result =
            dto(
                tagline = " ",
                runtime = 0,
                budget = 0,
                status = "",
                language = "",
                releaseDate = "",
            ).toEntity()

        assertNull(result.tagline)
        assertNull(result.runtimeMinutes)
        assertNull(result.budget)
        assertNull(result.status)
        assertNull(result.originalLanguage)
        assertNull(result.releaseDate)
        assertNull(result.releaseYear)
    }

    @Test
    fun `toEntity picks the first non empty US certification`() {
        val releaseDates =
            ReleaseDatesDto(
                listOf(
                    CountryReleaseDatesDto("GB", listOf(ReleaseDateDto("15"))),
                    CountryReleaseDatesDto("US", listOf(ReleaseDateDto(""), ReleaseDateDto(" PG-13 "))),
                ),
            )

        assertEquals("PG-13", dto(releaseDates = releaseDates).toEntity().certification)
    }

    @Test
    fun `toEntity has no certification without US data`() {
        val releaseDates = ReleaseDatesDto(listOf(CountryReleaseDatesDto("GB", listOf(ReleaseDateDto("15")))))

        assertNull(dto(releaseDates = releaseDates).toEntity().certification)
        assertNull(dto(releaseDates = null).toEntity().certification)
    }

    @Test
    fun `entity round trips genres and the release date to the domain model`() {
        val result = dto().toEntity().toDomain()

        assertEquals(listOf(Genre(1, "Action"), Genre(2, "Drama")), result.genres)
        assertEquals(LocalDate.of(2024, 5, 17), result.releaseDate)
    }

    @Test
    fun `toDomain tolerates corrupt genres json and an invalid date`() {
        val result = entity(genresJson = "not json", releaseDate = "garbage").toDomain()

        assertEquals(emptyList<Genre>(), result.genres)
        assertNull(result.releaseDate)
    }

    @Test
    fun `toPartialDetail keeps list fields and leaves detail only fields empty`() {
        val row = MovieEntity(1, 0, "Title", "Overview", "/p.jpg", "/b.jpg", 2024, 7.5)

        val result = row.toPartialDetail()

        assertEquals("Title", result.title)
        assertEquals("/p.jpg", result.posterPath)
        assertEquals(emptyList<Genre>(), result.genres)
        assertNull(result.runtimeMinutes)
        assertNull(result.budget)
        assertNull(result.certification)
    }
}
