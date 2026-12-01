package autonova.structure.paiement

import java.math.BigDecimal

enum class StatutPaiement { Accepte, Refuse, Indisponible }

data class ResultatPaiement(val statut: StatutPaiement, val message: String) {
    val accepte: Boolean get() = statut == StatutPaiement.Accepte
}

/** La cible : ce que le code d'AutoNova attend d'un prestataire de paiement. */
interface IServicePaiement {
    fun payer(moyen: String, montantEuros: BigDecimal): ResultatPaiement
}

/** Le client de la cible. Il ne connaît aucun prestataire. */
class Caisse(private val paiement: IServicePaiement) {
    fun encaisser(moyen: String, montantEuros: BigDecimal): String {
        val resultat = paiement.payer(moyen, montantEuros)
        return "${resultat.statut} : ${resultat.message}"
    }
}
