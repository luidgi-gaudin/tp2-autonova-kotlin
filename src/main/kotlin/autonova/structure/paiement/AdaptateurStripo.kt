package autonova.structure.paiement

import payflux.sdk.PayFluxException
import stripo.api.ChargeRequest
import stripo.api.ChargeResponse
import stripo.api.StripoGateway
import java.math.BigDecimal

// Partie A.2
class AdaptateurStripo(private val stripo: StripoGateway) : IServicePaiement {
    override fun payer(moyen: String, montantEuros: BigDecimal): ResultatPaiement =
        try{

            val response: ChargeResponse = stripo.createCharge(ChargeRequest(montantEuros.toDouble(), moyen, "commande autonova"))
                when(response.status){
                    "succeeded" -> ResultatPaiement(StatutPaiement.Accepte, "Paiement accepté")
                    else -> ResultatPaiement(StatutPaiement.Refuse, "Paiement refusé (${response.failureCode})")
                }
        }catch (p: PayFluxException){
             ResultatPaiement(StatutPaiement.Indisponible, "Service indisponible");
        }
}
