# TriPin — Špecifikácia požiadaviek

## Aktuálne implementované pravidlá perzistencie

- Dočasný záber sa po opakovanom fotografovaní alebo úspešnom uložení odstráni z cache.
- Zápis fotografie a väzieb na značky je transakčný.
- Odstránenie fotografie odstráni jej súbor aj súvisiace lokálne záznamy.
- Odstránenie priečinka spracúva vnorené priečinky a ich fotografické súbory.

## 1. Problém

Používatelia, ktorí často fotografujú, časom vytvoria veľkú zbierku snímok, v ktorej sa konkrétne fotografie ťažko hľadajú. Bežná galéria zvyčajne ponúka iba základné triedenie podľa času a neumožňuje pohodlne vytvárať vlastnú hierarchiu priečinkov, nezávislé značky ani vyhľadávať pomocou viacerých značiek.

TriPin rieši tento problém tým, že používateľovi umožní fotografiu vytvoriť a hneď ju zaradiť do priečinka, označiť značkami a voliteľne uložiť jej súradnice. Mesto a geografické miesto sa môžu doplniť neskôr; fotografie bude možné prehliadať, triediť a vyhľadávať a v rozšírení MVP zobraziť v hierarchii pre mapu cestovania.

## 2. Používatelia a roly

### Používateľ aplikácie

TriPin je osobná aplikácia bez používateľských účtov. V prvej verzii existuje iba jedna rola:

- **Používateľ** — vytvára a spravuje vlastnú lokálnu knižnicu fotografií; môže fotografovať, organizovať snímky v priečinkoch, priraďovať im značky, vyhľadávať, prezerať, exportovať a odstraňovať fotografie a priečinky.

Všetky údaje patria do lokálnej inštalácie aplikácie. Aplikácia neposkytuje administrátorskú rolu ani zdieľanie knižnice.

## 3. Funkčné požiadavky

Číslovanie je zoskupené podľa oblastí. Funkcie označené ako budúce nie sú súčasťou MVP.

### 3.1 Fotografovanie a ukladanie

**3.1.1.** Používateľ môže vytvoriť fotografiu priamo v aplikácii TriPin.

**3.1.2.** Po odfotení môže používateľ zobraziť náhľad fotografie a rozhodnúť sa, či ju potvrdí alebo odfotí znova.

**3.1.3.** Aplikácia uloží fotografiu až po jej potvrdení používateľom.

**3.1.4.** Používateľ môže pri ukladaní vybrať existujúci priečinok, do ktorého sa fotografia zaradí.

**3.1.5.** Ak používateľ začne fotografovať z konkrétneho priečinka, aplikácia tento priečinok predvolene vyberie ako cieľ uloženia.

**3.1.6.** Používateľ môže k fotografii priradiť jednu alebo viac existujúcich značiek.

**3.1.7.** Používateľ môže počas ukladania fotografie vytvoriť novú značku a priradiť ju k snímke.

**3.1.8.** Používateľ môže uložiť fotografiu bez značky.

**3.1.9.** Aplikácia môže po udelení oprávnenia používateľom získať a uložiť súradnice, na ktorých fotografia vznikla. Mesto a geografické miesto sa určujú asynchrónne alebo ručne.

**3.1.10.** Ak používateľ odmietne prístup k polohe alebo sa polohu nepodarí zistiť, aplikácia napriek tomu umožní fotografiu uložiť.

### 3.2 Priečinky

**3.2.1.** Používateľ môže vytvoriť priečinok v koreňovej úrovni knižnice.

**3.2.2.** Používateľ môže vytvoriť vnorený priečinok v existujúcom priečinku.

**3.2.3.** Používateľ môže priečinok premenovať.

**3.2.4.** Používateľ môže presunúť fotografiu do iného priečinka.

**3.2.5.** Používateľ môže odstrániť priečinok; odstránením priečinka sa odstránia aj jeho fotografie a vnorené priečinky.

