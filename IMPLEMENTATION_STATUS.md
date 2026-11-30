# TriPin — aktuálny stav implementácie

Tento dokument opisuje stav zdrojového kódu v čase poslednej kontroly. Nie je to cieľová špecifikácia. Požadované budúce správanie je definované v [SPEC.md](./SPEC.md) a technický návrh v [DESIGN.md](./DESIGN.md).

## Posledná kontrola

- Dátum: 2026-11-30
- Projekt: Android aplikácia TriPin
- Stav zostavenia: `App/gradlew.bat assembleDebug` prešiel úspešne
- Testy: `App/gradlew.bat testDebugUnitTest` prešiel úspešne; repository testy pokrývajú fotografie, priečinky, značky, uloženie GPS súradníc, rollback pri neplatnej väzbe tagu a chýbajúce alebo neplatné zdrojové súbory. Compose UI test pre hierarchiu sa úspešne kompiluje cez `App/gradlew.bat assembleDebugAndroidTest`, ale na tomto počítači nebolo dostupné zariadenie na jeho spustenie.
- Zdroj overenia: aktuálny zdrojový kód v `App/app/src/main/`

## Súhrn

Projekt je funkčný základ aplikácie, nie hotové MVP. Existuje základná navigácia, kamera, lokálna Room databáza, priečinky, značky a zobrazenie detailu fotografie. Viaceré tlačidlá a obrazovky však ešte neposkytujú správanie požadované v špecifikácii.

## Stav oblastí

| Oblasť | Stav | Skutočný stav |
|---|---|---|
| Zostavenie projektu | Hotové | Debug APK sa zostaví úspešne. |
| Kamera | Čiastočne hotové | CameraX vytvorí fotografiu do cache a zobrazí náhľad. |
| Opakované fotografovanie | Čiastočne hotové | Náhľad umožňuje návrat ku kamere, ale tok nemá úplné chybové stavy. |
| Uloženie fotografie | Čiastočne hotové | Súbor sa kopíruje do interného úložiska a záznam fotografie aj väzby tagov sa ukladajú v Room transakcii. Pri zlyhaní zápisu sa dočasný súbor odstráni; rozmery súboru sa stále ukladajú ako `0`. UI zobrazuje stav úspechu alebo chyby. |
| Priečinky | Čiastočne hotové | Vytvorenie, premenovanie a rekurzívne mazanie existujú; UI zobrazuje priečinky ako karty v mriežke, naviguje po vnorených úrovniach, zobrazuje cestu a na každej úrovni ukazuje iba priame fotografie. Compose UI test pokrýva vytvorenie priečinka, otvorenie a návrat na rodičovskú úroveň; jeho spustenie ešte vyžaduje Android zariadenie alebo emulátor. |
| Značky | Čiastočne hotové | Vytvorenie, premenovanie a mazanie s potvrdením existuje; obrazovka obsahuje vyhľadávanie tagov a hlavná obrazovka filtruje fotografie v režime ANY/ALL. Databázová kontrola zabraňuje duplicitným normalizovaným názvom. |
| Galéria | Čiastočne hotové | Fotografie sa zobrazujú v štvorcovej mriežke s orezaným náhľadom a možno otvoriť detail. Triedenie, výber a úplná galéria chýbajú. |
| Detail fotografie | Čiastočne hotové | Zobrazí súbor, čas, veľkosť v MB, GPS súradnice, mesto a značky; mazanie čaká na výsledok repository operácie a pri chybe zostane na detaile, ale export a úpravy metadát stále chýbajú. |
| Export | Čiastočne hotové | Detail fotografie aj režim výberu v galérii zdieľajú jednu alebo viac fotografií cez Android Sharesheet pomocou obmedzených `FileProvider` URI; originály zostávajú v internom úložisku. Výber fotografií je zatiaľ dostupný iba v aktuálnom priečinku. |
| GPS súradnice | Čiastočne hotové | Kamera žiada o presnú alebo približnú polohu, používa aktuálnu alebo poslednú známu polohu, umožňuje opakovať získanie polohy pred uložením a ukladá `latitude`/`longitude` pri fotografii. Chýba ešte testovanie odmietnutia oprávnenia na zariadení. |
| Mesto a krajina | Čiastočne hotové | Mesto sa zisťuje z GPS cez Android `Geocoder` a zobrazuje sa pri náhľade aj v detaile fotografie. Krajina, manuálne zadanie a opakované spracovanie po zlyhaní ešte chýbajú. |
| Geografické miesta | Čiastočne hotové | Kamera počas náhľadu ponúkne názov miesta z Android `Geocoder` ako nepotvrdený návrh. Ak sa vhodná pamiatka nenájde, zobrazí sa informácia a tlačidlo `+` na manuálne pridanie vlastného miesta ako tagu. Plnohodnotný POI provider a perzistentný `Place` model ešte chýbajú. |
| Spracovanie po obnovení siete | Nehotové | `LocationResolutionJob`, WorkManager a opakovanie geokódovania neexistujú. |
| Mapa cestovania | Nehotové | Neexistuje obrazovka mapy ani zoskupenie `Krajina → Mesto → Miesto → Fotografie`. |
| Nastavenia | Nehotové | DataStore je v závislostiach, ale obrazovka a uložené nastavenia nie sú implementované. |
| Lokalizácia | Nehotové | Používateľské texty v obrazovkách sú prevažne v angličtine, hoci dokumentácia požaduje slovenčinu. |

