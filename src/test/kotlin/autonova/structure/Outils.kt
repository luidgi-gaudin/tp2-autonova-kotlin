package autonova.structure

import java.math.BigDecimal
import kotlin.test.assertTrue

// BigDecimal.equals compare aussi l'échelle : 26617.5 != 26617.50.
// Les decimal C# ne font pas cette différence, donc les tests comparent les montants par leur valeur.

fun assertMontant(attendu: String, reel: BigDecimal) = assertTrue(
    BigDecimal(attendu).compareTo(reel) == 0,
    "Montant attendu : <$attendu>, obtenu : <${reel.toPlainString()}>",
)

fun assertMontant(attendu: Int, reel: BigDecimal) = assertMontant(attendu.toString(), reel)
