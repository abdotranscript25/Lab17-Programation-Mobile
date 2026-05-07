# 📡 Lab 17 – BroadcastReceiver (Mode Avion, Boot, Custom Event)

## 🎯 Objectif du laboratoire

Créer une application Android qui maîtrise les **BroadcastReceiver** pour :

| Composant | Description |
|-----------|-------------|
| **Receiver Dynamique** | Détecter les changements de mode avion (`ACTION_AIRPLANE_MODE_CHANGED`) |
| **Receiver Statique** | Détecter le démarrage du téléphone (`ACTION_BOOT_COMPLETED`) |
| **Custom Broadcast** | Envoyer et recevoir des messages personnalisés intra-app |

---

## 🧠 Concepts clés abordés

### Qu'est-ce qu'un BroadcastReceiver ?

> Un **BroadcastReceiver** est un composant qui écoute et réagit aux messages diffusés par le système ou par d'autres applications.

**Analogie : la radio FM** — le système Android diffuse des événements ("mode avion activé", "téléphone démarré", "batterie faible"), et ton application s'y abonne pour réagir.

### Les deux types de BroadcastReceiver

| Type | Enregistrement | Fonctionnement | Utilisation typique |
|------|----------------|----------------|---------------------|
| **DYNAMIQUE** | Par code (`registerReceiver()`) | Uniquement quand l'Activity est active | Mode avion, connectivité |
| **STATIQUE** | Dans le Manifest (`<receiver>`) | Même si l'app n'est pas ouverte | Boot, SMS, batterie |

---

## 🏗️ Architecture de l'application

```
┌─────────────────────────────────────────────────────────────────┐
│                        ReceiverDemo                             │
│                                                                 │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │                    MainActivity                          │   │
│  │  ┌────────────────────────────────────────────────────┐  │   │
│  │  │  tvStatus : "Receiver Mode Avion : DÉSACTIVÉ"      │  │   │
│  │  └────────────────────────────────────────────────────┘  │   │
│  │   [Activer Receiver Mode Avion]  [Envoyer Custom Broadcast]│  │
│  └──────────────┬──────────────────────────┬─────────────────┘   │
│                 │                          │                     │
│                 ▼                          ▼                     │
│  ┌──────────────────────┐    ┌──────────────────────┐           │
│  │  AirplaneModeReceiver│    │  CustomEventReceiver │           │
│  │     (Dynamique)      │    │      (Statique)      │           │
│  │  Écoute mode avion   │    │  Écoute messages     │           │
│  │  → Affiche Toast     │    │  → Affiche Toast     │           │
│  └──────────────────────┘    └──────────────────────┘           │
│                                                                 │
│                 ┌──────────────────────┐                        │
│                 │    BootReceiver      │                        │
│                 │      (Statique)      │                        │
│                 │  Écoute démarrage    │                        │
│                 │  téléphone → Toast   │                        │
│                 └──────────────────────┘                        │
└─────────────────────────────────────────────────────────────────┘
```

---

## 🔄 Flux des données

```
BOOT COMPLETED (Statique)
  Téléphone démarre
  → Système envoie ACTION_BOOT_COMPLETED
  → BootReceiver.onReceive() → Toast "📱 Téléphone démarré !"

AIRPLANE MODE (Dynamique)
  Utilisateur active/désactive le mode avion
  → Système envoie ACTION_AIRPLANE_MODE_CHANGED
  → AirplaneModeReceiver.onReceive() → Toast "✈️ Mode Avion ACTIVÉ/DÉSACTIVÉ"

CUSTOM BROADCAST (Statique)
  Utilisateur clique "Envoyer Custom Broadcast"
  → MainActivity.sendBroadcast(CUSTOM_EVENT)
  → CustomEventReceiver.onReceive() → Toast "Custom reçu : Bonjour..."
```

---

## 🛠️ Technologies utilisées

| Catégorie | Technologie | Version |
|-----------|-------------|---------|
| IDE | Android Studio | Dernière |
| Langage | Java | 8+ |
| BroadcastReceiver | Android native | - |
| Notifications | Toast | Android native |

---

## 📂 Structure du projet

```
ReceiverDemo/
├── java/com.example.receiverdemo/
│   ├── MainActivity.java           # Interface + enregistrement dynamique
│   ├── AirplaneModeReceiver.java   # Receiver dynamique (mode avion)
│   ├── BootReceiver.java           # Receiver statique (démarrage)
│   └── CustomEventReceiver.java    # Receiver statique (custom)
├── res/layout/
│   └── activity_main.xml           # Layout (status + 2 boutons)
├── manifests/
│   └── AndroidManifest.xml         # Permissions + déclaration receivers
└── build.gradle
```

---

## 📱 Fonctionnalités de l'application

