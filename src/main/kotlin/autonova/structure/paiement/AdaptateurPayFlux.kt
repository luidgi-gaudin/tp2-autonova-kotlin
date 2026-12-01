package autonova.structure.paiement

import payflux.sdk.PayFluxClient
import payflux.sdk.PayFluxException
import java.math.BigDecimal

// Partie A.1
class AdaptateurPayFlux(private val payFlux: PayFluxClient) : IServicePaiement {
    override fun payer(moyen: String, montantEuros: BigDecimal): ResultatPaiement =
        try{
            val codeReponse = payFlux.debit(moyen, (montantEuros*(100).toBigDecimal()).toLong(), "EUR")
            when(codeReponse){
                0 -> { ResultatPaiement(StatutPaiement.Accepte, "Paiement accepté")}
                51 -> { ResultatPaiement(StatutPaiement.Refuse, "Plafond de la carte dépassé")}
                else -> { ResultatPaiement(StatutPaiement.Refuse, "Paiement refusé (code $codeReponse)")
                }
            }
        }catch(p: PayFluxException){
            ResultatPaiement(StatutPaiement.Indisponible, "Service de paiement indisponible")
        }
}
