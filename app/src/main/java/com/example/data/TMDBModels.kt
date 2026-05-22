package com.example.data

import com.squareup.moshi.Json

data class Genre(
    val id: Int,
    val name: String
)

data class Movie(
    val id: Int,
    val title: String?,
    val original_title: String?,
    val poster_path: String?,
    val backdrop_path: String?,
    val overview: String?,
    val release_date: String?,
    val vote_average: Double,
    val vote_count: Int?,
    val tagline: String?,
    val runtime: Int?,
    val genres: List<Genre>?,
    val status: String?,
    val budget: Long?,
    val revenue: Long?,
    val imdb_id: String? = null
)

data class TvSeries(
    val id: Int,
    val name: String?,
    val original_name: String?,
    val poster_path: String?,
    val backdrop_path: String?,
    val overview: String?,
    val first_air_date: String?,
    val vote_average: Double,
    val vote_count: Int?,
    val tagline: String?,
    val number_of_seasons: Int?,
    val number_of_episodes: Int?,
    val genres: List<Genre>?,
    val status: String?,
    val imdb_id: String? = null
)

data class ExternalIds(
    val imdb_id: String?
)

data class Cast(
    val id: Int,
    val name: String,
    val character: String?,
    val profile_path: String?
)

data class Episode(
    val id: Int,
    val episode_number: Int,
    val name: String,
    val overview: String?,
    val still_path: String?,
    val air_date: String?,
    val vote_average: Double,
    val season_number: Int
)

data class SeasonDetails(
    val id: Int,
    val season_number: Int,
    val name: String,
    val overview: String?,
    val episodes: List<Episode>?
)

data class MovieResponse(
    val results: List<Movie>
)

data class TvResponse(
    val results: List<TvSeries>
)

data class CreditsResponse(
    val cast: List<Cast>?
)
