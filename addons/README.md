# Reforged addon source

The [addon inventory](../docs/REFORGED-ADDONS.md) links to the source and documentation for the 26 Reforged modules in the development client. Each module describes the behavior it adds or changes and lists its declared dependencies. The source targets Minecraft 1.21.1 and NeoForge 21.1.265.

## Build an addon

Use Python 3.11 or newer, JDK 21, and a local launcher installation with the matching Minecraft and NeoForge libraries. Supply a `mods` directory with the dependencies from the development pack. Follow each upstream project's distribution terms when obtaining them.

```sh
python addons/build.py compact-mekanism-fix --install-dir "<launcher>/Install" --mods-dir "<instance>/mods" --java-home "<jdk-21>"
```

Replace `compact-mekanism-fix` with the module folder you want to build. `--java-home` can be omitted when `JAVA_HOME` points to JDK 21 or its `javac` is on `PATH`. Built JARs go to `addons/dist/` by default and can be redirected with `--output-dir`. [MFM Automation](mfm-automation) keeps its own build script.

## Verification and licensing

The [source snapshot record](../docs/addon-source-snapshot.json) lists the reference JAR hashes, file entry counts and comparison result for each module. The rebuild checks compare class files and packaged resources against the development client. For some classes, the Java compiler generated different synthetic names, method order or debug information. Those classes were also compared as compiled instructions.

License terms are listed in each module and summarized in the [repository licensing notes](../LICENSE.md). Mods referenced by our integrations retain their own licenses.
