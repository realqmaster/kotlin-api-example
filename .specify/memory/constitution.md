<!--
Sync Impact Report
Version change: (nessuna) → 1.0.0
Principi aggiunti: tutti (nessuno → 5 principi best practice Kotlin/Ktor CRUD)
Sezioni aggiunte: Requisiti Tecnologici, Flusso di Sviluppo
Template verificati: .specify/templates/plan-template.md (✅), .specify/templates/spec-template.md (✅), .specify/templates/tasks-template.md (✅)
TODO: RATIFICATION_DATE da definire (campo lasciato come TODO)
-->

# Kotlin CRUD API Constitution

## Core Principles

### I. Kotlin Idiomatico
Il codice DEVE seguire le convenzioni ufficiali di stile Kotlin (https://kotlinlang.org/docs/coding-conventions.html). 
L'uso di funzioni di estensione, data class, null safety e costrutti idiomatici è OBBLIGATORIO dove applicabile. 
**Razionale**: Garantisce leggibilità, manutenibilità e coerenza tra progetti.

### II. Architettura Ktor Pulita
La struttura del progetto DEVE separare routing, servizi, modelli e repository. 
Ogni livello ha responsabilità chiare e nessuna logica di business va inserita nei controller/routing. 
**Razionale**: Favorisce testabilità, riuso e scalabilità.

### III. Test-First e Copertura
Ogni endpoint CRUD DEVE essere coperto da test unitari e di integrazione. 
I test DEVONO essere scritti PRIMA dell'implementazione (TDD raccomandato). 
**Razionale**: Riduce regressioni e garantisce qualità continua.

### IV. Gestione Errori e Logging
La gestione delle eccezioni DEVE essere centralizzata. 
Il logging DEVE essere strutturato e includere informazioni utili per il debug. 
**Razionale**: Migliora la diagnosi dei problemi e la sicurezza.

### V. Documentazione e Semplicità
Ogni endpoint DEVE essere documentato tramite KDoc e OpenAPI. 
Il codice DEVE evitare overengineering e privilegiare soluzioni semplici e chiare. 
**Razionale**: Facilita onboarding, interoperabilità e manutenzione.

## Requisiti Tecnologici
- Linguaggio: Kotlin (ultima LTS supportata)
- Framework: Ktor
- Testing: Kotest o JUnit
- Logging: SLF4J o equivalente
- Documentazione API: OpenAPI (Swagger)
- Versionamento: SemVer per API e codice

## Flusso di Sviluppo
- Ogni modifica DEVE essere sottoposta a code review.
- CI obbligatoria: lint, test, build.
- Merge consentito SOLO se tutti i principi sono rispettati.
- Violazioni DEVONO essere documentate e giustificate nel piano di implementazione.

## Governance
- La costituzione ha priorità su ogni altra pratica di sviluppo.
- Ogni modifica DEVE essere proposta tramite pull request e approvata da almeno un revisore.
- Ogni modifica DEVE aggiornare la versione secondo SemVer:
  - MAJOR: Cambiamenti incompatibili o rimozione/riformulazione di principi.
  - MINOR: Aggiunta/espansione di principi o sezioni.
  - PATCH: Chiarimenti, correzioni di refusi, miglioramenti non semantici.
- La compliance review DEVE essere effettuata almeno una volta per release.
- Data di ratifica originale: TODO(RATIFICATION_DATE): Data da definire.

**Version**: 1.0.0 | **Ratified**: TODO(RATIFICATION_DATE) | **Last Amended**: 2026-01-22
