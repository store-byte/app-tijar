package com.tijar.app.core.config

import android.content.Context
import com.tijar.app.core.idempotency.OperationKeyGenerator
import com.tijar.app.data.remote.SupabaseClientProvider
import com.tijar.app.data.repository.AuthRepositoryImpl
import com.tijar.app.data.repository.BusinessRepositoryImpl
import com.tijar.app.data.repository.PreferencesRepositoryImpl
import com.tijar.app.data.repository.ProductRepositoryImpl
import com.tijar.app.domain.repository.AuthRepository
import com.tijar.app.domain.repository.BusinessRepository
import com.tijar.app.domain.repository.PreferencesRepository
import com.tijar.app.domain.repository.ProductRepository
import io.github.jan.supabase.SupabaseClient

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val supabaseConfig: SupabaseConfig = SupabaseConfig.fromBuildConfig()
    val supabaseClient: SupabaseClient? = SupabaseClientProvider.createIfConfigured(
        context = appContext,
        config = supabaseConfig
    )
    val operationKeyGenerator: OperationKeyGenerator = OperationKeyGenerator()
    val preferencesRepository: PreferencesRepository = PreferencesRepositoryImpl(appContext)
    val authRepository: AuthRepository = AuthRepositoryImpl(supabaseClient)
    val businessRepository: BusinessRepository = BusinessRepositoryImpl(supabaseClient)
    val productRepository: ProductRepository = ProductRepositoryImpl(supabaseClient)
}
