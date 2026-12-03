package br.com.igorbag.githubsearch.data

import br.com.igorbag.githubsearch.domain.Repository
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface GitHubService {
    @GET("users/{user}/repos")
    fun getAllRepositoriesByUser(
        @Path("user") user: String,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 100
    ): Call<List<Repository>>
}
