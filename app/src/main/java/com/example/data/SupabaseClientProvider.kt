package com.example.data

import com.example.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import io.ktor.client.engine.okhttp.OkHttp

object SupabaseClientProvider {
    const val proofStorageBucket: String = "match-proofs"

    val supabaseUrl: String = BuildConfig.SUPABASE_URL.trim()
    val supabaseKey: String = BuildConfig.SUPABASE_ANON_KEY.trim()
    val storageBucket: String = BuildConfig.SUPABASE_STORAGE_BUCKET.trim().ifEmpty { "avatars" }

    val isConfigured: Boolean
        get() = supabaseUrl.isNotEmpty() && supabaseKey.isNotEmpty()

    val missingConfigItems: List<String>
        get() = buildList {
            if (supabaseUrl.isEmpty()) add("SUPABASE_URL")
            if (supabaseKey.isEmpty()) add("SUPABASE_ANON_KEY")
        }

    val client: SupabaseClient? by lazy {
        if (!isConfigured) return@lazy null
        createSupabaseClient(
            supabaseUrl = supabaseUrl,
            supabaseKey = supabaseKey
        ) {
            httpEngine = OkHttp.create()
            install(Auth)
            install(Postgrest)
            install(Storage)
        }
    }
}

sealed interface ParsedProofRef {
    data class LocalResource(val uri: String) : ParsedProofRef
    data class PrivateStorageObject(val bucket: String, val objectPath: String) : ParsedProofRef
    data class ExternalHttps(val url: String) : ParsedProofRef
    data class Rejected(val reason: String) : ParsedProofRef
}

object ProofStorageRef {
    private val MATCH_PROOF_URL_REGEX =
        Regex("^https://[^/]+/storage/v1/object/(?:public|sign|authenticated)/match-proofs/([^?#]+)(?:[?#].*)?$")

    fun toStoredRef(objectPath: String): String {
        val clean = objectPath.trim().trimStart('/')
        return "${SupabaseClientProvider.proofStorageBucket}/$clean"
    }

    fun parse(raw: String?): ParsedProofRef {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) {
            return ParsedProofRef.Rejected("No match proof screenshot attached.")
        }
        if (trimmed.startsWith("android.resource://", ignoreCase = true)) {
            return ParsedProofRef.LocalResource(trimmed)
        }
        if (trimmed.startsWith("http://", ignoreCase = true)) {
            return ParsedProofRef.Rejected("Insecure HTTP proof URLs are blocked. Re-upload proof to private storage.")
        }
        val storageUrlMatch = MATCH_PROOF_URL_REGEX.matchEntire(trimmed)
        if (storageUrlMatch != null) {
            val objectPath = storageUrlMatch.groupValues[1].trimStart('/')
            return validateObjectPath(objectPath)
        }
        if (trimmed.startsWith("https://", ignoreCase = true)) {
            return ParsedProofRef.ExternalHttps(trimmed)
        }
        if (trimmed.startsWith("${SupabaseClientProvider.proofStorageBucket}/")) {
            val objectPath = trimmed.removePrefix("${SupabaseClientProvider.proofStorageBucket}/").trimStart('/')
            return validateObjectPath(objectPath)
        }
        if (!trimmed.contains("://") && !trimmed.startsWith("/") && trimmed.contains("/")) {
            return validateObjectPath(trimmed)
        }
        return ParsedProofRef.Rejected("Unsupported or unsafe match proof reference.")
    }

    private fun validateObjectPath(objectPath: String): ParsedProofRef {
        val clean = objectPath.trim().trimStart('/')
        if (clean.isEmpty() || clean.contains("..") || clean.contains("\\")) {
            return ParsedProofRef.Rejected("Invalid storage proof object path.")
        }
        return ParsedProofRef.PrivateStorageObject(
            bucket = SupabaseClientProvider.proofStorageBucket,
            objectPath = clean
        )
    }
}
