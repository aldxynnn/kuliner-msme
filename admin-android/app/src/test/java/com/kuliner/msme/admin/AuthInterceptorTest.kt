package com.kuliner.msme.admin

import com.kuliner.msme.admin.data.api.AuthInterceptor
import com.kuliner.msme.admin.data.api.TokenProvider
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class AuthInterceptorTest {

    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `attaches Bearer Authorization header when token is available`() {
        server.enqueue(MockResponse().setResponseCode(200).setBody("{}"))
        val provider = object : TokenProvider {
            override fun getToken(): String = "jwt-cashier-token"
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(provider))
            .build()

        client.newCall(Request.Builder().url(server.url("/api/orders")).build()).execute().use {
            assertEquals(200, it.code)
        }

        val recorded = server.takeRequest()
        assertEquals("Bearer jwt-cashier-token", recorded.getHeader("Authorization"))
    }

    @Test
    fun `omits Authorization header when token is null or blank`() {
        server.enqueue(MockResponse().setResponseCode(200).setBody("{}"))
        val provider = object : TokenProvider {
            override fun getToken(): String? = "   "
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(provider))
            .build()

        client.newCall(Request.Builder().url(server.url("/api/products")).build()).execute().use {
            assertEquals(200, it.code)
        }

        val recorded = server.takeRequest()
        assertNull(recorded.getHeader("Authorization"))
    }
}
