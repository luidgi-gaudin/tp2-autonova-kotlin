package autonova.structure.lots

import autonova.structure.options.IVehicule
import java.math.BigDecimal

/** Le composant : ce qu'on peut mettre dans une commande d'entreprise. */
interface IElementVendable {
    val nom: String
    val prixHt: BigDecimal
    val nombreVehicules: Int
    fun lignes(niveau: Int = 0): List<String>
}

// Partie C.1 : la feuille
class VehiculeVendu(private val vehicule: IVehicule) : IElementVendable {
    override val nom: String get() = TODO("Partie C.1")
    override val prixHt: BigDecimal get() = TODO("Partie C.1")
    override val nombreVehicules: Int get() = TODO("Partie C.1")
    override fun lignes(niveau: Int): List<String> = TODO("Partie C.1")
}

// Partie C.2 : le composite
class Lot(override val nom: String) : IElementVendable {
    private val _elements = mutableListOf<IElementVendable>()

    val elements: List<IElementVendable> get() = _elements

    fun ajouter(element: IElementVendable): Lot = TODO("Partie C.2")

    fun ajouter(vehicule: IVehicule): Lot = ajouter(VehiculeVendu(vehicule))

    override val prixHt: BigDecimal get() = TODO("Partie C.2")

    override val nombreVehicules: Int get() = TODO("Partie C.2")

    // Partie C.3
    override fun lignes(niveau: Int): List<String> = TODO("Partie C.3")
}
