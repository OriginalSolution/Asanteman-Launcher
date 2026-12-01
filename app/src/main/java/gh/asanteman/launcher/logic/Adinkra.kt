package gh.asanteman.launcher.logic

/**
 * Adinkra symbols drawn as vectors. Each package keeps one symbol: well-known
 * apps have a fixed mark, and every other package hashes onto the catalog.
 */
enum class Adinkra {
    GYE_NYAME,
    SANKOFA,
    DWENNIMMEN,
    ADINKRAHENE,
    NKYINKYIM,
    AKOMA,
    FUNTUNFUNEFU,
    NYAME_DUA,
    MATE_MASIE,
    FAWOHODIE,
    DUAFE,
    EBAN,
    HWEMUDUA,
    AYA,
    OSRAM,
    BESE_SAKA,
    NSOROMMA,
    AKOBEN,
    DAME_DAME,
    AKOFENA,
    EPA,
    WAWA_ABA,
    HYE_WON_HYE,
    ASASE_YE_DURU,
    BI_NKA_BI,
    NYAME_NWU,
}

object AdinkraAssign {
    fun forPackage(packageName: String): Adinkra {
        fixed(packageName.lowercase())?.let { return it }
        val index = stableHash(packageName).mod(Adinkra.entries.size)
        return Adinkra.entries[index]
    }

    fun stableHash(packageName: String): Int {
        var hash = 0
        for (char in packageName) {
            hash = 31 * hash + char.code
        }
        return hash
    }

    private fun fixed(name: String): Adinkra? = when {
        "whatsapp" in name -> Adinkra.FUNTUNFUNEFU
        "vending" in name || "playstore" in name -> Adinkra.BESE_SAKA
        "deskclock" in name || name.endsWith(".clock") || ".clock" in name -> Adinkra.ADINKRAHENE
        "calendar" in name -> Adinkra.DAME_DAME
        "maps" in name -> Adinkra.SANKOFA
        "spotify" in name || "music" in name -> Adinkra.NSOROMMA
        "camera" in name -> Adinkra.OSRAM
        "gallery" in name || "photos" in name -> Adinkra.AYA
        "chrome" in name || "browser" in name || "firefox" in name -> Adinkra.NKYINKYIM
        name == "com.android.settings" || name.endsWith(".settings") -> Adinkra.HWEMUDUA
        "dialer" in name || name.endsWith(".phone") || ".phone" in name || name.endsWith(".contacts") -> Adinkra.AKOBEN
        "messaging" in name || "mms" in name || "sms" in name || "messages" in name -> Adinkra.AKOMA
        else -> null
    }
}
