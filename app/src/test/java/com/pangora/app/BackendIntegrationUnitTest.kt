package com.pangora.app

import com.pangora.app.core.network.RetrofitProvider
import com.pangora.app.data.mapper.resolveDrawableKey
import com.pangora.app.data.mapper.toDomain
import com.pangora.app.data.remote.dto.AuthResponseDto
import com.pangora.app.data.remote.dto.HomeResponseDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackendIntegrationUnitTest {
    private val json = RetrofitProvider.json

    @Test
    fun parseAuthResponseDto_succeeds() {
        val raw = """
            {
              "message": "Berhasil masuk.",
              "accessToken": "abc.def.ghi",
              "refreshToken": "ref.123",
              "user": { "id": "u1", "fullName": "Raka Pratama", "email": "raka@email.com", "role": "CREATOR", "isCreator": true }
            }
        """.trimIndent()
        val parsed = json.decodeFromString<AuthResponseDto>(raw)
        assertEquals("abc.def.ghi", parsed.accessToken)
        assertEquals("CREATOR", parsed.user?.role)
        assertTrue(parsed.user?.isCreator == true)
    }

    @Test
    fun parseHomeResponseDto_mapsMenusAndDrawables() {
        val raw = """
            {
              "budget": { "dailyBudget": 25000, "spentToday": 18000, "remainingToday": 7000, "mealsLoggedCount": 2 },
              "recommendedMenus": [
                {
                  "id": "m1",
                  "title": "Nasi + Ayam Bakar",
                  "price": 15000,
                  "drawableKey": "img_menu_nasi_ayam_bakar_kangkung",
                  "isHemat": false
                }
              ],
              "nearbyWarungs": [
                {
                  "id": "w1",
                  "name": "Warung Bu Sri",
                  "distanceMeters": 189,
                  "drawableKey": "img_warung_bu_sri"
                }
              ]
            }
        """.trimIndent()
        val home = json.decodeFromString<HomeResponseDto>(raw)
        assertEquals(7000, home.budget.remainingToday)
        val menu = home.recommendedMenus.first().toDomain()
        assertEquals(R.drawable.img_menu_nasi_ayam_bakar_kangkung, menu.imageRes)
        assertEquals(R.drawable.img_warung_bu_sri, resolveDrawableKey("img_warung_bu_sri"))
        assertEquals(189, home.nearbyWarungs.first().toDomain().distanceMeters)
    }
}
