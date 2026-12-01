package autonova.structure

import autonova.structure.lots.IElementVendable
import autonova.structure.lots.Lot
import autonova.structure.lots.VehiculeVendu
import autonova.structure.options.Attelage
import autonova.structure.options.Gps
import autonova.structure.options.Modeles
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class PartieC_Composite {
    private fun flotte(): Lot {
        val utilitaires = Lot("Utilitaires")
            .ajouter(Attelage(Modeles.lynx()))
            .ajouter(Attelage(Modeles.lynx()))

        return Lot("Flotte Transports Rhône")
            .ajouter(utilitaires)
            .ajouter(Gps(Modeles.volt()))
    }

    @Test
    fun `C1 Un véhicule vendu reprend le véhicule décoré`() {
        val element: IElementVendable = VehiculeVendu(Gps(Modeles.asterE()))

        assertEquals("Aster E + GPS", element.nom)
        assertMontant(25_350, element.prixHt)
        assertEquals(1, element.nombreVehicules)
    }

    @Test
    fun `C2 Un lot vide ne contient rien`() {
        val lot = Lot("Vide")

        assertMontant(0, lot.prixHt)
        assertEquals(0, lot.nombreVehicules)
    }

    @Test
    fun `C2 Un lot additionne ses éléments`() {
        val lot = Lot("Duo").ajouter(Modeles.asterE()).ajouter(Modeles.lynx())

        assertMontant(43_800, lot.prixHt)
        assertEquals(2, lot.nombreVehicules)
    }

    @Test
    fun `C2 Un lot de lots additionne à tous les niveaux`() {
        val flotte = flotte()

        assertEquals(3, flotte.nombreVehicules)
        assertMontant(71_050, flotte.prixHt)
    }

    @Test
    fun `C2 Le client traite véhicule et lot de la même façon`() {
        val commande: List<IElementVendable> = listOf(flotte(), VehiculeVendu(Modeles.asterE()))

        assertMontant(95_950, commande.sumOf { it.prixHt })
        assertEquals(4, commande.sumOf { it.nombreVehicules })
    }

    @Test
    fun `C3 Les lignes affichent l'arbre avec indentation`() {
        val attendu = listOf(
            "Flotte Transports Rhône (3 véhicules) : 71050 €",
            "  Utilitaires (2 véhicules) : 39100 €",
            "    Lynx + attelage : 19550 €",
            "    Lynx + attelage : 19550 €",
            "  Volt + GPS : 31950 €",
        )

        assertEquals(attendu, flotte().lignes())
    }

    @Test
    fun `C4 Un lot ne peut pas s'ajouter à lui-même`() {
        val lot = Lot("Boucle")

        assertFailsWith<IllegalStateException> { lot.ajouter(lot) }
    }

    @Test
    fun `C4 Un lot ne peut pas contenir un lot qui le contient`() {
        val parent = Lot("Parent")
        val enfant = Lot("Enfant")
        val petitEnfant = Lot("Petit-enfant")
        parent.ajouter(enfant)
        enfant.ajouter(petitEnfant)

        assertFailsWith<IllegalStateException> { petitEnfant.ajouter(parent) }
        assertTrue(petitEnfant.elements.isEmpty())
    }
}
