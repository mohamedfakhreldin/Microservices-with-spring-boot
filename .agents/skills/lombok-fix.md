---
name: lombok-fix
description: Instructs the agent how to explicitly sync Lombok dependencies and annotation processors.
---
- Always verify that the `maven-compiler-plugin` includes the `<version>${lombok.version}</version>` tag within the `<annotationProcessorPaths>`.
- If a method like `getMobileNumber()` throws a missing symbol error, do not write a manual getter. Instead, trigger a terminal execution of `mvn clean compile` to force the local annotation processors to regenerate the Lombok AST elements.
- Ensure the project compiler context maps correctly to Java 25.