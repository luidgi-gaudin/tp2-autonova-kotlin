package autonova.structure

import autonova.structure.options.Attelage
import autonova.structure.options.Configurateur
import autonova.structure.options.ExtensionGarantie
import autonova.structure.options.Gps
import autonova.structure.options.IVehicule
import autonova.structure.options.Modeles
import autonova.structure.options.Option
import autonova.structure.options.ToitOuvrant
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class PartieB_Decorator {
    @Test
    fun `B1 Un décorateur sans redéfinition délègue tout`() {
        val neutre = OptionNeutre(Modeles.asterE())

        assertEquals("Aster E", neutre.description)
        assertMontant(24_900, neutre.prixHt)
    }

    private class OptionNeutre(vehicule: IVehicule) : Option(vehicule)

    @Test
    fun `B2 Une option ajoute son prix et sa description`() {
        val vehicule: IVehicule = Gps(Modeles.asterE())

        assertEquals("Aster E + GPS", vehicule.description)
        assertMontant(25_350, vehicule.prixHt)
    }

    @Test
    fun `B2 Les options se combinent dans l'ordre d'ajout`() {
        val vehicule: IVehicule = Attelage(ToitOuvrant(Gps(Modeles.volt())))

        assertEquals("Volt + GPS + toit ouvrant + attelage", vehicule.description)
        assertMontant(33_500, vehicule.prixHt)
    }

    @Test
    fun `B2 Une option peut être prise deux fois`() {
        val vehicule: IVehicule = Gps(Gps(Modeles.lynx()))

        assertMontant(19_800, vehicule.prixHt)
    }

    @Test
    fun `B3 La garantie coûte 5 pourcent de ce qu'elle enveloppe`() {
        val vehicule: IVehicule = ExtensionGarantie(Modeles.asterE())

        assertEquals("Aster E + garantie 5 ans", vehicule.description)
        assertMontant(26_145, vehicule.prixHt)
    }

    @Test
    fun `B3 L'ordre des décorateurs change le prix`() {
        val garantieEnDernier: IVehicule = ExtensionGarantie(Gps(Modeles.asterE()))
        val garantieEnPremier: IVehicule = Gps(ExtensionGarantie(Modeles.asterE()))

        assertMontant("26617.50", garantieEnDernier.prixHt)
        assertMontant(26_595, garantieEnPremier.prixHt)
    }

    @Test
    fun `B4 Le configurateur applique les codes dans l'ordre`() {
        val vehicule = Configurateur.appliquer(Modeles.asterE(), listOf("GPS", "TOIT", "GAR5"))

        assertEquals("Aster E + GPS + toit ouvrant + garantie 5 ans", vehicule.description)
        assertMontant("27562.50", vehicule.prixHt)
    }

    @Test
    fun `B4 Sans code le véhicule est inchangé`() {
        val modele = Modeles.lynx()

        assertSame(modele, Configurateur.appliquer(modele, emptyList()))
    }

    @Test
    fun `B4 Un code inconnu est refusé`() {
        val erreur = assertFailsWith<IllegalArgumentException> {
            Configurateur.appliquer(Modeles.lynx(), listOf("GPS", "JANTES"))
        }

        assertContains(erreur.message.orEmpty(), "JANTES")
    }
}