## Zistené technické problémy

### Mazanie fotografie vyžaduje ďalšie integračné testy

Základný tok mazania teraz najprv dočasne presunie súbor, v transakcii odstráni databázové väzby a záznam a následne odstráni dočasný súbor. Tento tok je pokrytý repository testom. Chýbajú však testy zlyhania súborového systému a správanie pri zlyhaní posledného odstránenia dočasného súboru treba ešte overiť.

### Mazanie priečinka vyžaduje ďalšie integračné testy

Repository teraz prechádza strom vnorených priečinkov, maže súvisiace fotografie s ich súbormi a následne maže priečinky od najnižšej úrovne. Základný rekurzívny tok je pokrytý repository testom; chýbajú testy pri zlyhaní uprostred operácie.

### Migrácia databázy

Databáza je vo verzii 2 a obsahuje migráciu pre jedinečný index `tags.normalizedName`; deštruktívny fallback bol odstránený. Ďalšie zmeny dátového modelu musia mať explicitné migrácie.

### Značky majú databázovú ochranu proti duplicite

`normalizedName` má jedinečný databázový index; kontrola v repository zostáva ako používateľsky prívetivá prevencia pred databázovou chybou.

### Stav UI nie je úplný

Uloženie a odstránenie fotografie teraz vystavujú stav `Loading/Success/Error` a obrazovky neodchádzajú pri neúspechu. Ostatné operácie vo ViewModel ešte nemajú jednotný výsledkový stav.

## Poradie ďalšej implementácie

1. Doplniť testy zlyhania súborového systému pri mazaní.
2. Spustiť Compose UI test hierarchie na Android emulátore a doplniť test mazania/premenovania.
3. Dokončiť automatizované testy správy značiek a vyhľadávania AND/OR.
4. Pridať získanie GPS súradníc pri fotografovaní a bezpečné spracovanie oprávnenia.
5. Pridať manuálnu lokáciu a stav `Lokácia neuvedená`.
6. Nahradiť heuristiku Android `Geocoder` skutočným POI providerom a pridať perzistentný `Place` model.
7. Pridať opakované spracovanie lokácie po obnovení siete.
8. Spustiť nový UI test odporúčania tagu a UI test exportu viacerých fotografií na Android emulátore, potom lokalizáciu a testy.
9. Implementovať mapu cestovania až po stabilizácii lokalizačných dát.

## Pravidlá aktualizácie

- Dokument aktualizovať po každej významnej zmene implementácie.
- Stav `Hotové` používať iba vtedy, keď je funkcia overiteľná v kóde a podľa možnosti aj testom.
- Požiadavky, ktoré ešte nie sú implementované, nepresúvať do tohto dokumentu ako hotové len preto, že sú popísané v `SPEC.md`.
- Pri každej zmene dátového modelu aktualizovať aj [DESIGN.md](./DESIGN.md) a [CODE_STRUCTURE.md](./CODE_STRUCTURE.md), ak sa zmení štruktúra projektu.