**3.2.6.** Pred odstránením priečinka aplikácia zobrazí potvrdenie, ktoré upozorní na odstránenie jeho obsahu.

### 3.3 Značky a vyhľadávanie

**3.3.1.** Používateľ môže vytvoriť značku.

**3.3.2.** Používateľ môže premenovať značku.

**3.3.3.** Používateľ môže pridať alebo odobrať jednu či viac značiek na už uloženej fotografii.

**3.3.4.** Používateľ môže vyhľadávať fotografie podľa jednej alebo viacerých značiek.

**3.3.5.** Používateľ môže pri vyhľadávaní viacerých značiek vybrať režim **AND**, v ktorom výsledok obsahuje všetky vybrané značky.

**3.3.6.** Používateľ môže pri vyhľadávaní viacerých značiek vybrať režim **OR**, v ktorom výsledok obsahuje aspoň jednu z vybraných značiek.

**3.3.7.** Značky fungujú nezávisle od priečinkov; presunutie fotografie do iného priečinka nemení jej značky.

### 3.4 Galéria a správa fotografií

**3.4.1.** Používateľ môže prezerať uložené fotografie v galérii aplikácie.

**3.4.2.** Používateľ môže otvoriť fotografiu na celú obrazovku a približovať alebo odďaľovať jej zobrazenie.

**3.4.3.** Používateľ môže triediť fotografie podľa dátumu od najnovších po najstaršie alebo opačne.

**3.4.4.** Používateľ môže zobraziť dostupné informácie o fotografii, napríklad dátum, priečinok, značky, súradnice, mesto a potvrdené miesto.

**3.4.5.** Používateľ môže odstrániť fotografiu po potvrdení tejto akcie.

**3.4.6.** Odstránenie fotografie z TriPin odstráni jej súbor z interného úložiska aplikácie a súvisiace lokálne záznamy.

### 3.5 Export

**3.5.1.** Používateľ môže vybrať a exportovať jednu alebo viac fotografií.

**3.5.2.** Používateľ môže uložiť exportované kópie do umiestnenia, ktoré vyberie prostredníctvom systému Android, alebo ich odovzdať inej aplikácii.

**3.5.3.** Export nemení ani neodstraňuje originálne fotografie uložené v TriPin.

### 3.6 Rozšírenie MVP — výlety a miesta

Nasledujúce požiadavky sú rozšírením MVP. Základné súradnice a ručné miesto nesmú byť blokované ich prípadným odkladom.

**3.6.1.** Používateľ môže vytvoriť výlet a priradiť k nemu vybrané fotografie.

**3.6.2.** Používateľ môže zobraziť zhrnutie výletu s dostupnými fotografiami, dátumami a miestami.

**3.6.3.** Používateľ môže zobraziť dostupné miesta fotografií výletu na mape.

**3.6.4.** Po výbere bodu na mape môže používateľ zobraziť fotografie, ktoré sú s týmto miestom spojené.

**3.6.5.** Aplikácia môže navrhnúť značku podľa dostupného mesta alebo blízkeho bodu záujmu; používateľ musí návrh potvrdiť.

## 4. Obmedzenia

### 4.1 Technické obmedzenia

- Aplikácia je natívna mobilná aplikácia pre platformu Android.
- Projekt používa Kotlin a Jetpack Compose.
- Navigácia je založená na Navigation Compose.
- Architektúra aplikácie má oddeľovať používateľské rozhranie, stav obrazoviek, aplikačnú logiku a prístup k dátam (MVVM a repository pattern).
- Lokálne štruktúrované údaje sa ukladajú pomocou Room/SQLite.
- Originálne fotografie sa ukladajú do interného úložiska aplikácie.
- CameraX sa používa na prístup ku kamere.
- Coil sa používa na načítanie a zobrazovanie fotografií.
- DataStore je určený na používateľské nastavenia.
- Podľa aktuálnej konfigurácie projektu je minimálna podporovaná verzia Androidu API 29 (Android 10), cieľová verzia API 34 a Java/Kotlin bytecode target 17. Verzie SDK sa môžu upraviť pri aktualizácii projektu.

