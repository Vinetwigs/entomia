# Entomia: la wiki

Mod ambientale per Minecraft 1.21.1 (NeoForge) che inserisce gli insetti nell'ecosistema.
Principio: ogni comportamento reale diventa una meccanica, semplificata per il gioco.

## Afidi

Non sono entità: vivono sulle colture (grano, carote, patate, barbabietole) e si riconoscono dai puntini verdi.

**Quando compaiono.** Solo su colture immature, quando almeno 4 delle 8 piante vicine sono uguali (monocoltura) e non ci sono fiori entro 4 blocchi. La probabilità è `aphidChance` nel file `config/entomia-common.toml` (predefinita 0,03 a ogni random tick).

**Conseguenze**
- la pianta cresce 4 volte più lentamente;
- può **regredire** di uno stadio;
- l'infestazione passa alle colture accanto, se senza fiori;
- al raccolto si ottiene circa metà del bottino.

**Come difendersi**
- piantare fiori vicino al campo (prevenzione);
- alternare colture diverse (prevenzione);
- liberare coccinelle (cura);
- raccogliere o togliere le piante colpite.

## Coccinella

**Dove.** Pianure, pianure di girasoli, prati, foreste e foreste fiorite, su erba e con luce.

**Comportamento**
- vola per spostarsi (apre le elitre e batte le ali) e si posa quando è ferma;
- cerca le colture con afidi entro 8 blocchi e li mangia;
- senza prede si avvicina ai fiori;
- fugge dai ragni.

**Riproduzione.** Dopo 4 pasti nasce una nuova coccinella, se ce ne sono meno di 6 entro 16 blocchi.

**Predatori**
- **Ragni** (anche delle caverne): la cacciano.
- **Rane:** la catturano con la lingua.
- Galline e pappagalli non la toccano: in natura i colori vivaci avvisano gli uccelli che ha un sapore cattivo.

**Coccinella in bottiglia.** Clic con una bottiglia di vetro per catturarla; clic su un blocco per liberarla (torna la bottiglia). Una coccinella liberata così non sparisce quando ti allontani.

**Forma gialla.** Circa 3 coccinelle su 100 sono gialle (25 su 100 i figli di una gialla). Restano gialle anche in bottiglia.

## Farfalle

Le adulte volano tra fiori e colture, impollinando: una visita a una coltura immatura può farla crescere di uno stadio. Dopo 3 visite depongono un bruco sulla pianta ospite, se è entro 4 blocchi e la zona non è affollata.

| Specie | Biomi principali | Pianta ospite |
|---|---|---|
| Cavolaia | pianure, foreste, paludi, fiumi | barbabietole |
| Macaone | pianure, prati, savane | carote |
| Vanessa io | foreste, taighe | felci |
| Monarca | girasoli, savane, foreste fiorite | dente di leone, girasole |
| Morfo blu | giungle | liane, foglie della giungla |
| Aurora | foreste fiorite, prati, betulle | allium |
| Apollo | prati, ciliegi, alture | tappeto di muschio |
| Antiopa | taighe e betulle | foglie di betulla |

**Ciclo vitale.** Bruco (2 minuti) → crisalide (2 minuti) → farfalla della stessa specie.

**Danno.** I bruchi rosicchiano la pianta ospite: su carote e barbabietole possono farla regredire.

**Predatori.** Le galline beccano bruchi e crisalidi; le rane mangiano bruchi e farfalle.

## Lombrico

Si trova **zappando** terra o erba: 5% di base, 20% con acqua vicina, 35% sotto la pioggia.

- **Compostiera:** quasi sempre aggiunge un livello (85%).
- **Esca:** tienilo nell'altra mano mentre peschi. Quando prendi un pesce se ne consuma uno, e nel 50% dei casi ottieni un secondo pesce.
- **Galline:** è il loro cibo, si possono allevare con i lombrichi.

## Letame e scarabeo stercorario

**Letame.** Mucche, pecore, maiali e cavalli ogni tanto lo lasciano sull'erba (in media ogni 5 minuti, `dungInterval` nel config; non succede con `mobGriefing` disattivato). Al massimo 4 mucchietti nella stessa zona; col tempo scompaiono. Si raccoglie e si composta.

**Scarabeo.** Arriva attirato dall'odore (o con l'uovo generatore). Stacca una pallina, la fa rotolare via e la interra: le colture entro 2 blocchi dal punto possono crescere di uno stadio.

**Predatori:** le rane.

**Come sfruttarlo:** tieni il pascolo accanto al campo.

## Falena

Vola di notte sui prati e nei boschi ed è **attratta dalle luci** forti (torce, lanterne).

**Trappola per falene:** una lanterna con 4 fili intorno. Cattura fino a 4 falene; clic a mano vuota per raccoglierle.

La falena raccolta è cibo per le galline, esca da pesca (come il lombrico) e materiale da compost.

## Lucciola

Compare di notte **vicino all'acqua e lontano dalle luci artificiali**: se la vedi, quel posto è sano. Lampeggia e di giorno sparisce.

Clic con una bottiglia di vetro: ottieni la **lucciola in bottiglia**, una piccola lampada da appoggiare (luce 10).

## Grillo

Vive sui prati e **canta di notte**, più in fretta nei biomi caldi. **Tace circa 2 minuti prima della pioggia**: se i grilli smettono all'improvviso, sta per piovere.

## Cicala

Sta aggrappata ai **tronchi** e frinisce nei giorni asciutti. Se ti avvicini a meno di 4 blocchi, smette.

## Avanzamenti

Sono nella scheda **Entomia**.

| Avanzamento | Come si ottiene |
|---|---|
| Ospiti indesiderati | Raccogli una coltura infestata dagli afidi |
| Rimedio naturale | Cattura una coccinella in una bottiglia |
| Rarità dorata | Cattura una coccinella gialla |
| Ali sul prato | Avvicinati a una farfalla |
| Lepidotterologo | Osserva tutte le otto specie di farfalle |
| Terra viva | Trova un lombrico zappando |
| Non si butta niente | Raccogli il letame di un animale al pascolo |
| Luce nella notte | Costruisci una trappola per falene |
| Come falene | Raccogli una falena da una trappola |
| Una luce in bottiglia | Cattura una lucciola, segno di un luogo sano |
| Meglio delle previsioni | Stai vicino ai grilli quando tacciono prima della pioggia |

## Dove e quando compaiono

Gli insetti nascono in superficie, tra 12 e 48 blocchi dal giocatore, a gruppi di 1-3, con un limite proprio per specie. Coccinelle e farfalle di giorno; falene, lucciole (vicino all'acqua) e grilli di notte; cicale di giorno sui tronchi. Lo scarabeo arriva con il letame.

## Il ciclo dell'orto

Campo fitto senza fiori → afidi → raccolto ridotto. Coccinelle e fiori riportano l'equilibrio. Ragni e rane vicino all'orto riducono le coccinelle: conviene illuminare il campo.

## In programma
Larva di coccinella.

I suoni e le loro licenze sono in [CREDITS.md](CREDITS.md).
