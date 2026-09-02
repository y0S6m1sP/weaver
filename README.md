# Weaver

An automated tool that runs CodeQL queries for reachability analysis and calculates risk scores with OSV, NVD, and Maven Central.

### Build

This project is not tested in production and is only recommended to run on the development version. JBR 21 is required by Jewel. If you are using IntelliJ IDEA, you can easily download it from the SDK settings.

Before

```shell
  ./gradlew :composeApp:run
```

Run tools setup first

```shell
  ./gradlew setupExternalTools
 ```

### QL Queries

1. Download the specific queries from https://github.com/y0S6m1sP/weaver-codeql-queries.
2. Copy all queries under the `/queries` folder (except `*.yml` files) and put them into `weaver/composeApp/src/jvmMain/resources/scripts/reachability`.

Updating `manifest.txt` is required when adding new queries.