# Bank Appointment Manager API (MeetCore)

## 🌟 Présentation
MeetCore est une API REST robuste construite avec Spring Boot pour gérer les rendez-vous entre conseillers bancaires et clients.

## 🏗️ Architecture du Projet
Le projet suit une architecture en couches standard pour garantir la séparation des responsabilités :
- **Controllers** : Gestion des points d'entrée API et validation des entrées.
- **Services** : Logique métier pure (règles de gestion, calculs).
- **Repositories** : Interface d'abstraction pour l'accès aux données (Spring Data JPA).
- **Entities** : Modèles de données persistés en base PostgreSQL.
- **DTOs (Data Transfer Objects)** : Objets d'échange pour structurer les réponses API.

## 🚀 Fonctionnalités Implémentées
- **Gestion des Conseillers** : Profils détaillés (spécialité, agence), recherche paginée.
- **Gestion des Créneaux (Slots)** : Création, blocage, suppression et vérification de chevauchement.
- **Système de Réservation** : Réservation atomique, annulation et reprogrammation de rendez-vous.
- **Recherche Avancée** : Filtres par conseiller, date et statut.
- **Rappels Automatiques** : Tâche planifiée simulant l'envoi de rappels 24h avant le RDV.
- **Sécurité** : Authentification JWT et protection des routes par rôles (Admin, Advisor, Client).
- **Gestion des Erreurs** : Réponses d'erreur uniformisées et explicites.

## 🛠️ Points d'entrée principaux

### Authentification
- `POST /api/auth/register` : Inscription (avec détails conseiller si besoin).
- `POST /api/auth/login` : Connexion et récupération du JWT.

### Conseillers & Recherche
- `GET /api/advisors` : Liste des conseillers (paginée).
- `GET /api/search/slots` : Trouver des créneaux libres sur une période.

### Rendez-vous
- `POST /api/appointments` : Réserver un créneau.
- `GET /api/appointments/me` : Historique personnel (filtres `status`, `upcoming`).
- `PATCH /api/appointments/{id}/reschedule` : Changer la date d'un RDV.

## ⚙️ Installation et Lancement

### Avec Docker (Recommandé)
```bash
docker-compose up --build
```

### En local
1. Java 17 et Maven installés.
2. Configurer PostgreSQL dans `src/main/resources/application.yml`.
3. Lancer : `./mvnw spring-boot:run` ou `mvn spring-boot:run`.
4. Swagger UI (Documentation interactive) : `http://localhost:8080/swagger-ui.html`

## 🛡️ Sécurité
Toutes les routes (sauf `/auth/**`) nécessitent le header :
`Authorization: Bearer <votre_token>`
