# IL2:Reforged MFM Automation

Source for **Reforged MFM Automation 1.0.1**, maintained by TheRealDoctorV. It adds the Foam Extractor and Amanita Infusion Controller integrations used by the development pack.

## Exact build baseline

- Java JDK 21
- Python 3.11 or newer
- Minecraft 1.21.1
- NeoForge 21.1.265
- [Minimum for Maximum](https://www.curseforge.com/minecraft/mc-mods/minimum-for-maximum) 4.0.0
- [Thaumaturge](https://www.curseforge.com/minecraft/mc-mods/thaumaturge) 1.1.0 for NeoForge 1.21.1

The build script compiles against an existing launcher installation containing the NeoForge/Minecraft libraries. It does not download or redistribute them. Use a licensed Minecraft installation with these versions installed.

```sh
python build.py --install-dir "<minecraft-launcher-root>/Install" --mods-dir "<instance>/mods" --java-home "<jdk-21>"
```

`--install-dir` must contain `libraries/` and `versions/`. The NeoForge and Minecraft version JSON files must exist in `versions/neoforge-21.1.265/` and `versions/1.21.1/`. The two mod dependencies must be present in `--mods-dir` with their original JAR names. `--java-home` may be omitted when `JAVA_HOME` points to JDK 21.

Output is written to `dist/`. Build results and local classpaths are ignored by Git. This script preserves the existing production compilation approach; a standalone Gradle development environment is not provided yet.

The addon is required on both client and server when used. The rest of the Reforged pack and the addon dependencies are not bundled here. Follow their own licenses when obtaining them.

## License

This addon module is MIT-licensed; see [LICENSE](LICENSE). This does not license the parent modpack or the mods it integrates with.
