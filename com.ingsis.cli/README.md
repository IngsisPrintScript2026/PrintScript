# Modulo com.ingsis.cli

Entrypoint de línea de comandos (Picocli + REPL). Solo parsea argumentos, abre archivos/stdin y
delega en los services de [`com.ingsis.engine`](../com.ingsis.engine/README.md).

* Main class: `cli.CliEngine`
* Distribución: `./gradlew :com.ingsis.cli:installDist` → `build/install/com.ingsis.cli/bin/com.ingsis.cli`
* Tests sobre Docker: `./gradlew :com.ingsis.cli:containerTest`

No se publica a GitHub Packages: los consumidores (TCK, engine-service) dependen de `com.ingsis.engine`.
