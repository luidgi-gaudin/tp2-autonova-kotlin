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

4. Par héritage, il faudrait une classe par combinaison possible. Chaque option est soit prise, soit pas prise : avec 4 options, ça fait 2⁴ = 16 combinaisons par modèle (de « aucune option » à « les 4 options »). Pour 3 modèles : 3 × 16 = **48 classes** (`AsterE`, `AsterEAvecGps`, `AsterEAvecGpsEtToit`, …, `LynxAvecGpsToitAttelageGarantie`). Et ce compte est encore trop optimiste :

- l'ordre compte pour la garantie (question 5) : « GPS puis garantie » et « garantie puis GPS » n'ont pas le même prix, il faudrait donc encore plus de classes ;
- une option peut être prise deux fois (test B2, `Gps(Gps(Lynx))`) : le nombre de combinaisons devient infini, impossible à couvrir par héritage ;
- chaque nouvelle option double le nombre de classes (5 options → 3 × 2⁵ = 96).

J'en ai écrit **5** : la classe abstraite `Option` et les 4 décorateurs `Gps`, `ToitOuvrant`, `Attelage` et `ExtensionGarantie`. La classe `Modele` était fournie, et les 3 modèles en sont des instances, pas des classes. Toutes les combinaisons s'obtiennent en empilant les décorateurs à l'exécution : avec n options, il faut n classes au lieu de 2ⁿ.

5. Chaque décorateur calcule son prix à partir du prix de ce qu'il enveloppe. Les options à prix fixe *ajoutent* un montant, mais la garantie *multiplie* : elle coûte 5 % de ce qu'elle enveloppe. Son prix dépend donc de ce qu'il y a en dessous d'elle :

- `ExtensionGarantie(Gps(AsterE))` : la garantie enveloppe la voiture **avec** le GPS, soit (24 900 + 450) × 1,05 = **26 617,50 €**. La garantie couvre aussi le GPS.
- `Gps(ExtensionGarantie(AsterE))` : la garantie n'enveloppe que la voiture nue, soit 24 900 × 1,05 + 450 = 26 145 + 450 = **26 595 €**. Le GPS est ajouté après, sans être garanti.

La différence de 22,50 € correspond aux 5 % du GPS (450 × 0,05). Une suite d'additions donne le même résultat dans n'importe quel ordre, mais pas un mélange d'additions et de multiplications.

Le choix de l'ordre est une décision commerciale, mais le plus logique est de mettre la garantie **en dernier** : elle couvre alors le véhicule complet, avec toutes ses options (un GPS ou un toit ouvrant peuvent aussi tomber en panne). Surtout, le prix ne doit pas dépendre de l'ordre dans lequel le client a coché les cases : deux clients qui choisissent les mêmes options doivent payer le même prix.

Pour l'imposer, il faut agir dans le `Configurateur`, qui est le seul point d'entrée du site. Aujourd'hui, `appliquer` suit l'ordre des codes reçus, donc `["GAR5", "GPS"]` et `["GPS", "GAR5"]` donnent deux prix différents. Il faudrait appliquer `GAR5` après toutes les autres options, quelle que soit sa place dans la liste (par exemple en déplaçant `GAR5` à la fin avant d'appliquer les codes), ou bien refuser une liste où `GAR5` n'est pas en dernier. Le test B4 reste valable, puisque sa liste `["GPS", "TOIT", "GAR5"]` a déjà la garantie en dernier.

6. Deux fichiers, et uniquement en ajoutant du code :

- `Options.kt` : ajouter une classe `Jantes19` qui hérite de `Option` et redéfinit `description` (`" + jantes 19 pouces"`) et `prixHt` (+ 1 200 €), sur le modèle de `Gps`. On pourrait aussi la mettre dans son propre fichier `Jantes19.kt` : `Options.kt` ne serait alors même pas modifié.
- `Configurateur.kt` : ajouter une ligne dans la map, par exemple `"J19" to { v: IVehicule -> Jantes19(v) }`. Comme il n'y a ni `when` ni `if` par code, aucune autre ligne n'est à toucher.

Rien d'autre ne change : ni `IVehicule`, ni `Modele`, ni `Option`, ni les autres options, ni les lots. C'est le principe ouvert/fermé : on étend le programme en ajoutant une classe, sans modifier le code qui marche déjà. On ajouterait aussi un test pour la nouvelle option.

Attention au choix du code : il ne faut pas l'appeler `"JANTES"`. Le test B4 « Un code inconnu est refusé » utilise justement `"JANTES"` comme exemple de code inconnu, et il échouerait.

## Partie C · Composite

7.

8.

9.

## Bonus · Proxy

10.
