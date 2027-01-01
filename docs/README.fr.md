<div align="center">

# Fusion de vidéos · Video Merger

[繁體中文](../README.md)  ·  [简体中文](README.zh-CN.md)  ·  [English](README.en.md)  ·  [日本語](README.ja.md)  ·  [한국어](README.ko.md)  ·  **Français**  ·  [Español](README.es.md)

Regroupez les MP4 de votre carte mémoire par jour de tournage ou composez un montage en choisissant les séquences, leur ordre et leur orientation. Tout se passe sur votre téléphone ou tablette Android, sans modifier les originaux.

**[↓ Télécharger l’APK · v1.0.5](https://github.com/7mentori/VideoMerger-Android/releases/download/v1.0.5/VideoMerger-v1.0.5.apk)**　 · 　[Notes de version et SHA-256](https://github.com/7mentori/VideoMerger-Android/releases/tag/v1.0.5)　 · 　Android 12+

</div>

![Vue Daily avec dates, vignettes et avertissement sur une vidéo verticale](images/en/daily.png)

_Captures réelles de la version 1.0.5 sur un émulateur Android 15. Le guide français illustre l’interface anglaise avec des paysages de synthèse créés pour la démonstration._

## Installation et langue

1. Sur Android 12 ou version ultérieure, téléchargez **VideoMerger-v1.0.5.apk**. Les archives Source code sont destinées au développement.
2. Ouvrez l’APK. Si Android demande une autorisation, vérifiez la provenance du fichier et autorisez uniquement le navigateur ou le gestionnaire de fichiers utilisé. Vous pouvez retirer cette autorisation après installation.
3. Dans **Settings → Language**, choisissez l’anglais, le chinois traditionnel ou simplifié, le japonais ou la langue du système. Sur un appareil en français, l’interface utilise l’anglais par défaut. Autorisez les notifications pour suivre la progression.

## De la carte mémoire au fichier final

### Accueil et fusion par jour

Branchez la caméra ou le lecteur de carte. Dans **Overview**, choisissez le **dossier qui contient directement les MP4** et autorisez la lecture. Vérifiez les accès, puis touchez **Scan**. Dépliez une date, choisissez Grid ou List, cochez au moins deux vidéos et touchez **Start merge**. Les dates récentes apparaissent en premier. Inverser ce tri ne change pas l’ordre des clips du jour. Les deux formats de nom ci-dessous sont reconnus.

```text
Movies/Alpine/
├── VID_20261217_083020_001.mp4
├── VID_20261217_093020_00_002.mp4
└── VID_20261218_103020_003.mp4
```

### Sélection personnalisée

Pour d’autres noms de fichiers, des vidéos de plusieurs jours ou des résolutions autres que la 4K, ouvrez **Custom → Add videos**. Saisissez le nom de sortie sans extension. Maintenez un clip et faites-le glisser pour le déplacer. Vérifiez le récapitulatif et touchez **Start custom merge**.

| Accueil et fusion par jour | Sélection personnalisée |
| :---: | :---: |
| ![Dossier source, droits de lecture et résultats de l’analyse](images/en/overview.png) | ![Quatre vidéos de deux dates différentes dans la liste personnalisée](images/en/custom.png) |

### Lecture et rotation

Touchez une vignette pour lire la vidéo, faire glisser le curseur, avancer ou reculer de cinq secondes ou passer à un autre clip. Un cadre rouge et un point d’exclamation signalent une vidéo verticale. Choisissez 90° à gauche, 90° à droite ou 180°, puis **Apply**. Vérifiez vous-même les plans horizontaux à l’envers.

> Dans le clip 5, le ciel est à droite. Ouvrez la vignette, choisissez **Left 90°** et cochez **Include in merge**. Vérifiez que le ciel est en haut avant de valider.

### Réglages et alertes de fin

Dans **Settings**, activez le thème sombre ou réglez et testez séparément les sons et les vibrations, de 1 à 10 fois. Le son suit le volume multimédia. Les vibrations nécessitent un appareil compatible. Vous pouvez contrôler l’espace libre et vider le cache des vignettes sans supprimer les originaux.

| Lecture et rotation | Réglages et alertes de fin |
| :---: | :---: |
| ![Aperçu du clip 5 tourné de 90° à gauche avec barre de lecture](images/en/preview.png) | ![Réglages de langue, de thème, de son et de vibration](images/en/settings.png) |

### Version de développement · Noms et progression

Ces fonctions nécessitent une compilation du code actuel. Elles sont absentes de la v1.0.5.

Ouvrez **Settings → Filename recognition → Configure and test**. Le mode automatique reconnaît `20261228_114234` et `2026-12-28`, puis complète les dates ou heures manquantes avec les métadonnées. La date de modification est facultative. Les dates non valides ou contradictoires sont signalées.

Ajoutez un modèle et choisissez une vidéo avec l’icône de dossier. Attribuez les champs puis touchez **Generate pattern**, ou saisissez l’exemple suivant. `*` ignore du texte, `?` un caractère et `{N}` désigne un numéro de séquence.

```text
*_{DD}-{MM}-{YYYY}_{HH}-{mm}-{ss}_{N}.mp4
Trip_28-12-2026_11-42-34_003.mp4
```

Enregistrez, activez et classez les modèles par priorité. Le test ne lit que les noms. Appliquez et relancez l’analyse pour regrouper les vidéos sans les renommer. La progression globale inclut la journée en cours et tient compte de la durée ou, à défaut, de la taille ou du nombre de tâches.

![Version de développement · Noms et progression](images/en/rules.png)

### Version de développement · Orientation

[Télécharger l’APK de test de rotation](https://github.com/7mentori/VideoMerger-Android/releases/download/preview-rotation-1/VideoMerger-rotation-preview-1.apk)

Daily encadre en rouge les clips verticaux ou portant une rotation. L’aperçu applique la rotation du fichier. Si une vidéo horizontale de mêmes dimensions sans rotation existe le même jour, Daily annule les rotations de 90° ou 270° qui la rendent verticale. Pour une vraie prise verticale, choisissez Original. La rotation de 180° est appliquée une fois. Sans indication, vérifiez visuellement.

Touchez la vignette → ⓘ → Copy details pour comparer les dimensions, les deux valeurs Android et le résultat. Vérifiez le nom et la date avant le partage.

Si les formats sont compatibles et les angles corrigés identiques, la fusion peut être directe. Des angles différents nécessitent un réencodage. La capture montre des vidéos de synthèse sur un émulateur Android 15.

![Version de développement · Orientation](images/en/angle.png)

### Balayage et montage sur la bande de vignettes

[Télécharger l’APK de test de la timeline](https://github.com/7mentori/VideoMerger-Android/releases/download/preview-timeline-1/VideoMerger-timeline-preview-1.apk)

Dans Daily ou Custom, balayez vers la gauche pour avancer ou la droite pour revenir. L’image suit le doigt et revient en place si le geste est court. Touchez la bande de vignettes ou faites glisser le doigt pour déplacer la tête de lecture jaune. Les poignées blanches délimitent la partie à conserver. Les zones sombres seront coupées. L’icône de restauration réinitialise ce clip.

Le changement de clip conserve les modifications en attente. Apply les valide toutes et Cancel les annule. Le découpage réencode le groupe sans modifier les originaux.

**Supprimer la vidéo originale** · La corbeille rouge de l’aperçu affiche le nom, la durée initiale et la taille. La confirmation supprime immédiatement le fichier entier de la carte ou de l’appareil. Cette action est irréversible dans l’application. Pour ignorer un clip, décochez-le ou retirez-le de la liste personnalisée. Si nécessaire, sélectionnez à nouveau le dossier ou le fichier pour autoriser l’écriture. La suppression est impossible en lecture seule.

![Balayage et montage sur la bande de vignettes](images/en/trim.png)

### Suivi de la fusion en arrière-plan

[Télécharger l’APK de test du suivi de fusion](https://github.com/7mentori/VideoMerger-Android/releases/download/preview-progress-1/VideoMerger-progress-preview-1.apk)

Une fois la fusion lancée, vous pouvez changer d’application. Autorisez les notifications pour voir le pourcentage global, le nom du fichier et l’étape en cours. Développez la notification pour connaître la raison du réencodage ou touchez-la pour revenir. Gardez la source connectée et évitez de forcer l’arrêt de l’application.

Dans Daily, toute la zone sous la progression fixe défile. Un repère bleu indique le clip en cours et les vignettes traitées s’assombrissent. Vérifiez le bilan final pour confirmer l’enregistrement.

![Progression et vignettes traitées sur un émulateur en anglais avec des vidéos de démonstration](images/en/progress.png)

## Sortie et limites

- Les vidéos sont enregistrées dans `Movies/VideoMerger/`. Un numéro évite d’écraser un fichier existant. Une interruption peut laisser un fichier partiel.
- Daily analyse le premier niveau du dossier. Les fichiers autres que MP4, sans son ou illisibles sont ignorés. Utilisez Custom pour les fichiers MP4 portant un autre nom.
- Les deux modes acceptent aussi les résolutions autres que la 4K. Prévoyez au moins deux vidéos avec audio par sortie. La résolution après rotation et la fréquence d’images doivent correspondre. La fusion directe exige des formats audio et vidéo compatibles.
- Un découpage ou une rotation nécessitant un réencodage entraîne le réencodage du groupe sélectionné. Vérifiez la compatibilité audio et prévoyez de l’espace libre.
- Si les horodatages reculent, conservez les originaux. Convertissez les séquences concernées en copies MP4 compatibles avec des horodatages croissants avant de réessayer.

<details>
<summary>Nom et taille du fichier après une fusion par jour</summary>

![Nom et taille du fichier après une fusion par jour](images/en/result.png)

</details>

<details>
<summary><strong>Compilation</strong></summary>

Installez JDK 17 ou ultérieur, Android SDK 37 et Gradle. Cette version utilise Gradle 9.7.0. Exécutez ces commandes à la racine du projet. Les APK se trouvent dans `app/build/outputs/apk/`.

```sh
gradle :app:testDebugUnitTest :app:assembleDebug
gradle :app:assembleRelease
```

Placez les paramètres de signature dans `~/.gradle/gradle.properties` de votre compte. Ne publiez jamais vos clés ni vos mots de passe.

```properties
RELEASE_STORE_FILE=/path/to/VideoMerger-release.jks
RELEASE_STORE_PASSWORD=<store-password>
RELEASE_KEY_ALIAS=<key-alias>
RELEASE_KEY_PASSWORD=<key-password>
```

</details>
