# TP 2 · Réponses

Binôme :

## Partie A · Adapter

1. Diagramme de classes et participants :

```mermaid
classDiagram
  direction LR

  class Caisse {
    -paiement: IServicePaiement
    +encaisser(moyen: String, montantEuros: BigDecimal) String
  }
  class IServicePaiement {
    <<interface>>
    +payer(moyen: String, montantEuros: BigDecimal) ResultatPaiement
  }
  class ResultatPaiement {
    +statut: StatutPaiement
    +message: String
    +accepte: Boolean
  }
  class StatutPaiement {
    <<enumeration>>
    Accepte
    Refuse
    Indisponible
  }
  class AdaptateurPayFlux {
    -payFlux: PayFluxClient
    +payer(moyen: String, montantEuros: BigDecimal) ResultatPaiement
  }
  class AdaptateurStripo {
    -stripo: StripoGateway
    +payer(moyen: String, montantEuros: BigDecimal) ResultatPaiement
  }
  class PayFluxClient {
    +debit(cardToken: String, amountCents: Long, currency: String) Int
  }
  class PayFluxException
  class StripoGateway {
    +createCharge(request: ChargeRequest) ChargeResponse
  }
  class ChargeRequest {
    +amount: Double
    +source: String
    +description: String
  }
  class ChargeResponse {
    +status: String
    +failureCode: String?
  }

  Caisse --> IServicePaiement : utilise
  IServicePaiement ..> ResultatPaiement : renvoie
  ResultatPaiement --> StatutPaiement
  IServicePaiement <|.. AdaptateurPayFlux : implémente
  IServicePaiement <|.. AdaptateurStripo : implémente
  AdaptateurPayFlux --> PayFluxClient : délègue
  AdaptateurStripo --> StripoGateway : délègue
  PayFluxClient ..> PayFluxException : lève
  AdaptateurPayFlux ..> PayFluxException : intercepte
  StripoGateway ..> ChargeRequest
  StripoGateway ..> ChargeResponse
```

| Participant | Classe(s) |
|---|---|
| Target | `IServicePaiement` (avec `ResultatPaiement` et `StatutPaiement`) : l'interface qu'attend le code d'AutoNova |
| Client | `Caisse` : elle n'utilise que `IServicePaiement` et ne connaît aucun prestataire |
| Adaptee | `PayFluxClient` (avec `PayFluxException`) et `StripoGateway` (avec `ChargeRequest` et `ChargeResponse`) : les bibliothèques externes, qu'on ne peut pas modifier |
| Adapter | `AdaptateurPayFlux` et `AdaptateurStripo` : ils implémentent `IServicePaiement` et délèguent au prestataire |

C'est un **adaptateur d'objet** : l'adaptateur contient l'adapté, reçu dans son constructeur (`private val payFlux`, `private val stripo`), au lieu d'en hériter. En Kotlin, un adaptateur de classe (par héritage) serait d'ailleurs impossible, car `PayFluxClient` et `StripoGateway` sont `final`.

Ce que chaque adaptateur traduit :

| | `IServicePaiement` (cible) | PayFlux | Stripo |
|---|---|---|---|
| Nom de la méthode | `payer` | `debit` | `createCharge` |
| Unité du montant | euros | centimes | euros |
| Type du montant | `BigDecimal` | `Long` | `Double` |
| Paramètres | `moyen`, `montantEuros` | `cardToken`, `amountCents`, `currency = "EUR"` | un objet `ChargeRequest` |
| Forme de la réponse | `ResultatPaiement` | un code `Int` (0, 5, 51…) | `ChargeResponse` avec `status` en texte |
| Gestion des erreurs | statut `Indisponible` | lève `PayFluxException` | `status = "failed"` + `failureCode` |

2. Parce que la `Caisse` (le client) ne doit dépendre que de la cible `IServicePaiement`, et pas de PayFlux.

- `PayFluxException` appartient à la bibliothèque PayFlux. Si elle remontait, la `Caisse` devrait l'attraper avec un `catch (e: PayFluxException)`. Elle connaîtrait alors PayFlux, et l'adaptateur ne servirait plus à rien. Passer à Stripo, qui ne lève pas d'exception mais renvoie `status = "failed"`, obligerait aussi à modifier la `Caisse`, ce qui est interdit.
- Dans le contrat de `IServicePaiement`, une panne n'est pas une exception : c'est un résultat prévu, `StatutPaiement.Indisponible`. La gestion des erreurs fait partie de ce que l'adaptateur doit traduire, au même titre que les noms, les unités et les types. Chaque prestataire signale ses échecs à sa façon (exception et codes chiffrés chez PayFlux, texte `status` et `failureCode` chez Stripo) ; l'adaptateur ramène tout à un `ResultatPaiement`.
- La `Caisse` n'a pas de `try/catch` : une exception non traduite ferait planter l'encaissement au lieu d'afficher `Indisponible : Service de paiement indisponible` (test A1 « Une panne PayFlux ne remonte pas d'exception »).

Dans `AdaptateurPayFlux`, seule `PayFluxException` doit être traduite, et pas toutes les exceptions. Une `IllegalArgumentException` (devise autre que l'euro) ou une `ArithmeticException` levée par `longValueExact()` (montant à plus de 2 décimales) sont des erreurs de programmation, pas des pannes du service : elles ne doivent pas être masquées en « indisponible ».

3. Un `Double` est un nombre à virgule flottante en base 2 : la plupart des montants décimaux ne peuvent pas y être stockés exactement. Par exemple, `50000.01` devient en réalité `50000.0100000000020372681319713592529296875`, et `0.1 + 0.2` donne `0.30000000000000004`. Sur un seul montant l'écart est minuscule. Mais il s'accumule dès qu'on additionne ou qu'on multiplie (totaux, TVA, remises), il peut fausser une comparaison d'égalité ou de seuil (comme le plafond `amount > 80_000` de Stripo), et il peut décaler un arrondi d'un centime. Pour de l'argent, il faut un calcul exact au centime. C'est pour ça que tout le code d'AutoNova travaille en `BigDecimal` (l'équivalent du `decimal` en C#).

La conversion doit donc être faite le plus tard possible, à la frontière avec le prestataire : dans `AdaptateurStripo`, au moment de construire la requête (`ChargeRequest(montantEuros.toDouble(), moyen, …)`). Le `Double` ne sert qu'à transmettre la valeur, aucun calcul n'est fait avec. `IServicePaiement`, la `Caisse` et le reste du code ne manipulent que des `BigDecimal`. Si on change de prestataire, la conversion disparaît avec son adaptateur. C'est la même logique pour PayFlux : la conversion euros → centimes (`Long`) est faite dans `AdaptateurPayFlux`, avec `longValueExact()`, qui lève une erreur si le montant a plus de 2 décimales au lieu de couper les centimes en trop sans prévenir.

## Partie B · Decorator

4.

5.

6.

## Partie C · Composite

7.

8.

9.

## Bonus · Proxy

10.
