package com.kuliner.msme.admin

import com.kuliner.msme.admin.data.model.formatTableQrUrl
import com.kuliner.msme.admin.data.model.getProductImageUrl
import com.kuliner.msme.admin.ui.util.friendlyUserName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelsAndUrlFormatterTest {

    @Test
    fun `getProductImageUrl preserves absolute Cloudinary URLs and resolves relative uploads`() {
        assertNull(getProductImageUrl(null))
        assertNull(getProductImageUrl("   "))

        val cloudinary = "https://res.cloudinary.com/demo/image/upload/ayam.jpg"
        assertEquals(cloudinary, getProductImageUrl(cloudinary))

        val relative = getProductImageUrl("/uploads/menu-1.jpg")
        assertTrue(relative != null && relative.endsWith("/uploads/menu-1.jpg"))
        assertTrue(relative != null && !relative.contains("/api/uploads"))
    }

    @Test
    fun `formatTableQrUrl keeps production QR links and encodes table numbers for legacy URLs`() {
        val prodUrl = "https://aroma-ayam-goreng-lengkuas.vercel.app/?table=Meja+01"
        assertEquals(prodUrl, formatTableQrUrl(prodUrl, "Meja 01"))

        val legacyUrl = "http://localhost:5173/?table=Meja%2002"
        assertEquals(
            "https://aroma-ayam-goreng-lengkuas.vercel.app/?table=Meja+02",
            formatTableQrUrl(legacyUrl, " Meja 02 ")
        )
    }

    @Test
    fun `friendlyUserName masks owner or admin role labels while keeping personal names`() {
        assertEquals("Kasir AROMA", friendlyUserName(null))
        assertEquals("Kasir AROMA", friendlyUserName("Owner / Admin AROMA"))
        assertEquals("Kasir AROMA", friendlyUserName("admin utama"))
        assertEquals("Siti Rahma", friendlyUserName("  Siti Rahma  "))
    }
}