| Fonctionnalité | Type | Statut |
|----------------|------|--------|
| Détection mode avion | Dynamique | ✅ |
| Activation/désactivation du receiver | Dynamique | ✅ |
| Détection démarrage téléphone | Statique | ✅ |
| Envoi custom broadcast | Statique | ✅ |
| Réception custom broadcast | Statique | ✅ |
| Toast pour chaque événement | - | ✅ |

---

## 💻 Extraits de code importants

### 1. Receiver Dynamique — `AirplaneModeReceiver.java`

```java
public class AirplaneModeReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_AIRPLANE_MODE_CHANGED.equals(intent.getAction())) {
            boolean isAirplaneOn = intent.getBooleanExtra("state", false);
            String message = isAirplaneOn
                ? "✈️ Mode Avion ACTIVÉ"
                : "📡 Mode Avion DÉSACTIVÉ";
            Toast.makeText(context, message, Toast.LENGTH_LONG).show();
        }
    }
}
```

### 2. Enregistrement dynamique — `MainActivity.java`

```java
private void toggleAirplaneReceiver() {
    if (!isReceiverRegistered) {
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED);
        registerReceiver(airplaneReceiver, filter);
        isReceiverRegistered = true;
    } else {
        unregisterReceiver(airplaneReceiver);
        isReceiverRegistered = false;
    }
}
```

### 3. Receiver Statique — `BootReceiver.java`

```java
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            Toast.makeText(context, "📱 Téléphone démarré !", Toast.LENGTH_LONG).show();
        }
    }
}
```

### 4. Envoi de custom broadcast — `MainActivity.java`

```java
private void sendCustomBroadcast() {
    Intent intent = new Intent(this, CustomEventReceiver.class);
    intent.setAction("com.example.receiverdemo.CUSTOM_EVENT");
    intent.putExtra("message", "Bonjour depuis le custom broadcast !");
    sendBroadcast(intent);
}
```

---

## 📋 Configuration — `AndroidManifest.xml`

```xml
<uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />

<application>
    <activity android:name=".MainActivity" android:exported="true">
        <intent-filter>
            <action android:name="android.intent.action.MAIN" />
            <category android:name="android.intent.category.LAUNCHER" />
        </intent-filter>
    </activity>

    <!-- Receiver STATIQUE : Boot -->
    <receiver android:name=".BootReceiver" android:exported="false">
        <intent-filter>
            <action android:name="android.intent.action.BOOT_COMPLETED" />
        </intent-filter>
    </receiver>

    <!-- Receiver STATIQUE : Custom Event -->
    <receiver android:name=".CustomEventReceiver" android:exported="false">
        <intent-filter>
            <action android:name="com.example.receiverdemo.CUSTOM_EVENT" />
        </intent-filter>
    </receiver>

    <!-- AirplaneModeReceiver est DYNAMIQUE → PAS dans le Manifest -->
</application>
```

---

## 🧪 Tests à effectuer

| Test | Action | Résultat attendu |
|------|--------|-----------------|
| 1 | Lancer l'app, activer le receiver | Toast "Receiver activé" |
| 2 | Activer/désactiver le mode avion | Toast "Mode Avion ACTIVÉ/DÉSACTIVÉ" |
| 3 | Cliquer "Envoyer Custom Broadcast" | Toast "Custom reçu : Bonjour..." |
| 4 | Redémarrer l'émulateur | Toast "Téléphone démarré" |

---

## 📸 Captures d'écran

### MainActivity

<img width="907" height="798" alt="Main1" src="https://github.com/user-attachments/assets/a6d28458-0ce6-46a5-999a-6d91c31a676a" />
<img width="1001" height="799" alt="Main2" src="https://github.com/user-attachments/assets/cddd1e8f-4ced-4daa-afd9-f536064232e5" />
<img width="851" height="563" alt="Main3" src="https://github.com/user-attachments/assets/d8105422-0cac-437b-82b3-3a6de87e0030" />

### AirplaneReceiver

<img width="893" height="601" alt="AirplaneReceiver" src="https://github.com/user-attachments/assets/401b584a-77d8-473e-abad-f04f6b89932a" />


### BootReceiver

<img width="1112" height="443" alt="BootReceiver" src="https://github.com/user-attachments/assets/d6275a60-e115-45b8-8d91-d2a5984b6bce" />


### CustomEventReceiver

<img width="943" height="526" alt="CustomEventReceiver" src="https://github.com/user-attachments/assets/614bf120-086f-4904-927f-4d0d641bcd72" />


### Manifest

<img width="888" height="779" alt="Manifest1" src="https://github.com/user-attachments/assets/a3ca1021-c613-4fec-9203-d329620bb649" />
<img width="846" height="349" alt="Manifest2" src="https://github.com/user-attachments/assets/894970e3-b598-4201-a4f3-b65798d8fb6e" />


