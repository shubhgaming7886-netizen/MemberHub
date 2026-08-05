package com.example.data.supabase

import com.example.BuildConfig

object SupabaseConfig {
    val supabaseUrl: String
        get() {
            val url = try {
                BuildConfig::class.java.getField("SUPABASE_URL").get(null) as? String ?: ""
            } catch (e: Throwable) {
                ""
            }
            return if (url.isBlank() || url.contains("your-supabase-project")) {
                "https://demo-memberhub.supabase.co"
            } else {
                url
            }
        }

    val supabaseAnonKey: String
        get() {
            val key = try {
                BuildConfig::class.java.getField("SUPABASE_ANON_KEY").get(null) as? String ?: ""
            } catch (e: Throwable) {
                ""
            }
            return if (key.isBlank() || key.contains("your-supabase-anon-key")) {
                "demo_anon_key_memberhub_2026"
            } else {
                key
            }
        }

    val isLiveSupabaseConnected: Boolean
        get() = supabaseUrl.startsWith("https://") && 
                !supabaseUrl.contains("demo-memberhub") && 
                !supabaseUrl.contains("your-supabase-project")
}
