package autonova.structure.options

// Partie B.4 : appliquer les options choisies sur le site, à partir de leurs codes
object Configurateur {
    fun appliquer(vehicule: IVehicule, codes: Iterable<String>): IVehicule {

        var _vehicule: IVehicule = vehicule

        val options: Map<String, (IVehicule) -> IVehicule> = mapOf(
            "GPS" to {_vehicule: IVehicule -> Gps(_vehicule) },
            "TOIT" to {_vehicule: IVehicule -> ToitOuvrant(_vehicule)},
            "ATT" to {_vehicule: IVehicule -> Attelage(_vehicule)},
            "GAR5" to{_vehicule: IVehicule ->  ExtensionGarantie(_vehicule)}
        )

        for (code: String in codes) {
            val option = options[code]?: throw IllegalArgumentException(code)
            _vehicule = option(_vehicule)
        }
        return _vehicule

    }
}
