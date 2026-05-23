package com.example.data.supabase

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import com.example.BuildConfig

object SupabaseClientProvider {
    val supabaseUrl = try { BuildConfig.SUPABASE_URL } catch (e: Exception) { "" }
    val supabaseKey = try { BuildConfig.SUPABASE_ANON_KEY } catch (e: Exception) { "" }
    val mapsApiKey = try { BuildConfig.MAPS_API_KEY } catch (e: Exception) { "" }

    val hasValidCredentials = supabaseUrl.isNotEmpty() && supabaseUrl != "YOUR_SUPABASE_URL" && supabaseKey.isNotEmpty() && supabaseKey != "YOUR_SUPABASE_ANON_KEY"
    val hasValidMapsKey = mapsApiKey.isNotEmpty() && mapsApiKey != "YOUR_MAPS_API_KEY"

    val client by lazy {
        if (hasValidCredentials) {
            try {
                createSupabaseClient(
                    supabaseUrl = supabaseUrl,
                    supabaseKey = supabaseKey
                ) {
                    install(Postgrest)
                }
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
    }
}
