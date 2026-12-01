package gh.asanteman.launcher.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class AdinkraAssignTest {
    @Test
    fun knownAppsKeepAFixedSymbol() {
        assertEquals(Adinkra.AKOBEN, AdinkraAssign.forPackage("com.google.android.dialer"))
        assertEquals(Adinkra.AKOBEN, AdinkraAssign.forPackage("com.android.phone"))
        assertEquals(Adinkra.AKOMA, AdinkraAssign.forPackage("com.google.android.apps.messaging"))
        assertEquals(Adinkra.OSRAM, AdinkraAssign.forPackage("com.android.camera2"))
        assertEquals(Adinkra.AYA, AdinkraAssign.forPackage("com.google.android.apps.photos"))
        assertEquals(Adinkra.NKYINKYIM, AdinkraAssign.forPackage("com.android.chrome"))
        assertEquals(Adinkra.HWEMUDUA, AdinkraAssign.forPackage("com.android.settings"))
        assertEquals(Adinkra.BESE_SAKA, AdinkraAssign.forPackage("com.android.vending"))
        assertEquals(Adinkra.FUNTUNFUNEFU, AdinkraAssign.forPackage("com.whatsapp"))
        assertEquals(Adinkra.ADINKRAHENE, AdinkraAssign.forPackage("com.google.android.deskclock"))
        assertEquals(Adinkra.DAME_DAME, AdinkraAssign.forPackage("com.google.android.calendar"))
        assertEquals(Adinkra.SANKOFA, AdinkraAssign.forPackage("com.google.android.apps.maps"))
        assertEquals(Adinkra.NSOROMMA, AdinkraAssign.forPackage("com.spotify.music"))
    }

    @Test
    fun theSamePackageAlwaysGetsTheSameSymbol() {
        val first = AdinkraAssign.forPackage("com.example.notes")
        assertEquals(first, AdinkraAssign.forPackage("com.example.notes"))
        assertNotEquals(first, AdinkraAssign.forPackage("com.example.weather"))
    }
}
