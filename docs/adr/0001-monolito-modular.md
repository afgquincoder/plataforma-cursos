# ADR 0001: Monolito modular con Spring Boot y Angular

- **Estado:** aceptada (2026-12-14)

## Contexto
Plataforma nueva, un solo desarrollador, hosting gratuito (una instancia de 512 MB) y la necesidad de que el código sirva también como ejemplo de buenas prácticas para la propia ruta (Java + Angular).

## Decisión
Un **monolito modular**: una sola API Spring Boot 4 (Java 21) organizada por funcionalidades (`auth`, `catalog`, `learning`, `evaluation`, `projects`), PostgreSQL con migraciones Flyway, y un SPA en Angular 22 (componentes standalone y signals).

## Alternativas
- **Microservicios:** más costo operativo, más memoria y más puntos de falla sin beneficio a esta escala.
- **Next.js/Node full stack:** más simple de desplegar, pero no coincide con el stack que se enseña.

## Consecuencias
- Despliegue simple y barato; transacciones locales.
- Los módulos tienen fronteras claras, por lo que se podrían extraer servicios más adelante si hiciera falta.
