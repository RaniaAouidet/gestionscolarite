# 📘 Rapport de Projet — GestionScolarite
## Système de Gestion Universitaire — ENET'Com Sfax (GT)

---

## 1. Présentation du Projet

**GestionScolarite** est une application console Java avancée conçue pour le département **Génie des Télécommunications (GT)** de l'ENET'Com Sfax. Elle gère les étudiants, professeurs, personnel administratif, le programme d'études, les notes et les absences.

**Contrainte technique :** Aucune Collection Java (ArrayList, HashMap, etc.) n'est utilisée. Toute la gestion de données repose sur des **tableaux statiques** avec redimensionnement manuel (×2).

---

## 2. Architecture du Projet

### 2.1 Structure des Packages — 17 fichiers

```mermaid
graph TD
    A["gestionscolarite/"] --> B["model/ (9 fichiers)"]
    A --> C["service/ (6 fichiers)"]
    A --> D["util/ (2 fichiers)"]
    A --> E["GestionScolarite.java"]

    B --> B1["Affichable.java"]
    B --> B2["Personne.java"]
    B --> B3["Etudiant.java"]
    B --> B4["Professeur.java"]
    B --> B5["PersonnelAdministratif.java"]
    B --> B6["Matiere.java"]
    B --> B7["MatiereDefinition.java"]
    B --> B8["Programme.java"]
    B --> B9["Groupe.java"]

    C --> C1["AnnuaireService.java"]
    C --> C2["EtudiantService.java"]
    C --> C3["ProfesseurService.java"]
    C --> C4["AdminService.java"]
    C --> C5["ProgrammeService.java"]
    C --> C6["FichierService.java"]

    D --> D1["Constantes.java"]
    D --> D2["ConsoleUtil.java"]

    style A fill:#1a1a2e,stroke:#e94560,color:#fff
    style B fill:#16213e,stroke:#0f3460,color:#fff
    style C fill:#16213e,stroke:#0f3460,color:#fff
    style D fill:#16213e,stroke:#0f3460,color:#fff
    style E fill:#e94560,stroke:#e94560,color:#fff
```

