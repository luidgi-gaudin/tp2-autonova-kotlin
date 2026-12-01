package autonova.structure.options

// Partie B.4 : appliquer les options choisies sur le site, à partir de leurs codes
object Configurateur {
    fun appliquer(vehicule: IVehicule, codes: Iterable<String>): IVehicule {

        var vehicule: IVehicule = vehicule

        val options: Map<String, (IVehicule) -> IVehicule> = mapOf(
            "GPS" to {v: IVehicule -> Gps(v) },
            "TOIT" to {v: IVehicule -> ToitOuvrant(v)},
            "ATT" to {v: IVehicule -> Attelage(v)},
            "GAR5" to{v: IVehicule ->  ExtensionGarantie(v)}
        )

        for (code: String in codes) {
            val option = options[code]?: throw IllegalArgumentException(code)
            vehicule = option(vehicule)
        }
        return vehicule

    }
}
