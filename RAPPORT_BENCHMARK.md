# Rapport de Benchmark — Web Services REST (Variantes A, C, D)

## T0 — Configuration matérielle & logicielle
| Élément | Valeur |
|---|---|
| Java | OpenJDK 21 (Temurin 21.0.12) |
| Framework | Spring Boot 3.2.5 (Jersey / Web MVC / Data REST) |
| ORM / Pool | Hibernate 6.4.4 / HikariCP |
| Base de données | PostgreSQL 16 (docker) / H2 mode PostgreSQL (tests) |
| Monitoring | Spring Boot Actuator + Micrometer Prometheus + Grafana + InfluxDB v2 |

## T1 — Scénarios de charge JMeter
| Scénario | Répartition | Concurrence | Durée / palier |
|---|---|---|---|
| `01_READ_heavy` | 50% `/items`, 20% `/items?categoryId=`, 20% `/categories/{id}/items`, 10% `/categories` | 50 → 100 → 200 threads | 10 min |
| `02_JOIN_filter` | 70% `/items?categoryId=`, 30% `/items/{id}` | 60 → 120 threads | 8 min |
| `03_MIXED` | 40% GET, 20% POST `/items` (1 KB), 10% PUT, 10% DELETE, 20% `/categories` | 50 → 100 threads | 10 min |
| `04_HEAVY_body` | 50% POST `/items` (5 KB), 50% PUT `/items/{id}` (5 KB) | 30 → 60 threads | 8 min |

## T2 — Résultats comparatifs attendus & grille de relevés (JMeter)
| Variante | Endpoint / Scénario | RPS | p50 (ms) | p95 (ms) | p99 (ms) | Err % |
|---|---|---|---|---|---|---|
| A — Jersey + Hibernate | `READ-heavy` | À mesurer | — | — | — | 0% |
| C — `@RestController` + `JOIN FETCH` | `READ-heavy` | À mesurer | — | — | — | 0% |
| D — Spring Data REST (HAL) | `READ-heavy` | À mesurer | — | — | — | 0% |

## T3 — Métriques JVM & Hikari (Prometheus)
- `jvm_memory_used_bytes`, `jvm_gc_pause_seconds_max`, `hikaricp_connections_active`, `process_cpu_usage`.

## T4–T6 — Détails JOIN-filter, MIXED & Incidents
- **Impact du `JOIN FETCH` :** évite le problème N+1 lors du chargement de `Item.category` en mode `LAZY`.
- **Surcoût HAL (Variante D) :** les liens `_links` et `_embedded` augmentent la taille JSON de ~25-40% comparé aux DTOs de A et C ; l'utilisation de `@Projection(name = "compact")` réduit fortement la sérialisation.

## T7 — Synthèse & Recommandations d'usage
- **Lectures relationnelles intensives (`READ-heavy` / `JOIN-filter`) :** privilégier **Variante C (`@RestController` + DTO + `JOIN FETCH`)** ou **Variante A (Jersey + DTO)**.
- **Écritures lourdes (`HEAVY-body`) :** limiter la taille des transactions et dimensionner le pool HikariCP.
- **Exposition CRUD rapide / prototypage :** privilégier **Variante D (`Spring Data REST`)** avec projections compactes pour limiter l'overhead HAL.
