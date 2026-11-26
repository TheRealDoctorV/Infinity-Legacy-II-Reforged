"""Build against an existing installation of the exact supported dependencies."""
from pathlib import Path
import argparse
import hashlib
import json
import os
import shutil
import subprocess
import tomllib
import zipfile

ROOT = Path(__file__).resolve().parent


def classpath(install: Path, mods: Path) -> list[Path]:
    libs = install / 'libraries'
    neo = libs / 'net/neoforged/neoforge/21.1.265'
    paths = [
        neo / 'neoforge-21.1.265-client.jar',
        libs / 'net/minecraft/client/1.21.1-20240808.144430/client-1.21.1-20240808.144430-srg.jar',
        neo / 'neoforge-21.1.265-universal.jar',
        mods / 'minformax-4.0.0.jar',
        mods / 'thaumaturge-1.21.1-NeoForge-1.1.0.jar',
    ]
    for version in ['neoforge-21.1.265', '1.21.1']:
        metadata = json.loads((install / 'versions' / version / (version + '.json')).read_bytes())
        for entry in metadata['libraries']:
            artifact = (entry.get('downloads') or {}).get('artifact') or {}
            if artifact.get('path') and (libs / artifact['path']).is_file():
                paths.append(libs / artifact['path'])
    for path in paths:
        if not path.is_file():
            raise FileNotFoundError(f'Required build dependency missing: {path}')
    return list(dict.fromkeys(paths))


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--install-dir', type=Path, required=True)
    parser.add_argument('--mods-dir', type=Path, required=True)
    parser.add_argument('--java-home', type=Path, default=os.environ.get('JAVA_HOME'))
    args = parser.parse_args()
    if args.java_home is None:
        parser.error('Provide --java-home or set JAVA_HOME to JDK 21.')
    javac = args.java_home.resolve() / 'bin' / ('javac.exe' if os.name == 'nt' else 'javac')
    if not javac.is_file():
        parser.error(f'Java compiler not found: {javac}')
    cp = classpath(args.install_dir.resolve(), args.mods_dir.resolve())
    classes = ROOT / 'build/classes'
    if classes.exists():
        if classes.resolve() != (ROOT / 'build' / 'classes').absolute() or ROOT not in classes.resolve().parents:
            raise RuntimeError('Unsafe build cleanup target')
        shutil.rmtree(classes)
    classes.mkdir(parents=True, exist_ok=True)
    arguments = ['--release', '21', '-encoding', 'UTF-8', '-proc:none', '-classpath',
                 os.pathsep.join(str(p) for p in cp), '-d', str(classes)]
    arguments += [str(p) for p in sorted((ROOT / 'src').rglob('*.java'))]
    argsfile = ROOT / 'build/javac.args'
    argsfile.write_text('\n'.join('"' + a.replace('\\', '/') + '"' for a in arguments), encoding='utf-8')
    subprocess.run([str(javac), '@' + str(argsfile)], check=True)
    mod = tomllib.loads((ROOT / 'resources/META-INF/neoforge.mods.toml').read_text(encoding='utf-8'))['mods'][0]
    output = ROOT / 'dist' / (mod['modId'].replace('_', '-') + '-' + mod['version'] + '.jar')
    output.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(output, 'w', zipfile.ZIP_DEFLATED) as jar:
        for folder in [classes, ROOT / 'resources']:
            for file in sorted(folder.rglob('*')):
                if file.is_file():
                    jar.write(file, file.relative_to(folder).as_posix())
    digest = hashlib.sha256(output.read_bytes()).hexdigest()
    (output.parent / 'artifact.json').write_text(json.dumps({
        'artifact': output.name, 'sha256': digest, 'version': mod['version']
    }, indent=2) + '\n', encoding='utf-8')
    print(output)
    print('SHA256', digest)


if __name__ == '__main__':
    main()
