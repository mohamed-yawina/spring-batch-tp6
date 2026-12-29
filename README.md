
# Spring Batch — Traitement des transactions bancaires

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.1-brightgreen)
![Spring Batch](https://img.shields.io/badge/Spring%20Batch-6.1.1-green)
![Maven](https://img.shields.io/badge/Maven-Build%20Success-success)
![Database](https://img.shields.io/badge/Database-H2-blue)

## 1. Présentation du projet

Ce projet a été réalisé dans le cadre de l'Activité Pratique N°6 consacrée à Spring Batch.

Il consiste à développer une application de traitement automatisé des transactions bancaires à partir d'un fichier CSV, en utilisant Spring Boot, Spring Batch et Spring Data JPA.

L'application permet de lire, valider et enregistrer des transactions bancaires, tout en mettant à jour les soldes des comptes concernés.

### Informations académiques

| Information | Description |
|---|---|
| Étudiant | Mohamed Yawina |
| Établissement | EMSI Maârif — Casablanca |
| Niveau | 5ème année Ingénierie Informatique et Réseaux |
| Encadrant | Pr. Mohamed Youssfi |
| Activité pratique | N°6 — Spring Batch |
| Année universitaire | 2026-2027 |

## 2. Objectifs pédagogiques

- Comprendre l'architecture de Spring Batch.
- Configurer un Job et plusieurs Steps.
- Lire des données depuis un fichier CSV.
- Valider les transactions bancaires.
- Implémenter un ItemReader, un ItemProcessor et un ItemWriter.
- Utiliser le traitement par Chunk.
- Persister les données avec JPA et Hibernate.
- Déclencher un Job via une API REST et JobOperator.
- Manipuler les Tasklets.
- Exécuter des Flows en parallèle.
- Prévenir la duplication des transactions.
- Vérifier les résultats à travers la console H2.

## 3. Technologies utilisées

| Technologie | Version / Description |
|---|---|
| Java | 21 |
| Spring Boot | 4.2.1 |
| Spring Batch | 6.1.1 |
| Spring Data JPA | Persistance des données |
| Hibernate | 7.4.18.Final |
| H2 Database | 2.5.252 |
| Maven | Gestion des dépendances et compilation |
| Lombok | Réduction du code répétitif |
| JUnit | Tests automatisés |
| IntelliJ IDEA | Environnement de développement |
| Git / GitHub | Gestion du code source |

## 4. Architecture globale

```mermaid
flowchart TD
    Client[Client REST] --> Controller[BatchController]
    Controller --> Operator[JobOperator]
    Operator --> Job[bankTransactionJob]
    Job --> Step[transactionStep]

    CSV[transactions.csv] --> Reader[FlatFileItemReader]
    Step --> Reader
    Reader --> Processor[TransactionProcessor]
    Processor --> Writer[TransactionWriter]

    Processor --> AR[AccountRepository]
    Writer --> AR
    Writer --> TR[TransactionRepository]

    AR --> DB[(H2 Database)]
    TR --> DB

    Job --> JR[JobRepository]
    JR --> DB
```

### Composants principaux

| Composant | Responsabilité |
|---|---|
| ItemReader | Lecture des transactions CSV |
| ItemProcessor | Validation et transformation des données |
| ItemWriter | Enregistrement des transactions et mise à jour des soldes |
| JobRepository | Gestion des métadonnées Spring Batch |
| JobOperator | Déclenchement du Job |
| Tasklet | Exécution d'une tâche spécifique |
| Flow | Organisation des Steps |
| Chunk | Traitement des transactions par groupes |

## 5. Structure du projet

![Structure du projet](Screenshots/01-project-structure.png)

Le projet est organisé autour des packages suivants :

| Package | Responsabilité |
|---|---|
| batch | Reader, Processor, Writer et configuration Batch |
| config | Initialisation et configuration |
| controllers | API REST |
| dto | Objets de transfert de données |
| entities | Entités JPA |
| repositories | Accès aux données |
| tasklets | Tâches de démarrage, statistiques, audit et finalisation |

## 6. Modèle de données

```mermaid
erDiagram
    BANK_ACCOUNT ||--o{ ACCOUNT_TRANSACTION : possede

    BANK_ACCOUNT {
        Long id PK
        BigDecimal balance
    }

    ACCOUNT_TRANSACTION {
        String id PK
        BigDecimal amount
        String type
        Long account_id FK
    }
```

### BankAccount

Représente un compte bancaire contenant un identifiant et un solde.

### AccountTransaction

Représente une transaction bancaire associée à un compte.

Deux types de transactions sont disponibles :

- CREDIT : augmentation du solde.
- DEBIT : diminution du solde.

Les montants sont représentés par `BigDecimal` afin de limiter les erreurs de précision liées aux calculs monétaires.

## 7. Données d'entrée

Le fichier `transactions.csv` se trouve dans :

```text
src/main/resources/transactions.csv
```

Contenu :

```csv
transactionId,accountId,amount,type
TX001,1,1500.00,CREDIT
TX002,1,500.00,DEBIT
TX003,2,2000.00,CREDIT
TX004,2,1000.00,DEBIT
TX005,1,250.00,DEBIT
TX006,2,750.00,CREDIT
```

## 8. Traitement Spring Batch

### 8.1. ItemReader

Le `FlatFileItemReader` permet de :

- Lire le fichier CSV.
- Ignorer la ligne d'en-tête.
- Séparer les colonnes par des virgules.
- Transformer chaque ligne en objet `CSVRow`.

### 8.2. ItemProcessor

Le Processor vérifie :

- La présence de l'identifiant de transaction.
- La validité du montant.
- L'existence du compte bancaire.
- La validité du type de transaction.

Une exception est déclenchée lorsqu'une transaction est invalide.

### 8.3. ItemWriter

Le Writer assure :

- La vérification des transactions déjà enregistrées.
- Le calcul du nouveau solde.
- La mise à jour du compte bancaire.
- L'enregistrement de la transaction.
- La journalisation des opérations.

### 8.4. Traitement par Chunk

La taille du Chunk est configurée à 2.

```mermaid
flowchart LR
    CSV[Fichier CSV] --> C1[Chunk 1]
    CSV --> C2[Chunk 2]
    CSV --> C3[Chunk 3]

    C1 --> T1[TX001 et TX002]
    C2 --> T2[TX003 et TX004]
    C3 --> T3[TX005 et TX006]

    T1 --> DB[(H2)]
    T2 --> DB
    T3 --> DB
```

Les six transactions sont traitées en trois Chunks de deux transactions.

Chaque Chunk constitue une unité transactionnelle.

## 9. Architecture du Job

Le Job combine des Steps séquentiels et des Flows parallèles.

```mermaid
flowchart TD
    Start([Début du Job]) --> S1[startStep]
    S1 --> S2[transactionStep]
    S2 --> Split{Split}

    Split --> S3[statisticsStep]
    Split --> S4[auditStep]

    S3 --> Join{Synchronisation}
    S4 --> Join

    Join --> S5[endStep]
    S5 --> End([Fin du Job])
```

| Step | Responsabilité |
|---|---|
| startStep | Vérification du fichier CSV et initialisation du traitement |
| transactionStep | Lecture, validation et écriture des transactions |
| statisticsStep | Calcul des statistiques |
| auditStep | Vérification des comptes bancaires |
| endStep | Journalisation du bilan final |

Les Steps `statisticsStep` et `auditStep` sont exécutés en parallèle grâce à `FlowBuilder`, `split()` et `SimpleAsyncTaskExecutor`.

Le Step final est exécuté après la terminaison des deux Flows.

## 10. Installation et exécution

### Prérequis

- Java JDK 21.
- Maven.
- Git.

### Cloner le projet

```bash
git clone https://github.com/mohamed-yawina/spring-batch-tp6.git
cd spring-batch-tp6
```

### Compiler et vérifier le projet

```bash
mvn clean verify
```

### Démarrer l'application

```bash
mvn spring-boot:run
```

L'application est accessible sur :

```text
http://localhost:8086
```

### Exécution du JAR

```bash
java -jar target/spring-batch-tp6-0.0.1-SNAPSHOT.jar
```

### Démarrage de l'application

![Démarrage Spring Boot](Screenshots/02-application-startup.png)

Au démarrage, deux comptes bancaires sont initialisés automatiquement.

## 11. API REST

| Méthode | Endpoint | Description |
|---|---|---|
| POST | /api/batch/start | Déclencher le Job |
| GET | /api/batch/accounts | Consulter les comptes |
| GET | /api/batch/transactions/count | Compter les transactions |

### Déclencher le Job

```powershell
Invoke-RestMethod -Uri "http://localhost:8086/api/batch/start" -Method Post
```

Chaque lancement utilise un paramètre temporel permettant de créer une nouvelle instance du Job.

### Consulter les comptes

```powershell
Invoke-RestMethod -Uri "http://localhost:8086/api/batch/accounts" -Method Get
```

### Consulter le nombre de transactions

```powershell
Invoke-RestMethod -Uri "http://localhost:8086/api/batch/transactions/count" -Method Get
```

## 12. Console H2

La console H2 est accessible à l'adresse :

http://localhost:8086/h2-console

| Paramètre | Valeur |
|---|---|
| JDBC URL | jdbc:h2:mem:bank-db |
| Username | sa |
| Password | Vide |

La base contient les tables métier ainsi que les tables de métadonnées Spring Batch.

La base H2 étant configurée en mémoire, ses données sont réinitialisées lors du redémarrage de l'application.

## 13. Démonstration et résultats

### 13.1. Comptes avant traitement

```sql
SELECT * FROM BANK_ACCOUNTS ORDER BY ID;
```

![Comptes initiaux](Screenshots/03-initial-bank-accounts.png)

| Compte | Solde initial |
|---|---:|
| 1 | 10 000,00 |
| 2 | 20 000,00 |
| Total | 30 000,00 |

### 13.2. Déclenchement du Job via REST

![Exécution REST](Screenshots/04-rest-job-execution.png)

Le Job se termine avec le statut `COMPLETED`.

### 13.3. Comptes après traitement

![Comptes après traitement](Screenshots/05-updated-bank-accounts.png)

| Compte | Solde initial | Crédits | Débits | Solde final |
|---|---:|---:|---:|---:|
| 1 | 10 000 | 1 500 | 750 | 10 750 |
| 2 | 20 000 | 2 750 | 1 000 | 21 750 |
| Total | 30 000 | 4 250 | 1 750 | 32 500 |

Les soldes sont correctement mis à jour selon les opérations de débit et de crédit.

### 13.4. Transactions enregistrées

```sql
SELECT * FROM ACCOUNT_TRANSACTIONS ORDER BY ID;
```

![Transactions enregistrées](Screenshots/06-persisted-transactions.png)

Les six transactions du fichier CSV sont enregistrées dans la base de données.

### 13.5. Exécution des Steps

```sql
SELECT STEP_EXECUTION_ID,
       STEP_NAME,
       STATUS,
       READ_COUNT,
       WRITE_COUNT,
       START_TIME,
       END_TIME
FROM BATCH_STEP_EXECUTION
ORDER BY STEP_EXECUTION_ID;
```

![Exécution des Steps](Screenshots/07-parallel-step-execution.png)

| Step | Statut | Read Count | Write Count |
|---|---|---:|---:|
| startStep | COMPLETED | 0 | 0 |
| transactionStep | COMPLETED | 6 | 6 |
| statisticsStep | COMPLETED | 0 | 0 |
| auditStep | COMPLETED | 0 | 0 |
| endStep | COMPLETED | 0 | 0 |

L'ordre des deux Steps parallèles peut varier selon leur exécution.

### 13.6. Statistiques et audit

![Statistiques et threads parallèles](Screenshots/08-parallel-thread-logs.png)

Résultats attendus :

| Indicateur | Valeur |
|---|---:|
| Nombre de transactions | 6 |
| Total des crédits | 4 250,00 |
| Total des débits | 1 750,00 |
| Nombre de comptes | 2 |
| Solde bancaire global | 32 500,00 |
| Comptes avec solde négatif | 0 |

Les noms des threads dans les logs permettent de vérifier l'utilisation de threads distincts pour les deux Flows.

## 14. Tests fonctionnels

### 14.1. Test de non-duplication

Le Job est exécuté une deuxième fois sans redémarrer l'application.

![Test de non-duplication](Screenshots/09-duplicate-transaction-test.png)

| Indicateur | Première exécution | Deuxième exécution |
|---|---:|---:|
| Solde compte 1 | 10 750 | 10 750 |
| Solde compte 2 | 21 750 | 21 750 |
| Transactions | 6 | 6 |

Le Writer vérifie l'existence de chaque identifiant avant de traiter la transaction.

Ce mécanisme évite le retraitement des transactions déjà enregistrées lors des exécutions successives.

### 14.2. Test d'une transaction invalide

Une transaction associée au compte inexistant 99 est introduite temporairement dans le fichier CSV.

```csv
transactionId,accountId,amount,type
TX001,1,1500.00,CREDIT
TX007,99,500.00,CREDIT
```

![Rejet d'une transaction invalide](Screenshots/10-invalid-transaction-test.png)

Résultat :

- Statut du Job : FAILED.
- Solde du compte 1 : 10 000,00.
- Solde du compte 2 : 20 000,00.
- Nombre de transactions enregistrées : 0.

Le Processor rejette la transaction invalide avant l'écriture du Chunk.

Le fichier CSV original est restauré après le test.

### 14.3. Synthèse des tests manuels

| Scénario | Résultat |
|---|---|
| Traitement des six transactions valides | Réussi |
| Calcul des nouveaux soldes | Réussi |
| Persistance des transactions | Réussi |
| Exécution des Tasklets | Réussi |
| Exécution des Flows parallèles | Réussi |
| Non-duplication des transactions | Réussi |
| Compte bancaire inexistant | Rejeté |
| Montant négatif | Rejeté |
| Identifiant de transaction vide | Rejeté |
| Type de transaction invalide | Rejeté |

## 15. Validation finale Maven

```bash
mvn clean verify
```

![Validation Maven](Screenshots/11-maven-build-success.png)

Résultats :

| Indicateur | Résultat |
|---|---|
| Compilation | BUILD SUCCESS |
| Fichiers Java compilés | 17 |
| Tests automatisés exécutés | 1 |
| Échecs | 0 |
| Erreurs | 0 |
| Tests ignorés | 0 |
| Génération du JAR | Réussie |

Le test automatisé vérifie le chargement du contexte Spring.

Les scénarios métier sont vérifiés manuellement à travers les API REST, les logs et la console H2.

## 16. Bilan des fonctionnalités

- [x] Configuration Spring Boot 4.
- [x] Configuration Spring Batch 6.
- [x] Entités JPA.
- [x] Repositories.
- [x] Initialisation des comptes bancaires.
- [x] Lecture du fichier CSV.
- [x] Validation des transactions.
- [x] Traitement par Chunk.
- [x] Calcul des soldes bancaires.
- [x] Persistance des transactions.
- [x] Déclenchement REST via JobOperator.
- [x] Protection contre les doublons lors des exécutions successives.
- [x] Tasklets séquentiels.
- [x] Flows parallèles.
- [x] Statistiques et audit.
- [x] Tests fonctionnels manuels.
- [x] Validation Maven.
- [x] Documentation et captures d'écran.

## 17. Limites et perspectives

Ce projet constitue une implémentation pédagogique de Spring Batch.

Des améliorations peuvent être envisagées :

- Utilisation d'une base de données persistante comme PostgreSQL.
- Ajout de tests automatisés métier et d'intégration.
- Gestion avancée des erreurs avec Skip et Retry.
- Gestion des exécutions concurrentes du Job.
- Mise en place d'une stratégie de gestion des soldes insuffisants.
- Planification automatique des traitements.
- Supervision des Jobs et des Steps.
- Sécurisation des API REST.

## 18. Conclusion

Cette activité pratique a permis de mettre en œuvre les principaux concepts de Spring Batch, notamment la lecture de fichiers CSV, la validation des données, le traitement par Chunk, la persistance JPA, les Tasklets et les Flows parallèles.

Les résultats obtenus démontrent le fonctionnement du traitement bancaire et la cohérence des soldes calculés.

## 19. Références

- [Documentation Spring Batch](https://docs.spring.io/spring-batch/reference/)
- [Documentation Spring Boot](https://docs.spring.io/spring-boot/)
- [Documentation Spring Data JPA](https://docs.spring.io/spring-data/jpa/reference/)
- [Documentation H2 Database](https://www.h2database.com/)
- [Support vidéo du professeur Mohamed Youssfi](https://www.youtube.com/watch?v=VI5mHh8bBnY)

---

**Réalisé par Mohamed Yawina**

EMSI Maârif — Casablanca

Année universitaire 2026-2027
