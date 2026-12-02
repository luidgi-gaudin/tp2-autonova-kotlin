package autonova.structure.lots

import autonova.structure.options.IVehicule
import java.math.BigDecimal

/** Le composant : ce qu'on peut mettre dans une commande d'entreprise. */
interface IElementVendable {
    val nom: String
    val prixHt: BigDecimal
    val nombreVehicules: Int
    fun lignes(niveau: Int = 0): List<String>

    fun contient(element: IElementVendable): Boolean
}

// Partie C.1 : la feuille
class VehiculeVendu(private val vehicule: IVehicule) : IElementVendable {
    override val nom: String get() = vehicule.description
    override val prixHt: BigDecimal get() = vehicule.prixHt
    override val nombreVehicules: Int get() = 1
    override fun lignes(niveau: Int): List<String> =
        listOf("  ".repeat(niveau) + "$nom : ${prixHt.toPlainString()} €")

    override fun contient(element: IElementVendable): Boolean = this === element
}

// Partie C.2 : le composite
class Lot(override val nom: String) : IElementVendable {
    private val _elements = mutableListOf<IElementVendable>()

    val elements: List<IElementVendable> get() = _elements

    fun ajouter(element: IElementVendable): Lot {
        check(!element.contient(this)) { "Le lot « $nom » ne peut pas se contenir lui-même" }
        _elements.add(element)
        return this
    }

    fun ajouter(vehicule: IVehicule): Lot = ajouter(VehiculeVendu(vehicule))

    override val prixHt: BigDecimal get() {
        var prixHt = BigDecimal.ZERO
        for (element in _elements) {
            prixHt += element.prixHt
        }
        return prixHt
    }

    override val nombreVehicules: Int get() {
        var nbVehicules = 0
        for (element in _elements) {
            nbVehicules += element.nombreVehicules
        }
        return nbVehicules
    }

    // Partie C.3
    override fun lignes(niveau: Int): List<String> {
        val resultat = mutableListOf<String>()
        resultat.add("  ".repeat(niveau) + "$nom ($nombreVehicules véhicules) : ${prixHt.toPlainString()} €")
        for (element in _elements) {
            resultat.addAll(element.lignes(niveau+1))
        }
        return resultat
    }

    override fun contient(element: IElementVendable): Boolean {
        if (this === element) return true
        for (e in _elements) {
            if (e.contient(element)) return true
        }
        return false
    }
}
