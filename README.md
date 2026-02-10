# Gestion Salle Informatique

Un application de gestion de salle informatique développée en Java avec une interface graphique Swing et une base de données SQLite.

## Description

Ce projet permet de gérer une salle informatique avec les fonctionnalités suivantes :
- Gestion des étudiants
- Gestion des posts/ordinateurs
- Interface utilisateur intuitive

## Structure du Projet

```
sallinfo/
├── src/
│   ├── Main.java          # Classe principale
│   ├── Ui.java            # Interface utilisateur Swing
│   ├── DBconnect.java     # Connexion à la base de données
│   ├── Etudiant.java      # Modèle Étudiant
│   ├── EtudiantDAO.java   # Accès aux données Étudiants
│   ├── Post.java          # Modèle Post/Ordinateur
│   └── PostDAO.java       # Accès aux données Posts
├── lib/                   # Dépendances externes
└── db.db                  # Base de données SQLite
```

## Prérequis

- Java 8 ou supérieur
- SQLite JDBC driver (`sqlite-jdbc-X.X.X.jar`)

## Installation

1. Clonez ou téléchargez le projet
2. Assurez-vous que le fichier `sqlite-jdbc-X.X.X.jar` est dans le dossier `lib/`
3. Configurez le classpath dans votre IDE :
   - **IntelliJ** : File → Project Structure → Libraries → + → sélectionnez le `.jar` dans `lib/`

## Utilisation

Pour lancer l'application :

```bash
javac -d out src/*.java
java -cp out:lib/sqlite-jdbc-*.jar Main
```

Ou directement via votre IDE en lançant la classe `Main`.

## Technologies

- **Langage** : Java
- **Interface GUI** : Swing
- **Base de données** : SQLite
- **Pattern** : DAO (Data Access Object)

## Auteur

Développé par Mustapha Ouguimi 

## Licence

Non spécifiée
