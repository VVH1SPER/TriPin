# TriPin — aktuálny stav implementácie

Tento dokument opisuje stav zdrojového kódu v čase poslednej kontroly. Nie je to cieľová špecifikácia. Požadované budúce správanie je definované v [SPEC.md](./SPEC.md) a technický návrh v [DESIGN.md](./DESIGN.md).

## Posledná kontrola

- Dátum: 2026-11-29
- Projekt: Android aplikácia TriPin
- Stav zostavenia: `App/gradlew.bat assembleDebug` prešiel úspešne
- Testy: `App/gradlew.bat testDebugUnitTest` prešiel úspešne; repository testy pokrývajú fotografie, priečinky, značky a uloženie GPS súradníc
- Zdroj overenia: aktuálny zdrojový kód v `App/app/src/main/`

## Súhrn

Projekt je funkčný základ aplikácie, nie hotové MVP. Existuje základná navigácia, kamera, lokálna Room databáza, priečinky, značky a zobrazenie detailu fotografie. Viaceré tlačidlá a obrazovky však ešte neposkytujú správanie požadované v špecifikácii.

## Stav oblastí

| Oblasť | Stav | Skutočný stav |
|---|---|---|
| Zostavenie projektu | Hotové | Debug APK sa zostaví úspešne. |
| Kamera | Čiastočne hotové | CameraX vytvorí fotografiu do cache a zobrazí náhľad. |
| Opakované fotografovanie | Čiastočne hotové | Náhľad umožňuje návrat ku kamere, ale tok nemá úplné chybové stavy. |
| Uloženie fotografie | Čiastočne hotové | Súbor sa kopíruje do interného úložiska a vytvorí sa záznam v Room. Pri zlyhaní zápisu sa dočasný súbor odstráni; rozmery súboru sa stále ukladajú ako `0`. |
| Priečinky | Čiastočne hotové | Vytvorenie, premenovanie a rekurzívne mazanie existujú; UI umožňuje otvoriť priečinok, vytvoriť vnorený priečinok, vrátiť sa späť a potvrdiť mazanie. Chýba samostatné plnohodnotné zobrazenie hierarchie. |
| Značky | Čiastočne hotové | Vytvorenie, premenovanie a mazanie s potvrdením existuje; obrazovka obsahuje vyhľadávanie tagov a hlavná obrazovka filtruje fotografie v režime ANY/ALL. Databázová kontrola zabraňuje duplicitným normalizovaným názvom. |
| Galéria | Čiastočne hotové | Fotografie sa zobrazujú v štvorcovej mriežke s orezaným náhľadom a možno otvoriť detail. Triedenie, výber a úplná galéria chýbajú. |
| Detail fotografie | Čiastočne hotové | Zobrazí súbor, čas, veľkosť v MB, GPS súradnice, mesto a značky; akcie Export a Delete sú v menu vpravo hore, ale chýbajú úpravy metadát. |
| Export | Nehotové | Tlačidlo existuje, ale akcia exportu nie je implementovaná. |
| GPS súradnice | Čiastočne hotové | Kamera žiada o presnú alebo približnú polohu, používa aktuálnu alebo poslednú známu polohu, umožňuje opakovať získanie polohy pred uložením a ukladá `latitude`/`longitude` pri fotografii. Chýba ešte testovanie odmietnutia oprávnenia na zariadení. |
| Mesto a krajina | Čiastočne hotové | Mesto sa zisťuje z GPS cez Android `Geocoder` a zobrazuje sa pri náhľade aj v detaile fotografie. Krajina, manuálne zadanie a opakované spracovanie po zlyhaní ešte chýbajú. |
| Geografické miesta | Nehotové | `Place`, návrhy miest a potvrdenie používateľom neexistujú. |
| Spracovanie po obnovení siete | Nehotové | `LocationResolutionJob`, WorkManager a opakovanie geokódovania neexistujú. |
| Mapa cestovania | Nehotové | Neexistuje obrazovka mapy ani zoskupenie `Krajina → Mesto → Miesto → Fotografie`. |
| Nastavenia | Nehotové | DataStore je v závislostiach, ale obrazovka a uložené nastavenia nie sú implementované. |
| Lokalizácia | Nehotové | Používateľské texty v obrazovkách sú prevažne v angličtine, hoci dokumentácia požaduje slovenčinu. |

## Zistené technické problémy

### Mazanie fotografie vyžaduje ďalšie integračné testy

Základný tok mazania teraz najprv dočasne presunie súbor, odstráni databázový záznam a následne odstráni dočasný súbor. Tento tok je pokrytý repository testom. Chýbajú však testy zlyhania súborového systému a správanie pri zlyhaní posledného odstránenia dočasného súboru treba ešte overiť.

### Mazanie priečinka vyžaduje ďalšie integračné testy

Repository teraz prechádza strom vnorených priečinkov, maže súvisiace fotografie s ich súbormi a následne maže priečinky od najnižšej úrovne. Základný rekurzívny tok je pokrytý repository testom; chýbajú testy pri zlyhaní uprostred operácie.

### Migrácia databázy je deštruktívna

Room používa `fallbackToDestructiveMigration()`. Pri zvýšení verzie bez migrácie môže dôjsť k strate všetkých lokálnych fotografických metadát.

### Značky nemajú databázovú ochranu proti duplicite

`normalizedName` sa ukladá, ale nie je naň definovaný jedinečný index. Dve značky s rovnakým normalizovaným názvom preto môžu vzniknúť súčasne.

### Stav UI nie je úplný

Niektoré operácie prebiehajú vo ViewModel coroutine bez výsledkového stavu pre úspech alebo chybu. Používateľ môže vidieť úspešný tok aj v prípade zlyhania zápisu.

## Poradie ďalšej implementácie

1. Doplniť testy konzistentného uloženia a mazania súborov spolu s databázou.
2. Doplniť samostatné zobrazenie hierarchie a integračné testy priečinkov.
3. Dokončiť automatizované testy správy značiek a vyhľadávania AND/OR.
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