## 🎬 Vidéo de démonstration



https://github.com/user-attachments/assets/6741a19c-cf81-45d4-ab21-b8a2ac781b17



*Vidéo montrant l'activation du receiver, la détection du mode avion, l'envoi du custom broadcast et le redémarrage*

### Activation du receiver et détection mode avion

<img width="720" height="1600" alt="Test_AirplaneReceiver" src="https://github.com/user-attachments/assets/8fad2cf1-878e-45c4-b926-42e810bbfb34" />


*Toast affiché quand l'utilisateur active/désactive le mode avion*

---


### Boot Receiver après redémarrage

<img width="1080" height="2227" alt="Test_BootReceiver" src="https://github.com/user-attachments/assets/4aa20871-28f7-4083-984b-b28def35eef5" />


*Toast apparaît automatiquement au démarrage du téléphone*

---

## 🐛 Résolution des erreurs courantes

| Erreur | Solution |
|--------|----------|
| Boot Receiver ne fonctionne pas | Lancer l'app au moins 1 fois après installation |
| Intent implicite warning | Utiliser `new Intent(this, CustomEventReceiver.class)` |
| Mode avion non détecté | Vérifier que le receiver est enregistré (`registerReceiver`) |
| Receiver non trouvé | Vérifier le package name dans le Manifest |

---

## 📚 RÉCAPITULATIF – CE QUE J'AI APPRIS

---

### ✅ Synthèse du laboratoire

Ce laboratoire m'a permis de maîtriser les **BroadcastReceiver Android** dans leurs deux formes : **dynamique** (enregistré par code, lié au cycle de vie de l'Activity) et **statique** (déclaré dans le Manifest, toujours actif). J'ai également appris à créer et diffuser des **broadcasts personnalisés** entre composants d'une même application.

---

### 📝 Les 6 points essentiels à retenir

| # | Point clé |
|---|-----------|
| 1 | **DYNAMIQUE** = enregistrement par code (`registerReceiver`) |
| 2 | **STATIQUE** = déclaration dans le Manifest (`<receiver>`) |
| 3 | `onReceive()` s'exécute sur le thread principal → pas d'opérations lourdes |
| 4 | Toujours désenregistrer les receivers dynamiques dans `onDestroy()` |
| 5 | `android:exported="false"` protège le receiver des autres applications |
| 6 | `BOOT_COMPLETED` nécessite la permission `RECEIVE_BOOT_COMPLETED` |

---

### 📊 Comparaison des trois receivers du lab

| Receiver | Type | Déclencheur | Actif sans l'app |
|----------|------|-------------|-----------------|
| `AirplaneModeReceiver` | Dynamique | Mode avion ON/OFF | ❌ |
| `BootReceiver` | Statique | Démarrage téléphone | ✅ |
| `CustomEventReceiver` | Statique | `sendBroadcast()` interne | ✅ |

---

### 💡 Bonnes pratiques retenues

- [x] Utiliser `registerReceiver()` / `unregisterReceiver()` en binôme (`onResume` / `onPause` ou `onCreate` / `onDestroy`)
- [x] Préférer `android:exported="false"` pour les receivers internes
- [x] Utiliser un Intent explicite (`new Intent(this, Receiver.class)`) pour les custom broadcasts
- [x] Ne jamais faire d'opérations réseau ou I/O dans `onReceive()`

---

### 🎯 Compétences acquises

| Compétence | Niveau |
|------------|--------|
| Créer un BroadcastReceiver dynamique | ✅ Maîtrisé |
| Créer un BroadcastReceiver statique | ✅ Maîtrisé |
| Enregistrer/désenregistrer un receiver par code | ✅ Maîtrisé |
| Déclarer un receiver dans le Manifest | ✅ Maîtrisé |
| Envoyer et recevoir un custom broadcast | ✅ Maîtrisé |
| Détecter le boot et le mode avion | ✅ Maîtrisé |

---

### ✅ Vérification finale

- [x] Le receiver dynamique s'enregistre et se désenregistre
- [x] Le mode avion est détecté avec Toast
- [x] Le custom broadcast est envoyé et reçu
- [x] Le boot receiver fonctionne au redémarrage
- [x] L'application ne crash pas
- [x] Les receivers sont nettoyés dans `onDestroy()`

---

### 👨‍💻 Auteur

| Élément | Information |
|---------|-------------|
| **Nom** | El Hachimi Abdelhamid |
| **GitHub** | [abdotranscript25](https://github.com/abdotranscript25) |
| **Lab** | Programmation Mobile - Lab 17 |

---

### 📅 Version

| Élément | Information |
|---------|-------------|
| **Date** | Mai 2026 |
| **Version** | 1.0 |
| **Statut** | ✅ Finalisé |
