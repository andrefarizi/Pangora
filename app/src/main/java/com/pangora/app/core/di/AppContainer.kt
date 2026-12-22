package com.pangora.app.core.di

import android.content.Context
import com.pangora.app.core.database.PangoraLocalDatabase
import com.pangora.app.core.datastore.UserSessionPreferences
import com.pangora.app.core.location.LocationHelper
import com.pangora.app.core.network.RetrofitProvider
import com.pangora.app.core.network.TokenVault
import com.pangora.app.data.remote.PangoraApiService

class AppContainer(context: Context) {
    val appContext: Context = context.applicationContext
    val tokenVault: TokenVault by lazy { TokenVault(appContext) }
    val sessionPrefs: UserSessionPreferences by lazy { UserSessionPreferences(appContext) }
    val localDb: PangoraLocalDatabase by lazy { PangoraLocalDatabase(appContext) }
    val locationHelper: LocationHelper by lazy { LocationHelper(appContext) }
    val retrofit by lazy { RetrofitProvider.createRetrofit(tokenVault) }
    val api: PangoraApiService by lazy { retrofit.create(PangoraApiService::class.java) }
}
