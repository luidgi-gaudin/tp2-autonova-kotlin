package autonova.structure.options

import java.math.BigDecimal

/** Le composant : un véhicule, avec ou sans options. */
interface IVehicule {
    val description: String
    val prixHt: BigDecimal
}

/** Le composant concret : un modèle nu. */
class Modele(private val nom: String, override val prixHt: BigDecimal) : IVehicule {
    override val description: String get() = nom
}

object Modeles {
    fun asterE(): IVehicule = Modele("Aster E", BigDecimal("24900"))
    fun volt(): IVehicule = Modele("Volt", BigDecimal("31500"))
    fun lynx(): IVehicule = Modele("Lynx", BigDecimal("18900"))
}
