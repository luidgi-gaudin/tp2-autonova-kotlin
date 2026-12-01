package autonova.structure.tarifs

import java.math.BigDecimal
import java.time.Clock
import java.time.Duration

interface IServiceTarifs {
    fun prixDuJour(modele: String): BigDecimal
}

/** Le sujet réel : le service distant du constructeur, lent et facturé à l'appel. */
class ServiceTarifsConstructeur : IServiceTarifs {
    var nombreAppels: Int = 0
        private set

    override fun prixDuJour(modele: String): BigDecimal {
        nombreAppels++
        return when (modele) {
            "Aster E" -> BigDecimal("24900")
            "Volt" -> BigDecimal("31500")
            "Lynx" -> BigDecimal("18900")
            else -> throw NoSuchElementException(modele)
        }
    }
}

// Bonus : le proxy cache
// (Kotlin : java.time.Clock remplace le TimeProvider de .NET ; horloge.instant() donne l'heure courante.)
class ProxyTarifsEnCache(private val reel: IServiceTarifs, private val horloge: Clock) : IServiceTarifs {
    companion object {
        val VALIDITE: Duration = Duration.ofHours(1)
    }

    override fun prixDuJour(modele: String): BigDecimal = TODO("Bonus")
}
