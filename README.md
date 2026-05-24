# Sensor Explorer
**Auteur :** Zaynab Bellafrikh (4IIR-G2)  
**Institution :** EMSI - École Marocaine des Sciences de l'Ingénieur

Sensor Explorer est une application Android conçue pour explorer, visualiser et analyser les données provenant des différents capteurs matériels intégrés aux appareils mobiles. L'application offre une interface structurée pour la surveillance en temps réel de l'environnement physique et des mouvements de l'utilisateur.

## Fonctionnalités Principales

### 1. Inventaire du Matériel
L'application répertorie l'intégralité des capteurs disponibles sur l'appareil, incluant les spécifications techniques telles que le modèle, le constructeur, la version, la résolution et la consommation énergétique.

### 2. Visualisation en Temps Réel
Des graphiques dynamiques permettent de suivre l'évolution des données pour les capteurs suivants :
*   Température ambiante (Celsius)
*   Humidité relative (Pourcentage)
*   Capteur de proximité (Centimètres)
*   Champ magnétique (Microtesla)

### 3. Analyse de Mouvement et Orientation
Suivi précis des vecteurs de force et de rotation via :
*   Accéléromètre (Axes X, Y, Z)
*   Capteur de gravité
*   Gyroscope (Vitesse angulaire)

### 4. Modules Spécialisés
*   Boussole Numérique : Calcul de l'azimut et identification des points cardinaux en combinant l'accéléromètre et le magnétomètre.
*   Podomètre : Comptage des pas effectués durant une session à l'aide du capteur matériel dédié.
*   Reconnaissance d'Activité : Algorithme de classification des mouvements permettant de distinguer les états de repos, de marche ou de saut.

## Architecture Technique

Le projet suit une architecture modulaire basée sur des fragments pour une navigation fluide :

*   MainActivity : Point d'entrée principal gérant la navigation et le cycle de vie des composants.
*   Dossier fragments : Contient la logique spécifique à chaque capteur et module d'analyse.
*   Dossier views : Inclut LineChartView, une vue personnalisée optimisée pour le rendu graphique de flux de données haute fréquence.
*   Dossier utils : Regroupe les utilitaires de formatage des données brutes en informations exploitables.

## Configuration Requise

*   Version minimale d'Android : API 21 (Android 5.0)
*   Permissions requises :
    *   ACTIVITY_RECOGNITION : Pour le fonctionnement du podomètre et de la reconnaissance d'activité.
*   Matériel : Les fonctionnalités dépendent de la présence physique des capteurs sur l'appareil. Un mode simulation est intégré pour les capteurs environnementaux absents.

## Installation et Utilisation

1.  Cloner le dépôt sur votre machine locale.
2.  Ouvrir le projet dans Android Studio.
3.  Synchroniser les fichiers Gradle.
4.  Compiler et déployer sur un appareil physique ou un émulateur.
5.  Utiliser le menu latéral pour naviguer entre les différents modules d'exploration.


https://github.com/user-attachments/assets/aa9df10a-08c9-41b8-90ab-4f9cff7f06b7


## Licence

Ce projet est destiné à un usage éducatif et professionnel dans le cadre de l'exploration des capacités matérielles des appareils Android.
