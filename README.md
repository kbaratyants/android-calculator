# Калькулятор

Лабораторная 1 ([условие](https://faerytea.name/static/a26t1.md)). Kotlin, Jetpack Compose.

- Считает в `double`, операции выполняются слева направо без приоритетов.
- Состояние хранится в `rememberSaveable` и переживает поворот и смерть процесса.
- Логика лежит в `Calculator.kt` и не зависит от Android, тесты в `CalculatorTest.kt`.

```sh
./gradlew assembleDebug testDebugUnitTest lintDebug
```
