// ============================================================================
//  Bibliothèque du prestataire Stripo. NE PAS MODIFIER : ce code ne vous appartient pas.
// ============================================================================
package stripo.api

data class ChargeRequest(val amount: Double, val source: String, val description: String)

data class ChargeResponse(val status: String, val failureCode: String?)

class StripoGateway {
    /** `status` vaut "succeeded" ou "failed". Montant en euros, en Double. */
    fun createCharge(request: ChargeRequest): ChargeResponse =
        if (request.source == "src_refus" || request.amount > 80_000)
            ChargeResponse("failed", "card_declined")
        else
            ChargeResponse("succeeded", null)
}
