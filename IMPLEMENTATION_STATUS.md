# TriPin — aktuálny stav implementácie

Tento dokument opisuje stav zdrojového kódu v čase poslednej kontroly. Nie je to cieľová špecifikácia. Požadované budúce správanie je definované v [SPEC.md](./SPEC.md) a technický návrh v [DESIGN.md](./DESIGN.md).

## Posledná kontrola

- Dátum: 2026-11-28
- Projekt: Android aplikácia TriPin
- Stav zostavenia: `App/gradlew.bat assembleDebug` prešiel úspešne
- Testy: automatizované testy projektu neboli nájdené ani spustené
- Zdroj overenia: aktuálny zdrojový kód v `App/app/src/main/`

## Súhrn

Projekt je funkčný základ aplikácie, nie hotové MVP. Existuje základná navigácia, kamera, lokálna Room databáza, priečinky, značky a zobrazenie detailu fotografie. Viaceré tlačidlá a obrazovky však ešte neposkytujú správanie požadované v špecifikácii.

## Stav oblastí

| Oblasť | Stav | Skutočný stav |
|---|---|---|
| Zostavenie projektu | Hotové | Debug APK sa zostaví úspešne. |
| Kamera | Čiastočne hotové | CameraX vytvorí fotografiu do cache a zobrazí náhľad. |
| Opakované fotografovanie | Čiastočne hotové | Náhľad umožňuje návrat ku kamere, ale tok nemá úplné chybové stavy. |
| Uloženie fotografie | Čiastočne hotové | Súbor sa kopíruje do interného úložiska a vytvorí sa záznam v Room. Rozmery súboru sa ukladajú ako `0`. |
| Priečinky | Čiastočne hotové | Vytvorenie, premenovanie a základné mazanie existujú v repository; hierarchická navigácia a úplné UI chýbajú. |
| Značky | Čiastočne hotové | Vytvorenie, mazanie a väzby s fotografiami existujú; úplná správa a vyhľadávanie AND/OR chýbajú. |
| Galéria | Čiastočne hotové | Fotografie sa zobrazujú v mriežke a možno otvoriť detail. Triedenie, výber a úplná galéria chýbajú. |
| Detail fotografie | Čiastočne hotové | Zobrazí súbor, čas, veľkosť a značky; mazanie nemá potvrdenie a chýbajú úpravy metadát. |
| Export | Nehotové | Tlačidlo existuje, ale akcia exportu nie je implementovaná. |
| GPS súradnice | Nehotové | Polia `latitude` a `longitude` v modeli existujú, ale kamera polohu nezískava ani neodovzdáva. |
| Mesto a krajina | Nehotové | Reverse geocoding ani ručné zadanie lokácie nie sú implementované. |
| Geografické miesta | Nehotové | `Place`, návrhy miest a potvrdenie používateľom neexistujú. |
| Spracovanie po obnovení siete | Nehotové | `LocationResolutionJob`, WorkManager a opakovanie geokódovania neexistujú. |
| Mapa cestovania | Nehotové | Neexistuje obrazovka mapy ani zoskupenie `Krajina → Mesto → Miesto → Fotografie`. |
| Nastavenia | Nehotové | DataStore je v závislostiach, ale obrazovka a uložené nastavenia nie sú implementované. |
| Lokalizácia | Nehotové | Používateľské texty v obrazovkách sú prevažne v angličtine, hoci dokumentácia požaduje slovenčinu. |

## Zistené technické problémy

### Mazanie fotografie neudržiava súborový systém

Repository odstráni databázový záznam a väzby, ale predtým neodstráni súbor z `filesDir/photos`. Opakované mazanie preto môže zanechávať sirotené súbory a zaberať úložisko.

### Mazanie priečinka nemá overený deštruktívny tok

DAO odstráni priečinok, ale aktuálny tok nepreukazuje rekurzívne odstránenie vnorených priečinkov, súborov fotografií a používateľského potvrdenia.

### Migrácia databázy je deštruktívna

Room používa `fallbackToDestructiveMigration()`. Pri zvýšení verzie bez migrácie môže dôjsť k strate všetkých lokálnych fotografických metadát.

### Značky nemajú databázovú ochranu proti duplicite

`normalizedName` sa ukladá, ale nie je naň definovaný jedinečný index. Dve značky s rovnakým normalizovaným názvom preto môžu vzniknúť súčasne.

### Stav UI nie je úplný

Niektoré operácie prebiehajú vo ViewModel coroutine bez výsledkového stavu pre úspech alebo chybu. Používateľ môže vidieť úspešný tok aj v prípade zlyhania zápisu.

## Poradie ďalšej implementácie

1. Opraviť konzistentné uloženie a mazanie súborov spolu s databázou.
2. Dokončiť priečinky, potvrdenia mazania a hierarchickú navigáciu.
3. Dokončiť správu značiek a vyhľadávanie AND/OR.
4. Pridať získanie GPS súradníc pri fotografovaní a bezpečné spracovanie oprávnenia.
5. Pridať manuálnu lokáciu a stav `Lokácia neuvedená`.
6. Pridať `Place`, návrhy miest a asynchrónne geokódovanie.
7. Pridať opakované spracovanie lokácie po obnovení siete.
8. Implementovať export, lokalizáciu a testy.
9. Implementovať mapu cestovania až po stabilizácii lokalizačných dát.

## Pravidlá aktualizácie

- Dokument aktualizovať po každej významnej zmene implementácie.
- Stav `Hotové` používať iba vtedy, keď je funkcia overiteľná v kóde a podľa možnosti aj testom.
- Požiadavky, ktoré ešte nie sú implementované, nepresúvať do tohto dokumentu ako hotové len preto, že sú popísané v `SPEC.md`.
- Pri každej zmene dátového modelu aktualizovať aj [DESIGN.md](./DESIGN.md) a [CODE_STRUCTURE.md](./CODE_STRUCTURE.md), ak sa zmení štruktúra projektu.
