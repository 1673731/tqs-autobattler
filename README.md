# TQS Autobattler

Pràctica 1 de Test i Qualitat del Software (2026-2027).

Joc d'estratègia "auto-battler" per torns: el jugador compra unitats a la botiga,
les col·loca en un tauler de 4x7 i lluiten automàticament contra un rival.

## Arquitectura
Model-Vista-Controlador:
- `model`: lògica del joc (unitats, tauler, jugador, botiga, sinergies, combat).
- `controller`: coordina les rondes de joc.
- `view`: vista de consola.

## Com executar
```
mvn verify        # tests + checkstyle + cobertura (target/site/jacoco/index.html)
mvn exec:java     # executa el joc
```
