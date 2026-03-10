# Synthetic Data Generation Framework

This is the **demo codebase** for the Medium article  
[*Generate Millions of Synthetic Records With Statistical Fidelity*](docs/medium-article-synthetic-data-framework-banking.md).

## Overview

A two-stage framework that (1) extracts statistical properties from relational data and (2) generates scalable, distribution-aware synthetic datasets. Built with JDBC, Spark, and Java Faker—database-agnostic and fully open-source.

**Stage 1 — Statistical Properties Retriever:** Connects to your source database, inspects tables and columns, runs cardinality and distribution queries, and writes a portable JSON model (`prob-dist.json`).

**Stage 2 — Dataset Generator:** Reads the JSON model and Spark schemas, then generates one Dataset per entity with the desired number of rows, preserving value distributions, cardinalities, and string patterns.

---

## Configuring Your Database Connection

### Source database (Statistical Retriever)

To connect to your own relational source for extracting statistics:

1. **Edit** `StatisticalRetrieverConfig.java`:
   - `jdbcUrl` — your JDBC URL (e.g. `jdbc:postgresql://host:5432/db` or `jdbc:dremio:direct=...`)
   - `databaseName` / `schemaName` — your database and schema
   - `tableNames` / `entityNames` — the list of tables to profile and their logical entity names

2. **Credentials:** Set via environment variables:
   - `DB_USERNAME`
   - `DB_PASSWORD`

3. **Driver:** Add the appropriate JDBC driver dependency to `pom.xml` if using a database other than PostgreSQL (e.g. Dremio driver).

### Target database (ETL load)

The demo uses an **embedded PostgreSQL** by default. To change the target database:

- **Edit** `EtlConfig.java` — `defaults()` sets `dbUsername` and `dbPassword` for the embedded Postgres.
- **Edit** `EtlOrchestrator.java` — replace `EmbeddedPostgres` with your own JDBC URL and credentials when using an external database.

---

## Replacing Schemas With Your Own

1. **Spark schemas:** Place JSON schema files in `src/main/resources/schemas/spark/` following the pattern `{entity}-schema.json` (e.g. `customer-schema.json`, `account-schema.json`). Each file must be a Spark StructType in JSON format (see existing schemas).

2. **Schema pattern:** The base pattern is configured in `EtlConfig.java` — `schemaBasePattern` defaults to `schemas/spark/%s-schema.json`, where `%s` is replaced with the entity name.

3. **Entity names:** The entity names in `prob-dist.json` must match the schema file names (without the `-schema.json` suffix). Example: entity `customer` → `customer-schema.json`.

4. **Statistical model:** Run the **Statistical Retriever** against your source database to produce a new `prob-dist.json` aligned with your entity list and schema. If you already have schemas but no source DB, you can manually create or adapt `prob-dist.json` to match your schema structure.

---

## Running the Demo

```bash
mvn compile exec:java -Dexec.mainClass="streams.examples.App"
```

To run only the Statistical Retriever (requires source DB access):

```bash
mvn compile exec:java -Dexec.mainClass="streams.examples.tools.StatisticalInfoRetriever" -Dexec.args="path/to/prob-dist.json"
```