| Couche | Rôle | Fichiers |
|--------|------|----------|
| **model/** | Classes de données (POJOs) avec encapsulation | 9 |
| **service/** | Logique métier (CRUD, calculs, fichiers, programme) | 6 |
| **util/** | Utilitaires (saisie, constantes, mentions) | 2 |
| **racine** | Point d'entrée + menu organisé par sections | 1 |

---

## 3. Diagramme de Classes UML

```mermaid
classDiagram
    class Affichable {
        <<interface>>
        +afficherDetails() void
    }

    class Personne {
        <<abstract>>
        -int id
        -String nom
        -String prenom
        +getId() int
        +getNom() String
        +getPrenom() String
        +setNom(String) void
        +setPrenom(String) void
        +decrireRole()* String
        +afficherDetails() void
    }

    class Etudiant {
        -Matiere[] matieres
        -int nbMatieres
        +ajouterMatiere(Matiere) void
        +getMoyenneGenerale() double
        +getMention() String
        +estAdmis() boolean
        +getNbMatieresEliminees() int
        +afficherMatieres() void
        +afficherMoyennesParUE() void
        +getMatiereByNom(String) Matiere
    }

    class Professeur {
        -String departement
        -String specialite
        +getDepartement() String
        +getSpecialite() String
        +decrireRole() String
    }

    class PersonnelAdministratif {
        -String poste
        -String bureau
        +getPoste() String
        +getBureau() String
        +decrireRole() String
    }

    class MatiereDefinition {
        -String nom
        -String nomUE
        -double coefficient
        -Professeur enseignant
        +afficher() void
    }

    class Matiere {
        -String nom
        -String nomUE
        -double coefficient
        -double noteDS
        -double noteExamen
        -int nbAbsences
        -Professeur enseignant
        +Matiere(MatiereDefinition)
        +estElimine() boolean
        +getMoyenneMatiere() double
    }

    class Programme {
        -String nomProgramme
        -MatiereDefinition[] matieres
        -int nbMatieres
        +ajouterMatiere(MatiereDefinition) void
        +supprimerMatiere(int) void
        +afficher() void
    }

    class Groupe {
        -String nomGroupe
        -Etudiant[] etudiants
        -int nbEtudiants
        +ajouterEtudiant(Etudiant) void
        +supprimerEtudiant(int) void
        +trouverIndexEtudiant(int) int
    }

    Affichable <|.. Personne : implements
    Personne <|-- Etudiant : extends
    Personne <|-- Professeur : extends
    Personne <|-- PersonnelAdministratif : extends
    Etudiant "1" *-- "0..*" Matiere : Composition
    Groupe "1" *-- "0..*" Etudiant : Composition
    Programme "1" *-- "0..*" MatiereDefinition : Composition
    Matiere ..> MatiereDefinition : "créé à partir de"
    Matiere "0..*" --> "1" Professeur : Association
    MatiereDefinition "0..*" --> "1" Professeur : Association
```

---

## 4. Concepts POO Démontrés

| Concept | Où dans le code | Explication |
|---------|----------------|-------------|
| **Interface** | `Affichable` | Contrat : toute classe l'implémentant doit définir `afficherDetails()` |
| **Classe Abstraite** | `Personne` | Attributs communs (id, nom, prenom) + méthode abstraite `decrireRole()` |
| **Héritage** | `Etudiant`, `Professeur`, `PersonnelAdministratif` | Tous héritent de `Personne` et implémentent `decrireRole()` différemment |
| **Polymorphisme** | `AnnuaireService.rechercher()` | Un tableau `Personne[]` contient des types différents ; `afficherDetails()` s'adapte |
| **Encapsulation** | Tous les modèles | Champs `private` avec getters/setters |
| **Composition** | `Groupe` ↔ `Etudiant[]`, `Etudiant` ↔ `Matiere[]`, `Programme` ↔ `MatiereDefinition[]` | L'objet contenu n'existe pas sans le conteneur |
| **Association** | `Matiere` → `Professeur` | Une matière référence un professeur qui existe indépendamment |
| **Surcharge** | `Matiere` (2 constructeurs) | Constructeur complet et constructeur depuis `MatiereDefinition` |
| **instanceof** | `AnnuaireService.getTypePersonne()` | Identifie le type réel (Etudiant/Professeur/Admin) à l'exécution |

### Flux du Polymorphisme

```mermaid
sequenceDiagram
    participant U as Utilisateur
    participant G as GestionScolarite
    participant A as AnnuaireService
    participant P as Personne[]

    U->>G: Option 5 : Recherche "Gar"
    G->>A: rechercher("Gar")
    A->>P: Parcourir annuaireGlobal[]
    Note over P: Recherche PARTIELLE<br/>avec String.contains()
    P-->>A: Retourne Professeur "Gargouri"
    A-->>G: Personne[] resultats
    G->>G: [Professeur] resultats[i].afficherDetails()
    Note over G: Polymorphisme :<br/>appelle Professeur.decrireRole()
    G-->>U: "[Professeur] [101] GARGOURI Hassan - Professeur(e) en Java"
```

---

## 5. Règles Métier

### 5.1 Calcul des Moyennes

```
Moyenne Matière = (Note DS × 0.3) + (Note Examen × 0.7)

Moyenne UE = Σ(Moyenne_Matière_i × Coeff_i) / Σ(Coeff_i)   pour une même UE

Moyenne Générale = Σ(Moyenne_Matière_i × Coeff_i) / Σ(Coeff_i)   toutes matières
```

### 5.2 Système de Mentions

| Moyenne | Mention | Décision |
|---------|---------|----------|
| ≥ 16.0 | Très Bien | ADMIS(E) |
| ≥ 14.0 | Bien | ADMIS(E) |
| ≥ 12.0 | Assez Bien | ADMIS(E) |
| ≥ 10.0 | Passable | ADMIS(E) |
| < 10.0 | — | AJOURNÉ(E) |

### 5.3 Système d'Élimination

```mermaid
flowchart TD
    A["Vérification des absences"] --> B{"nbAbsences > 3 ?"}
    B -->|Oui| C["estElimine() = true"]
    C --> D["Moyenne Matière = 0.00"]
    D --> E["Statut : ELIMINE"]
    B -->|Non| F["Calcul normal"]
    F --> G["Moyenne = DS×0.3 + Exam×0.7"]
    G --> H["Statut : OK"]

    style C fill:#e94560,color:#fff
    style E fill:#e94560,color:#fff
    style H fill:#2ecc71,color:#fff
```

---

## 6. Le Système de Programme d'Études

### Le Problème Résolu

Sans le programme, ajouter un étudiant nécessitait **7 saisies par matière** (nom, UE, coefficient, DS, examen, absences, prof). Pour 6 matières = **42 saisies**, avec des données répétées à chaque étudiant.

### La Solution

```mermaid
flowchart LR
    subgraph Avant["Avant (Mode Manuel)"]
        A1["Nom matière"] --> A2["UE"]
        A2 --> A3["Coefficient"]
        A3 --> A4["Note DS"]
        A4 --> A5["Note Examen"]
        A5 --> A6["Absences"]
        A6 --> A7["ID Prof"]
    end

    subgraph Apres["Après (Via Programme)"]
        B1["Note DS"]
        B1 --> B2["Note Examen"]
        B2 --> B3["Absences"]
    end

    style Avant fill:#e94560,color:#fff
    style Apres fill:#2ecc71,color:#fff
```

| | Mode Manuel (Option 1) | Via Programme (Option 2) |
|---|---|---|
| Saisies par matière | 7 | 3 |
| Pour 6 matières | 42 saisies | 12 saisies |
| Risque de fautes | Élevé | Zéro |
| Cohérence des données | Pas garantie | Garantie |

---

## 7. Architecture des Services

```mermaid
flowchart TB
    subgraph Main["GestionScolarite (Menu Principal)"]
        M[traiterChoix]
    end

    subgraph Services["Couche Service"]
        ES[EtudiantService]
        PS[ProfesseurService]
        AS[AdminService]
        PGS[ProgrammeService]
        FS[FichierService]
        AN[AnnuaireService]
    end

    subgraph Models["Couche Modèle"]
        GR[Groupe]
        ET[Etudiant]
        MA[Matiere]
        MD[MatiereDefinition]
        PR[Programme]
        PRF[Professeur]
        PA[PersonnelAdministratif]
    end

    M --> ES & PS & AS & PGS & FS & AN

    ES --> GR & AN & PS
    PGS --> PR & ES
    GR --> ET
    ET --> MA
    MA --> PRF
    PR --> MD
    MD --> PRF
    PS --> PRF
    AS --> PA
    FS --> ES & PS & AS & AN & PGS

    style Main fill:#e94560,stroke:#e94560,color:#fff
    style Services fill:#16213e,stroke:#0f3460,color:#fff
    style Models fill:#1a1a2e,stroke:#533483,color:#fff
```

---

## 8. Persistance des Données

### Format du fichier `enetcom_complet.txt` (nouveau format avec sections labellisées)

```
# Sauvegarde ENET'Com - Sat Apr 26 2026
PROGRAMME:6
Java;Informatique;3.0;101
Reseaux;Informatique;2.0;101
Signal;Telecommunications;3.0;102
Electronique;Telecommunications;2.0;102
Analyse;Mathematiques;2.0;103
Algebre;Mathematiques;2.0;103
PROFS:3
101;Gargouri;Hassan;Informatique;Java
102;Kammoun;Sami;Telecommunications;Signal
103;Belaid;Nadia;Mathematiques;Analyse
ADMINS:2
1;Chaari;Lotfi;Directeur;Direction 1
2;Bouaziz;Sonia;Secretaire Generale;Bureau SG
ETUDIANTS:6
2001;Trabelsi;Youssef;6;6
Java;Informatique;3.0;14.0;16.0;0;101
...
```

> Le chargement est **rétrocompatible** avec l'ancien format (sans préfixes de section).

---

## 9. Statistiques Avancées

L'option 7 (Statistiques) calcule :

| Indicateur | Formule |
|-----------|---------|
| **Moyenne du groupe** | Σ(moyennes) / N |
| **Médiane** | Valeur du milieu après tri |
| **Écart-type** | √(Σ(moy_i - moy_groupe)² / N) |
| **Meilleur / Pire** | Identifiés par nom |
| **Taux de réussite** | Admis / Total × 100% |
| **Moyennes par UE** | Moyenne du groupe pour chaque UE |

---

## 10. Liste Complète des Fonctionnalités

| Option | Fonctionnalité | Service |
|--------|---------------|---------|
| 1 | Ajouter un étudiant (saisie manuelle complète) | EtudiantService |
| 2 | Inscrire un étudiant via le programme (saisie rapide) | EtudiantService + ProgrammeService |
| 3 | Ajouter un professeur (avec validation ID unique) | ProfesseurService |
| 4 | Ajouter un personnel administratif | AdminService |
| 5 | Recherche globale partielle (polymorphisme + type) | AnnuaireService |
| 6 | Bulletins (individuel ou tous, mentions, éliminations) | EtudiantService |
| 7 | Statistiques (écart-type, médiane, par UE, min/max) | EtudiantService |
| 8 | Classement trié (mention + décision ADMIS/AJOURNÉ) | EtudiantService |
| 9 | Modifier étudiant (nom/prénom ou notes/absences) | EtudiantService |
| 10 | Ajouter une matière à un étudiant existant | EtudiantService |
| 11 | Supprimer (étudiant / professeur / admin) | Sous-menu → Services |
| 12 | Configurer le programme d'études (ajouter/supprimer matières) | ProgrammeService |
| 13 | Saisie des notes par matière (mode feuille de notes) | ProgrammeService |
| 14 | Sauvegarder les données (avec timestamp + confirmation) | FichierService |
| 15 | Charger les données (rétrocompatible) | FichierService |
| 16 | Générer l'environnement de test complet | GestionScolarite |

---

## 11. 📖 Manuel d'Utilisation

### 11.1 Comment Lancer l'Application

```bash
# Depuis le dossier "rania java" :
javac gestionscolarite\util\*.java gestionscolarite\model\*.java gestionscolarite\service\*.java gestionscolarite\GestionScolarite.java
java gestionscolarite.GestionScolarite
```

Ou simplement ouvrir le projet dans **VS Code** et cliquer sur **Run**.

### 11.2 Étapes Recommandées pour une Première Utilisation

```mermaid
flowchart TD
    S1["1. Lancer le programme"] --> S2["2. Option 16 : Générer les données de test"]
    S2 --> S3["3. Option 12 : Voir le programme d'études"]
    S3 --> S4["4. Option 8 : Voir le classement"]
    S4 --> S5["5. Option 6 : Voir les bulletins"]
    S5 --> S6["6. Option 7 : Voir les statistiques"]
    S6 --> S7["7. Option 5 : Tester la recherche"]
    S7 --> S8["8. Option 14 : Sauvegarder"]
    S8 --> S9["9. Option 0 : Quitter"]

    style S1 fill:#2ecc71,color:#fff
    style S2 fill:#e94560,color:#fff
    style S9 fill:#0f3460,color:#fff
```

> **Conseil :** Commencez TOUJOURS par l'option 16 pour avoir des données de démo.

### 11.3 Guide Pas à Pas : Ajouter vos Propres Données

#### Étape 1 — Ajouter les Professeurs (Option 3)
Avant tout, ajoutez les professeurs car ils seront référencés par les matières.
```
Option 3 → ID: 201 → Nom: Khelifi → Prenom: Mohamed → Departement: Informatique → Specialite: Bases de donnees
```

#### Étape 2 — Configurer le Programme (Option 12)
Définissez les matières de votre année/filière une seule fois.
```
Option 12 → 1 (Ajouter) → Nom: BDD → UE: Informatique → Coefficient: 3 → ID Prof: 201
```
Répétez pour chaque matière. Ensuite tapez `0` pour revenir.

#### Étape 3 — Inscrire les Étudiants (Option 2)
Chaque étudiant est automatiquement inscrit aux matières du programme.
```
Option 2 → ID: 3001 → Nom: Ben Salem → Prenom: Ali
→ Le programme s'affiche automatiquement
→ Pour chaque matière : Note DS, Note Examen, Absences (seulement 3 saisies !)
```

#### Étape 4 — Consulter les Résultats
- **Option 6** : Bulletins avec mentions et avertissements d'élimination
- **Option 7** : Statistiques complètes (moyenne, médiane, écart-type, par UE)
- **Option 8** : Classement avec mention et décision ADMIS/AJOURNÉ

#### Étape 5 — Sauvegarder (Option 14)
Sauvegardez vos données pour les retrouver la prochaine fois (Option 15 pour charger).

### 11.4 Mode Feuille de Notes (Option 13)

Ce mode permet à un professeur d'entrer les notes d'**une matière pour tous les étudiants** en une seule fois :

```
Option 13 → Le programme s'affiche
→ Choisir : "Java"
→ [2001] Trabelsi Youssef : DS = 14, Examen = 16, Abs = 0
→ [2002] Khemiri Fatma : DS = 18, Examen = 19, Abs = 1
→ [2003] Mansouri Ahmed : DS = 13, Examen = 15, Abs = 0
→ ... (pour tous les étudiants)
```

### 11.5 Raccourcis et Conseils

| Situation | Conseil |
|-----------|---------|
| Premier lancement | Utilisez l'**Option 16** pour générer des données de test |
| Ajout rapide d'étudiants | Configurez le programme (Option 12) puis utilisez l'**Option 2** |
| Modifier des notes | **Option 9** → choisir "2" pour modifier les notes d'une matière |
| Rechercher quelqu'un | **Option 5** — tapez juste les premières lettres (ex: "Tra" trouve "Trabelsi") |
| Avant de quitter | **Option 14** pour sauvegarder vos données ! |
| Après redémarrage | **Option 15** pour charger les données sauvegardées |

### 11.6 Messages d'Erreur Courants

| Message | Cause | Solution |
|---------|-------|----------|
| `Cet ID existe deja` | Vous avez utilisé un ID déjà attribué | Choisissez un autre ID |
| `Le programme n'est pas configure` | Vous essayez l'Option 2 sans programme | Utilisez l'Option 12 d'abord, ou l'Option 1 (mode manuel) |
| `Etudiant introuvable` | L'ID saisi ne correspond à aucun étudiant | Vérifiez l'ID avec l'Option 5 (recherche) |
| `Ce champ ne peut pas etre vide` | Vous avez appuyé sur Entrée sans rien écrire | Tapez au moins un caractère |
| `Fichier introuvable` | Aucune sauvegarde existante | Sauvegardez d'abord (Option 14) |

---

## 12. Ce que l'Application Peut Faire — Résumé

###  Gestion Complète
- Ajouter, modifier, supprimer des **étudiants, professeurs, et administratifs**
- Gérer un **programme d'études** (curriculum) avec matières, UEs et coefficients
- Deux modes d'ajout : **manuel** (flexible) et **via programme** (rapide)

###  Calculs Académiques
- Moyennes par matière (30% DS + 70% Examen)
- Moyennes par UE et moyenne générale pondérée
- **Mentions** automatiques (Très Bien, Bien, Assez Bien, Passable)
- Décision **ADMIS / AJOURNÉ**
- Détection d'**élimination** pour absences excessives (> 3)

###  Statistiques Avancées
- Moyenne, médiane, écart-type du groupe
- Identification du meilleur et du pire étudiant
- Taux de réussite et statistiques par UE
- Classement trié par moyenne décroissante

###  Recherche Intelligente
- Recherche **partielle** (taper "Tra" trouve "Trabelsi")
- Recherche **polymorphe** dans tout l'annuaire (étudiants + profs + admins)
- Affichage du **type** de personne trouvée

###  Persistance
- Sauvegarde/chargement dans un fichier texte
- **Timestamp** dans le fichier de sauvegarde
- **Confirmation** avant écrasement
- Gestion des fichiers corrompus
- Rétrocompatibilité avec les anciens formats

###  Robustesse
- Validation de tous les inputs (entiers, doubles bornés, texte non vide)
- IDs uniques vérifiés dans l'annuaire global
- Confirmation pour les actions destructives (suppression)
- Protection contre la génération de données test en double

---

## 13. Conclusion

Ce projet démontre une maîtrise complète des concepts de la Programmation Orientée Objet en Java :

-  **Interface** et **Classe Abstraite** pour le contrat et l'héritage
-  **Polymorphisme** via l'annuaire global `Personne[]`
-  **Composition** et **Association** entre les objets
-  **Encapsulation** avec champs privés et accesseurs
-  **Surcharge de constructeurs** (`Matiere` depuis `MatiereDefinition`)
-  **instanceof** pour l'identification de type à l'exécution
-  **Gestion manuelle de la mémoire** (tableaux dynamiques sans Collections)
-  **Architecture en couches** (Model / Service / Util)
-  **Persistance des données** via File I/O avec format structuré
-  **Système de Programme** pour une saisie efficace et cohérente

