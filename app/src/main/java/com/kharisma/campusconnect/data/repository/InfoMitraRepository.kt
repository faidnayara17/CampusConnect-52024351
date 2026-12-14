package com.kharisma.campusconnect.data.repository

import com.apollographql.apollo.ApolloClient
import com.kharisma.campusconnect.graphql.GetCountriesQuery
import kotlinx.coroutines.CancellationException

data class NegaraMitra(
    val nama: String,
    val kode: String,
    val ibuKota: String
)

class InfoMitraRepository(
    private val apolloClient: ApolloClient
) {
    suspend fun getCountries(): Result<List<NegaraMitra>> {
        return try {
            val response = apolloClient.query(GetCountriesQuery()).execute()

            when {
                // Apollo Kotlin 4: kegagalan jaringan / parsing TIDAK dilempar sebagai
                // exception, melainkan ditaruh di response.exception.
                response.exception != null -> Result.Error(
                    "Tidak dapat terhubung ke server GraphQL. Periksa koneksi internet."
                )

                // Server menjawab, tetapi query ditolak / ada error di sisi GraphQL.
                response.hasErrors() -> Result.Error(
                    response.errors?.joinToString { it.message }
                        ?: "GraphQL mengembalikan kesalahan"
                )

                else -> {
                    val countries = response.data?.countries
                        ?: return Result.Error("Server tidak mengirimkan data negara.")
                    Result.Success(
                        countries.map { country ->
                            NegaraMitra(
                                nama = country.name,
                                kode = country.code,
                                ibuKota = country.capital ?: "-"
                            )
                        }
                    )
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Error("Gagal mengambil data negara: ${e.message ?: "Kesalahan tidak diketahui"}")
        }
    }
}
