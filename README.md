# Étude de cas – Benchmark de performances des Web Services REST

Comparaison de trois implémentations Java/Spring Boot sur le même modèle relationnel (`Category` 1..* `Item`) :

- **Variante A** (`variant-a-jersey-hibernate`, port `8081`) : JAX-RS / Jersey + Hibernate JPA
- **Variante C** (`variant-c-spring-restcontroller`, port `8082`) : Spring Boot `@RestController` + JPA (`JOIN FETCH`)
- **Variante D** (`variant-d-spring-data-rest`, port `8083`) : Spring Data REST (HAL) + Projections

## Endpoints communs
- `GET /categories?page=&size=`, `GET /categories/{id}`, `POST /categories`, `PUT /categories/{id}`, `DELETE /categories/{id}`
- `GET /items?page=&size=`, `GET /items/{id}`, `GET /items?categoryId=...`, `POST /items`, `PUT /items/{id}`, `DELETE /items/{id}`
- `GET /categories/{id}/items`

## Lancement & Benchmark
1. Démarrer l'infrastructure (`monitoring/docker-compose.yml`) ou exécuter en profil `h2` / `postgres`.
2. Générer le jeu de données CSV/JSON : `python scripts/generate_dataset.py`.
3. Exécuter les plans JMeter dans `jmeter/` (`01_read_heavy.jmx`, `02_join_filter.jmx`, `03_mixed.jmx`, `04_heavy_body.jmx`).
4. Consulter l'analyse et les tableaux T0–T7 dans `RAPPORT_BENCHMARK.md`.

## Capture d'écran d'exécution

Commande exécutée : `.\mvnw.cmd test (Variantes A, C, D)`

![Capture d'exécution - etude-de-cas-benchmark-rest](screenshots/execution.png)
