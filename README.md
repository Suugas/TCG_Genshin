# Elemental Cards — un jeu de cartes à collectionner en Java

Un jeu de cartes tactique en **JavaFX**, inspiré du *Genius Invokation TCG* de Genshin Impact.
Deux joueurs s'affrontent avec une équipe de **3 personnages**, un **deck de 30 cartes** et des **dés élémentaires**.
Le premier qui met K.O. toute l'équipe adverse remporte la partie.

---

## Principe du jeu

### Les personnages
Chaque joueur aligne 3 personnages, dont un seul est « en première ligne » à la fois.
Chacun possède des points de vie, une attaque normale, une compétence élémentaire et un ultime
(qui demande de l'énergie). Il est possible de changer de personnage actif en cours de partie.

Personnages disponibles : Diluc, Xingqiu, Bennett, Kaeya, Cyno, Alhaitham, Noelle, Sucrose,
Kamisato Ayaka, Mona et Ganyu.

### Les dés élémentaires
Au début de chaque tour, on lance sa réserve de **8 dés**. Chaque face correspond à un élément
(Pyro, Hydro, Anemo, Électro, Dendro, Cryo, Géo) ou à un dé Omni (joker).
Ces dés servent à payer le coût des attaques, des compétences et des cartes.
Certaines cartes ont un coût « élémentaire au choix » (*Matching*) que l'on peut payer avec n'importe quels dés.

### Les cartes
Le deck contient plusieurs familles de cartes :

| Type | Rôle |
|---|---|
| **Événements** | Effet immédiat, puis la carte est défaussée (piocher, soigner, générer des dés…). Ex. *Strategize* : pioche 2 cartes. |
| **Équipements** | Armes, artefacts et talents attachés à un personnage pour le renforcer. |
| **Soutiens** | Cartes persistantes posées sur le plateau (lieux, compagnons…) avec des effets récurrents. |
| **Invocations** | Entités posées sur le plateau qui infligent des dégâts ou protègent à chaque fin de tour, pendant un nombre d'utilisations limité. |

### Déroulement d'une partie
1. **Pioche initiale** : chaque joueur reçoit 5 cartes et peut en échanger.
2. **Choix du personnage de départ**.
3. **Phase de lancer** : on lance ses dés et on peut en relancer certains.
4. **Phase d'action** : à tour de rôle, chacun joue une action (attaque, compétence, carte, changement de personnage) jusqu'à ce que les deux joueurs passent.
5. **Phase de fin de tour** : les invocations et effets de fin de tour se déclenchent, puis chacun pioche et un nouveau tour commence.

Quand on clique sur une carte de sa main, un petit menu permet de **la jouer**, de **voir ses infos** ou de **la défausser**.
Lorsqu'une carte est jouée, elle s'affiche en grand au centre de l'écran avant que son effet ne s'applique.

---

## Modes de jeu

- **Local** : deux joueurs sur le même écran, face à face (le joueur 1 est en haut, le joueur 2 en bas).
- **Coop / En ligne** : connexion à un serveur via une adresse IP, un port, un pseudo et un numéro de salle.
  Les actions de chaque joueur sont échangées par le réseau.

Depuis le menu principal :
- **Jouer** : choisir le deck de chaque joueur puis lancer une partie (local ou en ligne) ;
- **Personnalisation** : construire et modifier ses decks ;
- **Collection** : parcourir toutes les cartes du jeu.

---

## Lancer le projet

**Prérequis**
- Java 21 ou supérieur (le code utilise notamment `List.getFirst()`)
- JavaFX
- Les ressources du jeu (dossier `resources` : images des cartes, dés, plateau, sons…)
- Pour le mode en ligne : un serveur compatible avec le protocole du jeu

**Point d'entrée** : `fr.cordonnier.tcg.MainLauncher` (qui appelle `App.main`).
Avec un IDE (IntelliJ, Eclipse…), configurez JavaFX dans les options de lancement de la JVM, puis exécutez `MainLauncher`.

---

## Structure du code

```
fr.cordonnier.tcg
├── App.java / MainLauncher.java      Application JavaFX, menus, sélection des decks
├── models
│   ├── Player, Deck, DicePool, Dice  Joueur, deck, réserve de dés
│   ├── cards                         Card, EventCard, EquipementCard, SupportCard, Summons
│   │   └── events / equipements /    Une classe par carte (_3031 = Strategize, etc.)
│   │       supports / summons
│   ├── character                     Personnages, compétences et ultimes
│   ├── effect                        Effets et statuts (gel, bouclier, bonus d'attaque…)
│   ├── jeu                           Logique de partie : Jeu, JeuLocal, JeuCoop, Network
│   └── plateau                       Affichage du plateau : Plateau, PlateauLocal, PlateauCoop
├── loader                            Chargement des cartes et personnages
└── utils                             Animations, particules, annonces, cache d'images, dé 3D
```

### Ajouter une carte
1. Créer une classe `_XXXX` dans le bon sous-dossier (`events`, `equipements`, `supports`, `summons`), en héritant du type de carte correspondant.
2. Définir son identifiant, son nom, sa description et son coût dans le constructeur, puis son effet dans `activation(...)`.
3. L'enregistrer dans `Card.getCard(int id)`.
4. Ajouter l'image `XXXX_Card.jpg` dans les ressources.

---

## Crédits
Projet personnel développé en Java / JavaFX par Cordonnier. Univers et noms de personnages issus de
*Genshin Impact* (© HoYoverse), utilisés ici dans un cadre non commercial.
