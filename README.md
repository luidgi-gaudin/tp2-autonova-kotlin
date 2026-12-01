# TP 2 · AutoNova Structure, version Kotlin

Traduction fidèle du projet de départ C# (`depart 2`) : mêmes classes, mêmes parties, mêmes 28 tests.
Seul le langage change ; les patrons (Adapter, Decorator, Composite, Proxy) restent les mêmes.

## Ouvrir et lancer

- IntelliJ IDEA : *File → Open…* puis choisir ce dossier (projet Gradle, JDK 17).
- Lancer les tests : clic droit sur `src/test/kotlin` → *Run 'Tests in …'*, ou en terminal :

```bash
./gradlew test
```

Au départ, les 28 tests échouent avec `NotImplementedError` : chaque `TODO("Partie …")` est à remplacer.

## Où est quoi

| C# (`depart 2`) | Kotlin (ce projet) |
|---|---|
| `src/AutoNova.Structure/Paiement/*.cs` | `src/main/kotlin/autonova/structure/paiement/` |
| `src/AutoNova.Structure/Options/*.cs` | `src/main/kotlin/autonova/structure/options/` |
| `src/AutoNova.Structure/Lots/Lots.cs` | `src/main/kotlin/autonova/structure/lots/Lots.kt` |
| `src/AutoNova.Structure/Tarifs/Tarifs.cs` | `src/main/kotlin/autonova/structure/tarifs/Tarifs.kt` |
| `Externe/PayFlux.cs`, `Externe/Stripo.cs` (NE PAS MODIFIER) | `src/main/kotlin/payflux/sdk/`, `src/main/kotlin/stripo/api/` (NE PAS MODIFIER) |
| `tests/AutoNova.Structure.Tests/*.cs` | `src/test/kotlin/autonova/structure/*.kt` |

## Correspondances C# → Kotlin

| C# | Kotlin |
|---|---|
| `decimal` (`24_900m`) | `java.math.BigDecimal` (`BigDecimal("24900")`, `"24900".toBigDecimal()`) |
| `PrixHt`, `Payer(...)` | `prixHt`, `payer(...)` (camelCase) |
| `throw new NotImplementedException()` | `TODO("Partie …")` |
| `ArgumentException` | `IllegalArgumentException` (ou `require(...)`) |
| `InvalidOperationException` | `IllegalStateException` (ou `check(...)`) |
| `KeyNotFoundException` | `NoSuchElementException` |
| `IEnumerable<string>` | `List<String>` |
| `IReadOnlyList<T>` | `List<T>` (lecture seule) |
| `static class` | `object` |
| `TimeProvider` / `GetUtcNow()` | `java.time.Clock` / `instant()` |
| `TimeSpan` | `java.time.Duration` |
| `record` | `data class` |
| xUnit `[Fact]`, `Assert.Equal`, `Assert.Throws<T>` | `@Test`, `assertEquals`, `assertFailsWith<T>` |

Les noms d'interfaces gardent leur préfixe `I` (`IServicePaiement`, `IVehicule`, `IElementVendable`)
pour correspondre à l'énoncé, même si ce n'est pas l'usage en Kotlin.

## Pièges propres à Kotlin

- **Paramètres de constructeur** : en C#, un paramètre de constructeur primaire est utilisable partout dans la classe.
  En Kotlin, il ne l'est que s'il est déclaré `val` (`class A(private val x: X)`).
  C'est à vous de le faire pour `Option` (Partie B.1).
- **`override` reste ouvert** : une propriété `override` de `Option` peut être redéfinie dans `Gps`, etc.,
  et `super.prixHt` appelle la version du parent (comme `base.PrixHt` en C#).
- **BigDecimal et égalité** : `BigDecimal("26617.5") == BigDecimal("26617.50")` vaut `false` (l'échelle compte).
  Les tests comparent donc les montants avec `assertMontant` (fichier `Outils.kt`), qui compare la valeur.
  Pour comparer vous-même, utilisez `a.compareTo(b) == 0`.
- **Afficher un montant** (Partie C.3) : le test attend `71050 €`. `toPlainString()` évite la notation scientifique.
- **Opérateurs** : `+`, `-`, `*` fonctionnent directement entre deux `BigDecimal` en Kotlin.
