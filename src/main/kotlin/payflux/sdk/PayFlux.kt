// ============================================================================
//  Bibliothèque du prestataire PayFlux. NE PAS MODIFIER : ce code ne vous appartient pas.
// ============================================================================
package payflux.sdk

class PayFluxException(message: String) : Exception(message)

class PayFluxClient {
    /**
     * Débite une carte. Montant en CENTIMES.
     *
     * @return 0 : accepté · 5 : refusé par la banque · 51 : plafond dépassé
     * @throws PayFluxException Le service est indisponible.
     */
    fun debit(cardToken: String, amountCents: Long, currency: String): Int {
        require(currency == "EUR") { "Only EUR is supported" }
        if (cardToken == "tok_panne") throw PayFluxException("Gateway timeout")
        if (cardToken == "tok_refus") return 5
        return if (amountCents > 5_000_000) 51 else 0
    }
}
