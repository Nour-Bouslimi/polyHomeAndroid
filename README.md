# PolyHome

Application Android de domotique développée en Kotlin dans le cadre du cours **Programmation mobile Android** à Polytech Dijon.

L'application pilote une maison connectée (volets, porte de garage, lumières) via l'API PolyHome.

## Fonctionnalités

- Création d'un compte utilisateur
- Connexion, avec mémorisation locale du token d'authentification
- Liste des maisons associées au compte
- Liste des périphériques d'une maison et de leur état
- Envoi de commandes aux périphériques
- Déconnexion

## Structure du projet

```
app/src/main/java/com/nour/polyhomeproject/
├── data/
│   ├── model/
│   │   ├── AuthRequest.kt            Corps de l'inscription et de la connexion
│   │   ├── AuthResponse.kt           Token renvoyé à la connexion
│   │   ├── Device.kt                 Périphérique (id, type, commandes, état)
│   │   ├── DeviceCommandRequest.kt   Corps d'une commande
│   │   ├── DeviceListResponse.kt     Liste des périphériques d'une maison
│   │   └── House.kt                  Maison (houseId, owner)
│   ├── storage/
│   │   └── TokenStorage.kt           Stockage local du token
│   └── Api.kt                        Classe d'accès à l'API 
├── ui/
│   ├── auth/
│   │   └── RegisterActivity.kt       Création de compte
│   ├── device/
│   │   ├── DeviceAdapter.kt          Affichage d'un périphérique
│   │   └── DevicesActivity.kt        Liste des périphériques et commandes
│   └── house/
│       ├── HouseAdapter.kt           Affichage d'une maison
│       └── HousesActivity.kt         Liste des maisons
└── MainActivity.kt                   Écran de connexion
```

## Lancer le projet

1. Ouvrir le projet dans Android Studio et laisser Gradle se synchroniser.
2. Lancer l'application sur un émulateur ou un téléphone.
3. Avant d'afficher les périphériques, ouvrir la maison dans un navigateur :
   `https://polyhome.lesmoulinsdudev.com?houseId=<houseId>`

## Auteur

Nour El Houda Bouslimi