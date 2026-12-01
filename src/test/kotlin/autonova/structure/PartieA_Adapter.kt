package autonova.structure

import autonova.structure.paiement.AdaptateurPayFlux
import autonova.structure.paiement.AdaptateurStripo
import autonova.structure.paiement.Caisse
import autonova.structure.paiement.IServicePaiement
import autonova.structure.paiement.ResultatPaiement
import autonova.structure.paiement.StatutPaiement
import payflux.sdk.PayFluxClient
import stripo.api.StripoGateway
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PartieA_Adapter {
    private fun payFlux(): IServicePaiement = AdaptateurPayFlux(PayFluxClient())
    private fun stripo(): IServicePaiement = AdaptateurStripo(StripoGateway())

    @Test
    fun `A1 Un paiement PayFlux normal est accepté`() {
        val resultat = payFlux().payer("tok_4242", "29880".toBigDecimal())

        assertEquals(ResultatPaiement(StatutPaiement.Accepte, "Paiement accepté"), resultat)
    }

    @Test
    fun `A1 Le montant est converti en centimes`() {
        // 50 000,00 € = 5 000 000 centimes : juste au plafond, donc accepté
        assertTrue(payFlux().payer("tok_4242", "50000".toBigDecimal()).accepte)
    }

    @Test
    fun `A1 Un centime de trop dépasse le plafond`() {
        val resultat = payFlux().payer("tok_4242", "50000.01".toBigDecimal())

        assertEquals(ResultatPaiement(StatutPaiement.Refuse, "Plafond de la carte dépassé"), resultat)
    }

    @Test
    fun `A1 Un refus bancaire donne son code`() {
        val resultat = payFlux().payer("tok_refus", "100".toBigDecimal())

        assertEquals(ResultatPaiement(StatutPaiement.Refuse, "Paiement refusé (code 5)"), resultat)
    }

    @Test
    fun `A1 Une panne PayFlux ne remonte pas d'exception`() {
        val resultat = payFlux().payer("tok_panne", "100".toBigDecimal())

        assertEquals(ResultatPaiement(StatutPaiement.Indisponible, "Service de paiement indisponible"), resultat)
    }

    @Test
    fun `A2 Un paiement Stripo normal est accepté`() {
        assertEquals(
            ResultatPaiement(StatutPaiement.Accepte, "Paiement accepté"),
            stripo().payer("src_4242", "29880".toBigDecimal()),
        )
    }

    @Test
    fun `A2 Un refus Stripo donne sa raison`() {
        assertEquals(
            ResultatPaiement(StatutPaiement.Refuse, "Paiement refusé (card_declined)"),
            stripo().payer("src_refus", "100".toBigDecimal()),
        )
    }

    @Test
    fun `A3 La caisse fonctionne avec les deux prestataires sans les connaître`() {
        assertEquals("Accepte : Paiement accepté", Caisse(payFlux()).encaisser("tok_4242", "100".toBigDecimal()))
        assertEquals("Accepte : Paiement accepté", Caisse(stripo()).encaisser("src_4242", "100".toBigDecimal()))
    }
}
