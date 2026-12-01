package autonova.structure.paiement

import stripo.api.StripoGateway
import java.math.BigDecimal

// Partie A.2
class AdaptateurStripo(private val stripo: StripoGateway) : IServicePaiement {
    override fun payer(moyen: String, montantEuros: BigDecimal): ResultatPaiement = TODO("Partie A.2")
}
