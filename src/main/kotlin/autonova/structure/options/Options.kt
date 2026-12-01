package autonova.structure.options

import java.math.BigDecimal
import java.math.RoundingMode

// Partie B.1 : le décorateur abstrait. Il EST un IVehicule ; à vous de faire qu'il en CONTIENNE un.
// (Kotlin : un simple paramètre de constructeur n'est pas visible dans les propriétés de la classe.
//  Pour le garder, transformez-le en propriété : `private val vehicule` ou `protected val vehicule`.)
abstract class Option(vehicule: IVehicule) : IVehicule {
    val _vehicule: IVehicule = vehicule

    // En Kotlin, un membre `override` reste redéfinissable dans les sous-classes (comme `virtual` en C#).
    override val description: String get() = _vehicule.description
    override val prixHt: BigDecimal get() = _vehicule.prixHt
}

// Partie B.2 : les décorateurs concrets
class Gps(vehicule: IVehicule) : Option(vehicule) {
    override val description: String get() = super.description+" + GPS"
    override val prixHt: BigDecimal get() = super.prixHt+ BigDecimal(450)
}

class ToitOuvrant(vehicule: IVehicule) : Option(vehicule) {
    override val description: String get() = super.description+" + toit ouvrant"
    override val prixHt: BigDecimal get() = super.prixHt+ BigDecimal(900)
}

class Attelage(vehicule: IVehicule) : Option(vehicule) {
    override val description: String get() = super.description+" + attelage"
    override val prixHt: BigDecimal get() = super.prixHt+ BigDecimal(650)
}

// Partie B.3
class ExtensionGarantie(vehicule: IVehicule) : Option(vehicule) {
    override val description: String get() = super.description+" + garantie 5 ans"
    override val prixHt: BigDecimal get() = (super.prixHt* BigDecimal(1.05)).setScale(2, RoundingMode.HALF_UP)
}
