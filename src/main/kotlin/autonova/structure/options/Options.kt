package autonova.structure.options

import java.math.BigDecimal

// Partie B.1 : le décorateur abstrait. Il EST un IVehicule ; à vous de faire qu'il en CONTIENNE un.
// (Kotlin : un simple paramètre de constructeur n'est pas visible dans les propriétés de la classe.
//  Pour le garder, transformez-le en propriété : `private val vehicule` ou `protected val vehicule`.)
abstract class Option(vehicule: IVehicule) : IVehicule {
    // En Kotlin, un membre `override` reste redéfinissable dans les sous-classes (comme `virtual` en C#).
    override val description: String get() = TODO("Partie B.1")
    override val prixHt: BigDecimal get() = TODO("Partie B.1")
}

// Partie B.2 : les décorateurs concrets
class Gps(vehicule: IVehicule) : Option(vehicule) {
}

class ToitOuvrant(vehicule: IVehicule) : Option(vehicule) {
}

class Attelage(vehicule: IVehicule) : Option(vehicule) {
}

// Partie B.3
class ExtensionGarantie(vehicule: IVehicule) : Option(vehicule) {
}
