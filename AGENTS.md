# Pokyny pre prácu na TriPin

## Štruktúra

- Koreňový Gradle projekt používa modul `App/app`.
- Zdrojový kód je v `App/app/src/main`.
- Unit testy sú v `App/app/src/test` a instrumentované Compose testy v
  `App/app/src/androidTest`.

## Overenie zmien

Príkazy sa spúšťajú z koreňa repozitára v tomto poradí:

```powershell
git diff --check
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebugAndroidTest
```

`assembleDebugAndroidTest` iba kompiluje instrumentované testy. Ich výsledok
možno označiť ako úspešný až po spustení
`.\gradlew.bat :app:connectedDebugAndroidTest` s dostupným emulátorom alebo
zariadením.

Ak wrapper nemôže stiahnuť Gradle distribúciu, výsledok zapisuj ako
`unverified` s presnou chybou a nezamieňaj ho za úspešné zostavenie ani za
zlyhanie testu.

## Dokumentácia a zmeny modelu

- Funkčné správanie musí mať konkrétne kritérium v `SPEC.md` §7.
- Väzby požiadavka → kód → rozhodnutie → test patria do `TRACEABILITY.md`.
- Výsledky príkazov a obmedzenia patria do `IMPLEMENTATION_STATUS.md`.
- Každá zmena Room schémy musí obsahovať explicitnú migráciu a aktualizovať
  `DESIGN.md` a `CODE_STRUCTURE.md` podľa potreby.
- Nepoužívaj deštruktívny fallback databázy namiesto migrácie.
