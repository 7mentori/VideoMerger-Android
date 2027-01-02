<div align="center">

[繁體中文](../README.md)  ·  [简体中文](README.zh-CN.md)  ·  [English](README.en.md)  ·  [日本語](README.ja.md)  ·  [한국어](README.ko.md)  ·  **Français**  ·  [Español](README.es.md)

<img src="screenshots/video-merger.svg" width="92" alt="Fusion de vidéos · Video Merger">

# Fusion de vidéos · Video Merger

Regroupez les MP4 de votre caméra par jour de tournage ou choisissez des séquences de plusieurs jours, réorganisez-les et coupez les extrémités. Tout se fait hors ligne sur téléphone ou tablette.

[![Dernière version](https://img.shields.io/github/v/release/7mentori/VideoMerger-Android?display_name=tag&style=flat-square&color=165dcc)](https://github.com/7mentori/VideoMerger-Android/releases/latest) [![Téléchargements cumulés](https://img.shields.io/github/downloads/7mentori/VideoMerger-Android/total?style=flat-square&color=087769)](https://github.com/7mentori/VideoMerger-Android/releases)

**[↓ Télécharger l’APK stable · v1.0.6](https://github.com/7mentori/VideoMerger-Android/releases/download/v1.0.6/VideoMerger-v1.0.6.apk)**　 · 　[Notes de version](https://github.com/7mentori/VideoMerger-Android/releases/tag/v1.0.6)　 · 　[Toutes les versions](https://github.com/7mentori/VideoMerger-Android/releases)

Android 12+ · API 31+ · 50.6 MiB

</div>

<p align="center">
  <img src="screenshots/android-en-overview.png" width="250" alt="Analyser le dossier">
  <img src="screenshots/android-en-daily.png" width="250" alt="Choisir les clips">
  <img src="screenshots/android-en-preview.png" width="250" alt="Vérifier l’orientation">
</p>

<p align="center"><strong>Analyser le dossier　→　Choisir les clips　→　Vérifier l’orientation</strong><br><em>Captures de l’interface anglaise sur un émulateur Android 15 avec des paysages de synthèse.</em></p>

[Démarrage rapide](#guide) · [Aperçu et découpage](#edit) · [Règles de nommage](#rules) · [Progression](#progress) · [FAQ](#faq) · [Architecture et compilation](#build) · [Historique complet](#history)

## Installation et langue

1. Sur Android 12 ou version ultérieure, téléchargez **VideoMerger-v1.0.6.apk**. Les archives Source code sont destinées au développement.
2. Ouvrez l’APK. Si Android demande une autorisation, vérifiez la provenance du fichier et autorisez uniquement le navigateur ou le gestionnaire de fichiers utilisé. Vous pouvez retirer cette autorisation après installation.
3. Dans **Settings → Language**, choisissez l’anglais, le chinois traditionnel ou simplifié, le japonais ou la langue du système. Sur un appareil en français, l’interface utilise l’anglais par défaut. Autorisez les notifications pour suivre la progression.

> Installez la mise à jour sans désinstaller la version officielle 1.0.5. La version de test utilise ses propres réglages et autorisations d’accès aux dossiers.

Un seul APK pour téléphones et tablettes, sans choix d’architecture processeur. `arm64-v8a` · `armeabi-v7a` · `x86` · `x86_64`

<details>
<summary>SHA-256 · VideoMerger-v1.0.6.apk</summary>

`463a71f63a42763dfb5e310e2825f59f8a51240a59cded979b53bac613d20f79`

</details>

<a id="guide"></a>

## Démarrage rapide

### Accueil et fusion par jour

Branchez la caméra ou le lecteur de carte. Dans **Overview**, choisissez le **dossier qui contient directement les MP4** et autorisez la lecture. Vérifiez les accès, puis touchez **Scan**. Dépliez une date, choisissez Grid ou List, cochez au moins deux vidéos et touchez **Start merge**. Les dates récentes apparaissent en premier. Inverser ce tri ne change pas l’ordre des clips du jour. Les deux formats de nom ci-dessous sont reconnus.

```text
Movies/Alpine/
├── VID_20261217_083020_001.mp4
├── VID_20261217_093020_00_002.mp4
└── VID_20261218_103020_003.mp4
```

Sélectionnez les deux premiers clips du 17 décembre et touchez **Start merge**. Retrouvez `VideoMerger_2026-12-17.mp4` dans `Movies/VideoMerger/`. Pour inclure la vidéo du 18 dans le même fichier, utilisez Custom.

### Sélection personnalisée

Pour d’autres noms de fichiers, des vidéos de plusieurs jours ou des résolutions autres que la 4K, ouvrez **Custom → Add videos**. Saisissez le nom de sortie sans extension. Maintenez un clip et faites-le glisser pour le déplacer. Vérifiez le récapitulatif et touchez **Start custom merge**.

| Accueil et fusion par jour | Sélection personnalisée |
| :---: | :---: |
| ![Dossier source, droits de lecture et résultats de l’analyse](images/en/overview.png) | ![Quatre vidéos de deux dates différentes dans la liste personnalisée](images/en/custom.png) |

<a id="edit"></a>

## Aperçu et découpage

Touchez une vignette pour lire le clip ou avancer et reculer de cinq secondes. Vérifiez les clips marqués d’un cadre rouge et d’un point d’exclamation. Conservez la correction, restaurez l’orientation d’origine ou faites pivoter de 90° à gauche ou à droite ou de 180°. Validez avec **Apply**.

> Dans le clip 5, le ciel est à droite. Ouvrez la vignette, choisissez **Left 90°** et cochez **Include in merge**. Vérifiez que le ciel est en haut avant de valider.

### Orientation

Daily encadre en rouge les clips verticaux ou portant une rotation. L’aperçu applique la rotation du fichier. Si une vidéo horizontale de mêmes dimensions sans rotation existe le même jour, Daily annule les rotations de 90° ou 270° qui la rendent verticale. Pour une vraie prise verticale, choisissez Original. La rotation de 180° est appliquée une fois. Sans indication, vérifiez visuellement.

Touchez la vignette → ⓘ → Copy details pour comparer les dimensions, les deux valeurs Android et le résultat. Vérifiez le nom et la date avant le partage.

Si les formats sont compatibles et les angles corrigés identiques, la fusion peut être directe. Des angles différents nécessitent un réencodage. La capture montre des vidéos de synthèse sur un émulateur Android 15.

<p align="center">
  <img src="images/en/angle.png" width="410" alt="Orientation">
  <img src="images/en/preview.png" width="410" alt="Lecture et rotation">
</p>

### Balayage et montage sur la bande de vignettes

Dans Daily ou Custom, balayez vers la gauche pour avancer ou la droite pour revenir. L’image suit le doigt et revient en place si le geste est court. Touchez la bande de vignettes ou faites glisser le doigt pour déplacer la tête de lecture jaune. Les poignées blanches délimitent la partie à conserver. Les zones sombres seront coupées. L’icône de restauration réinitialise ce clip.

Le changement de clip conserve les modifications en attente. Apply les valide toutes et Cancel les annule. Le découpage réencode le groupe sans modifier les originaux.

<p align="center">
  <img src="images/en/trim.png" width="690" alt="Balayage et montage sur la bande de vignettes">
</p>

> [!WARNING]
> **Supprimer la vidéo originale** · La corbeille rouge de l’aperçu affiche le nom, la durée initiale et la taille. La confirmation supprime immédiatement le fichier entier de la carte ou de l’appareil. Cette action est irréversible dans l’application. Pour ignorer un clip, décochez-le ou retirez-le de la liste personnalisée. Si nécessaire, sélectionnez à nouveau le dossier ou le fichier pour autoriser l’écriture. La suppression est impossible en lecture seule.

<a id="rules"></a>

## Règles de nommage

Ouvrez **Settings → Filename recognition → Configure and test**. Le mode automatique reconnaît `20261228_114234` et `2026-12-28`, puis complète les dates ou heures manquantes avec les métadonnées. La date de modification est facultative. Les dates non valides ou contradictoires sont signalées.

Ajoutez un modèle et choisissez une vidéo avec l’icône de dossier. Attribuez les champs puis touchez **Generate pattern**, ou saisissez l’exemple suivant. `*` ignore du texte, `?` un caractère et `{N}` désigne un numéro de séquence.

```text
*_{DD}-{MM}-{YYYY}_{HH}-{mm}-{ss}_{N}.mp4
Trip_28-12-2026_11-42-34_003.mp4
```

Enregistrez, activez et classez les modèles par priorité. Le test ne lit que les noms. Appliquez et relancez l’analyse pour regrouper les vidéos sans les renommer. La progression globale inclut la journée en cours et tient compte de la durée ou, à défaut, de la taille ou du nombre de tâches.

<p align="center">
  <img src="images/en/rules.png" width="410" alt="Noms et progression">
  <img src="images/en/settings.png" width="410" alt="Réglages et alertes de fin">
</p>

### Réglages et alertes de fin

Dans **Settings**, activez le thème sombre ou réglez et testez séparément les sons et les vibrations, de 1 à 10 fois. Le son suit le volume multimédia. Les vibrations nécessitent un appareil compatible. Vous pouvez contrôler l’espace libre et vider le cache des vignettes sans supprimer les originaux.

<a id="progress"></a>

## Progression

Dans Daily, toute la zone sous la progression fixe défile. Un repère bleu indique le clip en cours et les vignettes traitées s’assombrissent. Vérifiez le bilan final pour confirmer l’enregistrement.

Les vidéos sont enregistrées dans `Movies/VideoMerger/`. Un numéro évite d’écraser un fichier existant. Une interruption peut laisser un fichier partiel.

<p align="center">
  <img src="images/en/progress.png" width="410" alt="Suivi de la fusion en arrière-plan">
  <img src="images/en/result.png" width="410" alt="Nom et taille du fichier après une fusion par jour">
</p>

[Voir la notification sur Android 15 (chinois traditionnel)](images/zh-TW/notification.png)

<a id="faq"></a>

## FAQ

### Pourquoi manque-t-il une vidéo ?

Daily analyse le premier niveau du dossier. Les fichiers autres que MP4, sans son ou illisibles sont ignorés. Utilisez Custom pour les fichiers MP4 portant un autre nom.

### Pourquoi la fusion est-elle indisponible ?

Les deux modes acceptent aussi les résolutions autres que la 4K. Prévoyez au moins deux vidéos avec audio par sortie. La résolution après rotation et la fréquence d’images doivent correspondre. La fusion directe exige des formats audio et vidéo compatibles.

### Pourquoi réencoder tout le groupe si je coupe un seul clip ?

Le fichier final utilise une seule orientation. Une coupe ou une rotation des images entraîne le réencodage de tous les clips sélectionnés. Vérifiez la compatibilité audio et prévoyez de la place pour les fichiers temporaires.

### Puis-je changer d’application pendant la fusion ?

Une fois la fusion lancée, vous pouvez changer d’application. Autorisez les notifications pour voir le pourcentage global, le nom du fichier et l’étape en cours. Développez la notification pour connaître la raison du réencodage ou touchez-la pour revenir. Gardez la source connectée et évitez de forcer l’arrêt de l’application.

### Que faire si les horodatages reculent ?

Si les horodatages reculent, conservez les originaux. Convertissez les séquences concernées en copies MP4 compatibles avec des horodatages croissants avant de réessayer.

<a id="build"></a>

## Architecture et compilation

L’application Kotlin utilise Jetpack Compose pour l’interface, SAF pour lire les dossiers autorisés et MediaStore pour les exports. MediaExtractor et MediaMuxer copient directement les pistes compatibles. Media3 Transformer réencode les clips en cas de découpage, de rotation manuelle ou d’orientations différentes. Un service de premier plan assure la fusion et les notifications.

Installez JDK 17 ou ultérieur, Android SDK 37 et Gradle. Cette version utilise Gradle 9.7.0. Exécutez ces commandes à la racine du projet. Les APK se trouvent dans `app/build/outputs/apk/`.

Les scripts utilisent la commande Gradle installée. Le dépôt ne contient pas le JAR du Wrapper. L’identifiant de la version Debug se termine par `.debug`.

```sh
gradle :app:testDebugUnitTest :app:assembleDebug
gradle :app:assembleRelease
```

Placez les paramètres de signature dans `~/.gradle/gradle.properties` de votre compte. Ne publiez jamais vos clés ni vos mots de passe.

`RELEASE_STORE_FILE` · `RELEASE_STORE_PASSWORD` · `RELEASE_KEY_ALIAS` · `RELEASE_KEY_PASSWORD`

<a id="history"></a>

## Nouveautés de la version 1.0.6

- Détection des dates et règles de nommage personnalisées
- Correction automatique selon les métadonnées MP4 et rotation manuelle
- Balayage entre les clips et découpage sur la bande de vignettes
- Progression, nom du fichier et raison du réencodage dans la notification

[Historique complet](../CHANGELOG.md) · [Toutes les versions](https://github.com/7mentori/VideoMerger-Android/releases)

## Auteur et licence

Responsable du dépôt · [7mentori](https://github.com/7mentori/VideoMerger-Android)

Le dépôt ne précise ni auteur distinct ni conditions de licence.