### 4.2 Ochrana súkromia a správanie

- V MVP sa fotografie a ich metadáta spravujú lokálne; cloudová synchronizácia a serverová závislosť nie sú požadované.
- Aplikácia nevyžaduje registráciu ani prihlásenie.
- Prístup k polohe je voliteľný a vyžaduje súhlas používateľa. Odmietnutie nesmie blokovať fotografovanie ani ukladanie.
- Aplikácia nesleduje polohu na pozadí.
- Značky, priečinky a informácie o fotografiách sa pri presune zachovávajú, pokiaľ požiadavka výslovne neurčuje ich odstránenie.
- Zmazanie priečinka je deštruktívna operácia a musí vyžadovať potvrdenie.

### 4.3 Platforma a jazyk

- Cieľovou platformou je Android; aplikácia je navrhnutá primárne pre telefóny.
- Jazyk dokumentácie je slovenčina. Slovenčina je navrhovaný predvolený jazyk používateľského rozhrania; lokalizácia do ďalších jazykov nie je podmienkou MVP.
- Aplikácia musí rešpektovať systémové oprávnenia Androidu pre kameru, súbory a voliteľnú polohu.

## 5. Mimo rozsahu MVP

- Používateľské účty, registrácia a prihlasovanie.
- Cloudové zálohovanie alebo synchronizácia medzi zariadeniami.
- Zdieľaná knižnica, spoločné priečinky a spolupráca viacerých používateľov.
- Automatická AI analýza obsahu fotografie a rozpoznávanie objektov.
- Nepretržité sledovanie GPS alebo zaznamenávanie trasy na pozadí.
- Automaticky vytvorená interaktívna mapa výletu bez potvrdených alebo dostupných lokalizačných údajov.
- Automatické rozpoznávanie objektov vo fotografiách; návrhy miest sú založené iba na geokódovaní a potvrdení používateľom.
- Pokročilá úprava fotografií, napríklad filtre, retuš alebo úprava farieb.
- Export celého priečinka ako samostatná operácia; MVP zahŕňa export jednej alebo viacerých vybraných fotografií.

## 6. Definitívne rozhodnutia pre MVP

Tieto rozhodnutia nahrádzajú pôvodné otvorené otázky. Ak sa zmenia, musí sa aktualizovať tento dokument, dizajn aj backlog.

### 6.1 Poloha fotografie

- Fotografia môže obsahovať voliteľné `latitude` a `longitude` v desatinných stupňoch.
- Súradnice sa uložia okamžite, keď sú dostupné a používateľ udelil oprávnenie. Uloženie fotografie nesmie čakať na internet ani na určenie mesta.
- Aplikácia nesleduje polohu na pozadí. Poloha sa získava iba v súvislosti s vytvorením alebo úpravou fotografie.
- Používateľ môže miesto doplniť alebo opraviť ručne. Ak miesto nechce uviesť, fotografia ostane v stave `Lokácia neuvedená`.

### 6.2 Mesto, krajina a miesto

