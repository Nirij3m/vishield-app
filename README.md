# ViShield

Application Android pour détecter en temps réel les appels téléphoniques de phishing.

---

## Prérequis
Voici les dépendances nécessaires pour réaliser l'installation de l'application. Les étapes ci-dessous détaillent leur installation.
- Téléphone Android rooté avec Magisk installé
- ADB installé sur votre ordinateur
- Fichier `vishield.apk` (fourni séparément)
- Module Magisk : `Call_Recorder_-_SKVALEX_v.3.7.3_[60].zip`

> Les étapes ci-dessous ont été testées avec un Google Pixel 5 sous Android 14.

---

## Étape 1 — Rooter le téléphone

L'installation de l'application et de ses dépendances nécessite un téléphone rooté.

Référez-vous au document `Tutoriel_Root_Unroot_Google_Pixel_5.pdf` joint à ce projet. Il contient la procédure complète (rédigée par Samuel Desbiens) de root ainsi que l'installation de Magisk, requise pour les étapes suivantes.

## Étape 2 — Installer Call Recorder (SKVALEX)

Call Recorder est l'application annexe qui permet d'enregistrer les appels. Ces enregistrements sont utilisés en temps réel par ViShield pour réaliser la détection de hameçonnage.

### 2.1 — Télécharger les fichiers

1. Rendez-vous sur le dépôt GitHub du module :
   https://github.com/Magisk-Modules-Repo/callrecorder-skvalex

2. Téléchargez l'application Android sur le téléphone depuis :
   https://callrecorder.skvalex.com/get

3. Dans la section **Releases** du dépôt GitHub, téléchargez le fichier ZIP du module Magisk sur le téléphone :

```
Call_Recorder_-_SKVALEX_v.3.7.3_[60].zip
```

### 2.2 — Installer le module via Magisk

1. Ouvrez l'application **Magisk** sur votre téléphone
2. Allez dans l'onglet **Modules**
3. Appuyez sur **Install From Storage**
4. Sélectionnez le fichier `Call_Recorder_-_SKVALEX_v.3.7.3_[60].zip`
5. Attendez la fin de l'installation, puis redémarrez le téléphone si demandé



## Étape 3 — Installer ViShield

### 3.1 — Installer ADB sur votre ordinateur

ADB (Android Debug Bridge) est un outil en ligne de commande permettant de communiquer avec un appareil Android. Il vous faudra télécharger seulement le composant SDK Platform-Tools (pas besoin du SDK Manager).

Lien vers le téléchargement du SDK officiel : https://developer.android.com/tools/releases/platform-tools?hl=fr

Choisissez la plateforme cible de votre hôte (Windows, macOS, Linux), puis dézippez le fichier dans un répertoire accessible. Vous pourrez ensuite accéder à l'exécutable `adb` pour les étapes qui suivent.

Vérifier la bonne installation de l'exécutable

```bash
adb version
```

La sortie attendue ressemble à :

```
Android Debug Bridge version X.X.X
```

### 3.2 — Activer le mode développeur sur le téléphone

1. Ouvrez **Paramètres > À propos du téléphone**
2. Appuyez 7 fois sur **Numéro de build** jusqu'à l'affichage du message _"Vous êtes maintenant un développeur !"_
3. Retournez dans **Paramètres > Système > Options pour les développeurs**
4. Activez **Débogage USB**

### 3.3 — Connecter le téléphone à l'ordinateur

1. Connectez le téléphone à votre ordinateur via un câble USB
2. Une notification apparaît sur le téléphone : acceptez en appuyant sur **Autoriser le débogage USB**.

Il vous faudra également activer la transfert de fichier sur le protocole USB. Cette étape est optionnelle mais peut être requise pour certains OEM Android. Dans les **Paramètres** du téléphone:

- Tapez dans la barre de recherche "USB"
-  Puis cliquez sur "Préférences USB"
- Sélectonnez la case "Transfert de Fichier / Android Auto" ou "MTP"

3. Vérifiez ensuite que le téléphone est bien détecté :

```bash
adb devices
```

La sortie attendue ressemble à :

```
List of devices attached
XXXXXXXXXXXXXXXX    device
```

> Si l'appareil apparaît comme `unauthorized`, débranchez et rebranchez le câble, puis acceptez à nouveau la notification sur le téléphone.

### 3.4 — Installer ViShield

Depuis le dossier contenant le fichier `vishield.apk`, exécutez :

```bash
adb install vishield.apk
```

En cas de succès, le terminal affiche :

```
Performing Streamed Install
Success
```

**Vérification :** L'icône ViShield doit apparaître dans le tiroir d'applications. Ouvrez l'application et vérifiez qu'elle se lance sans erreur.


## Étape 4 — Configurer Call Recorder et ViShield

### 4.1 — Créer le dossier d'enregistrement

Call Recorder a besoin d'un dossier dédié pour stocker les enregistrements d'appels. Créez-le à l'aide de l'application **Termux**, disponible sur le Play Store.

Une fois Termux installé, ouvrez-le et exécutez la commande suivante :

```bash
mkdir -p /storage/emulated/0/Documents/voix
```

Vérifiez que le dossier a bien été créé :

```bash
ls /storage/emulated/0/Documents/
```

Le dossier `voix` doit apparaître dans la liste.

### 4.2 — Configurer Call Recorder

Ouvrez l'application **Call Recorder**, puis accédez aux paramètres via le **menu latéral gauche > Settings**.

**Dossier de destination**

Dans **Folders and Files**, renseignez le champ **Folder** avec le chemin suivant :

```
/storage/emulated/0/Documents/voix
```

**Paramètres d'enregistrement**

Dans **Recording > Standard API**, configurez les options suivantes :

| Paramètre | Valeur à sélectionner |
|---|---|
| Audio Source | Voice call downlink |
| Recording Format | WAV |
| Sample Rate | 16000 Hz |

### 4.3 — Configurer ViShield

Ouvrez l'application **ViShield** et accordez les permissions demandées au premier lancement. Puis renseignez l'adresse IP et le port du serveur utilisé pour le traitement de l'audio.
Pour rappel, l'application ne peut classifier que les conversations téléphoniques en anglais

---

## Résolution des problèmes courants

| Problème | Solution |
|---|---|
| `adb: command not found` | ADB n'est pas dans votre PATH — relisez la doc d'installation ADB |
| `unauthorized` dans `adb devices` | Rebranchez le câble et acceptez la notification sur le téléphone |
| `INSTALL_FAILED_ALREADY_EXISTS` | L'APK est déjà installé — utilisez `adb install -r vishield.apk` |
| `INSTALL_FAILED_USER_RESTRICTED` | Activez _"Sources inconnues"_ dans les paramètres de sécurité |
| Le module Magisk ne s'installe pas | Vérifiez que Magisk est à jour et que le téléphone est rooté |
| Le dossier `voix` n'est pas créé | Vérifiez que Termux a les permissions d'accès au stockage |

---

## Fichiers requis

```
.
├── README.md
├── Tutoriel_Root.pdf
├── vishield.apk
└── Call_Recorder_-_SKVALEX_v.3.7.3_[60].zip
```
