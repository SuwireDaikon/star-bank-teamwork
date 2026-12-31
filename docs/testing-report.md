# Отчёт по задаче #18

Задача `#18` закрыта юнит-тестами в ветке `test/recommendation-logic`, оформлен PR `#21` (`test(#18): add unit tests for rules, RecommendationService and Rule`, `Closes #18`), в `#18` оставлен комментарий со ссылкой на PR и баг-репорт `#20`.

- **Тесты:** `SimpleCreditRuleTest` (15/15), `RecommendationServiceTest` (13/13), `RuleTest` (динамические правила / `QueryTypes`)
- **Изменения:** только `src/test`, код в `src/main`, `pom.xml` и `mvnw` не трогали; локальный `smoke_rules.sh` удалён, дерево чистое
- **Известный блокер:** падение запуска контекста / `DemoApplicationTests` на PostgreSQL/Liquibase вынесено в `#20`

* **issue#20** решена фиксом fix/postgres-liquibase-auth-20.