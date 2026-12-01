package autonova.structure

import autonova.structure.tarifs.IServiceTarifs
import autonova.structure.tarifs.ProxyTarifsEnCache
import autonova.structure.tarifs.ServiceTarifsConstructeur
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.test.Test
import kotlin.test.assertEquals

class Bonus_Proxy {
    /** Une horloge qu'on avance à la main : le test ne dépend pas de l'heure réelle. */
    private class HorlogeManuelle : Clock() {
        private var maintenant: Instant = Instant.parse("2026-12-01T09:00:00Z")

        override fun instant(): Instant = maintenant
        override fun getZone(): ZoneId = ZoneOffset.UTC
        override fun withZone(zone: ZoneId): Clock = this

        fun avancer(duree: Duration) {
            maintenant = maintenant.plus(duree)
        }
    }

    @Test
    fun `Bonus Deux demandes rapprochées ne font qu'un appel`() {
        val reel = ServiceTarifsConstructeur()
        val tarifs: IServiceTarifs = ProxyTarifsEnCache(reel, HorlogeManuelle())

        assertMontant(31_500, tarifs.prixDuJour("Volt"))
        assertMontant(31_500, tarifs.prixDuJour("Volt"))
        assertEquals(1, reel.nombreAppels)
    }

    @Test
    fun `Bonus Chaque modèle a son entrée dans le cache`() {
        val reel = ServiceTarifsConstructeur()
        val tarifs: IServiceTarifs = ProxyTarifsEnCache(reel, HorlogeManuelle())

        tarifs.prixDuJour("Volt")
        assertMontant(24_900, tarifs.prixDuJour("Aster E"))
        assertEquals(2, reel.nombreAppels)
    }

    @Test
    fun `Bonus Après une heure le prix est redemandé`() {
        val reel = ServiceTarifsConstructeur()
        val horloge = HorlogeManuelle()
        val tarifs: IServiceTarifs = ProxyTarifsEnCache(reel, horloge)

        tarifs.prixDuJour("Volt")
        horloge.avancer(Duration.ofMinutes(59))
        tarifs.prixDuJour("Volt")
        assertEquals(1, reel.nombreAppels)

        horloge.avancer(Duration.ofMinutes(1))
        tarifs.prixDuJour("Volt")
        assertEquals(2, reel.nombreAppels)
    }
}
