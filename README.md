# APKScope

[![CI](https://github.com/srktnc/apkscope/actions/workflows/ci.yml/badge.svg)](https://github.com/srktnc/apkscope/actions/workflows/ci.yml) · **[Interactive demo](https://srktnc.github.io/apkscope/)** · [Download](https://github.com/srktnc/apkscope/releases/latest) · [MIT](LICENSE)

Inspect compressed APK size, file groups and native libraries without unpacking the archive.

## Package installation

For a Java 17+ project, use the author-hosted Maven repository with Gradle Kotlin DSL.

```kotlin
repositories {
    maven {
        url = uri("https://srktnc.github.io/homebrew-packages/maven/")
        content { includeGroup("io.github.srktnc") }
    }
}
dependencies { implementation("io.github.srktnc:apkscope:0.1.0") }
```

With [Homebrew](https://github.com/srktnc/homebrew-packages#homebrew), review the [formula](https://github.com/srktnc/homebrew-packages/blob/main/Formula/apkscope.rb) before trusting it.

```sh
brew tap srktnc/packages
brew trust --formula srktnc/packages/apkscope
brew install srktnc/packages/apkscope
```

## Inspect a build

Use Java 17 or newer. Download `srktnc-apkscope.jar` and run

```sh
java -jar srktnc-apkscope.jar app.apk size-report.html
java -jar srktnc-apkscope.jar app.apk size-report.json
```

Open the HTML locally to explore the treemap or import the JSON into the demo. Without a second argument, the command prints JSON. Use new file names. A read or write error returns 2.

## Interpret the numbers

APK size includes the ZIP container and signing data. Compressed entry sizes exclude those costs. Unpacked totals use sizes recorded in the archive. Native libraries are grouped by ABI so you can compare packaged architectures.

This reads the ZIP directory and checks for AndroidManifest.xml. It does not extract files, verify signatures or estimate Play Store delivery size. Use one APK at a time.

Call `io.github.srktnc.ApkScope.inspect(Path)` from a Java project to get an immutable report. Building requires a full JDK and Bash.


## Verification

```sh
bash build.sh
```

[Examples](examples/) · [Contributing](CONTRIBUTING.md) · [Changes](CHANGELOG.md)