- Reverse geocoding je asynchrónne doplnenie údajov, nie podmienka uloženia fotografie.
- Základná hierarchia mapy je `Krajina → Mesto → Miesto → Fotografie`. Krajina je voliteľná a môže sa skryť v používateľskom rozhraní.
- Automaticky navrhnuté miesto sa nikdy nepriradí bez potvrdenia používateľom.
- Návrhy najbližších miest sa zobrazia ako voliteľné možnosti s názvom a vzdialenosťou. Používateľ môže vybrať `Iné miesto` alebo `Preskočiť`.
- Potvrdené miesto sa v aktuálnej verzii ukladá ako samostatná lokačná značka (`isLocation = true`), oddelená od bežných používateľských značiek. Súradnice zostávajú uložené priamo pri fotografii; samostatný `Place` model je budúce rozšírenie.
- Ak nie je dostupná sieť, súradnice zostanú uložené a nedokončené určenie mesta alebo miesta sa zaradí do lokálnej čakajúcej práce. Po obnovení siete sa spracovanie môže zopakovať.
- Ak geokódovanie zlyhá opakovane, fotografia zostane použiteľná so súradnicami alebo bez lokácie a používateľ dostane možnosť zadať mesto ručne.
- Centrum skupiny mesta poskytne geokódovací zdroj. Ak nie je dostupné, použije sa priemer súradníc fotografií patriacich do skupiny ako dočasná vizualizácia.

### 6.3 Rozdelenie realizácie

- **MVP základ:** súradnice, voliteľné oprávnenie, manuálne mesto/miesto, stav bez lokácie a lokálne uloženie bez siete.
- **MVP rozšírenie:** automatické určenie mesta, návrhy blízkych miest, čakajúca práca po obnovení siete a mapa s hierarchiou krajina/mesto/miesto.
- Ak externý geokódovací alebo mapový zdroj neumožní stabilnú realizáciu v rovnakom cykle, rozšírenie sa odloží bez zmeny dátového modelu a bez odstránenia uložených súradníc.

### 6.4 Ostatné rozhodnutia

- Rozhranie MVP je predvolene v slovenčine a texty sa pripravujú na budúcu lokalizáciu.
- Pri odstránení značky sa odstránia iba značka a jej väzby; fotografie zostanú zachované.
- Export podporuje jednu alebo viac fotografií; presný limit a formáty sa určia podľa Android Storage Access Framework bez umelého limitu v doménovej logike.
- Výlet môže byť vytvorený z existujúcich fotografií; prázdny výlet nie je podmienkou MVP.
- Pri rovnakej lokalite sa v aktuálnej verzii používa normalizovaný názov lokačnej značky spolu s príznakom `isLocation`; stabilný `placeId` a samostatný `Place` model zostávajú budúcim rozšírením.

## 7. Akceptačné kritériá

Požiadavka sa považuje za hotovú až vtedy, keď:

- je implementovaná v zdrojovom kóde a správanie zodpovedá tejto špecifikácii;
- prechádza relevantnými unit, repository alebo UI testami; ak test vyžaduje fyzické zariadenie, musí byť uvedené, že bol iba skompilovaný;
- zlyhanie oprávnenia, siete, úložiska alebo vstupu nevedie k strate už uložených fotografií ani k poškodeniu databázy;
- používateľ dostane zrozumiteľný stav úspechu, načítavania alebo chyby;
- zmena dátového modelu obsahuje explicitnú Room migráciu a aktualizáciu dokumentácie;
- po dokončení sa aktualizuje `IMPLEMENTATION_STATUS.md` a overí sa `git diff --check`.

## 8. Pravidlá pre agenta

- Pred zmenou prečítať relevantné časti `SPEC.md`, `DESIGN.md`, `CODE_STRUCTURE.md` a `IMPLEMENTATION_STATUS.md`.
- Zachovať existujúce používateľské zmeny a neupravovať nesúvisiace súbory.
- Nepoužívať deštruktívnu migráciu databázy ani mazať používateľské fotografie pri oprave schémy.
- Pri externom zdroji uviesť jeho účel, obmedzenia, atribúciu a správanie bez siete; tajomstvá a API kľúče neukladať do repozitára.
- Po každej významnej zmene spustiť primeranú kontrolu, stručne opísať výsledok a navrhnúť samostatné commit message.
- Ak sa požiadavky v dokumentoch rozchádzajú, za zdroj pravdy považovať tento `SPEC.md` a rozpor opraviť v ostatných dokumentoch.

