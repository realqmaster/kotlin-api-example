# Costituzione del Progetto: Kotlin API Reference (Ktor CRUD)

**Versione:** 1.0.0  
**Data di ratifica:** TODO(RATIFICATION_DATE)  
**Ultima modifica:** 2026-01-22

---

## 1. Principi Fondamentali

### 1.1 Kotlin Idiomatico
Il codice deve seguire le convenzioni e gli standard idiomatici di Kotlin, privilegiando la chiarezza, la concisione e la sicurezza dei tipi.

### 1.2 Architettura Ktor Pulita
Separazione netta tra routing, servizi, modelli e repository. Ogni livello deve essere testabile e facilmente sostituibile.

### 1.3 Test-First e Copertura
Ogni endpoint CRUD deve essere coperto da test unitari e di integrazione. La copertura minima accettabile è il 90%.

### 1.4 Gestione Errori e Logging
Gestione centralizzata delle eccezioni e logging strutturato tramite SLF4J. Gli errori devono essere restituiti in modo consistente e documentato.

### 1.5 Documentazione e Semplicità
Ogni API deve essere documentata tramite KDoc e OpenAPI. Evitare overengineering e mantenere il codice semplice e leggibile.

---

## 2. Requisiti Tecnologici
- **Linguaggio:** Kotlin (JVM)
- **Framework:** Ktor
- **Testing:** Kotest o JUnit
- **Logging:** SLF4J
- **Documentazione:** OpenAPI (Swagger)

---

## 3. Flusso di Sviluppo
- Ogni modifica deve essere proposta tramite Pull Request (PR).
- È obbligatoria la code review da almeno un altro membro.
- CI pipeline: lint, test, verifica copertura.
- Merge consentito solo se tutti i principi sono rispettati.

---

## 4. Governance
- Le modifiche alla costituzione avvengono tramite PR dedicata e revisione obbligatoria.
- Versionamento semantico della costituzione.
- Revisione periodica della compliance ai principi (almeno ogni 6 mesi).

---

## 5. Versionamento
- **Versione attuale:** 1.0.0
- **Data ratifica:** TODO(RATIFICATION_DATE)
- **Ultima modifica:** 2026-01-22

---

## 6. Note
- La costituzione è un documento vivo e può essere aggiornata per riflettere nuove best practice o esigenze del team.
- La data di ratifica originale deve essere inserita appena disponibile.
