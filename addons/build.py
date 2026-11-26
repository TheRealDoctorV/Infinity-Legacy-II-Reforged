"""Build a Reforged addon against a local Minecraft 1.21.1 / NeoForge 21.1.265 installation."""

import argparse
import json
import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import zipfile


ADDONS = Path(__file__).resolve().parent
NEOFORGE = '21.1.265'
MINECRAFT = '1.21.1'


def classpath(install, mods, own_jar, scratch):
    libraries = install / 'libraries'
    neo = libraries / f'net/neoforged/neoforge/{NEOFORGE}'
    base = [neo / f'neoforge-{NEOFORGE}-client.jar',
            libraries / 'net/minecraft/client/1.21.1-20240808.144430/client-1.21.1-20240808.144430-srg.jar',
            neo / f'neoforge-{NEOFORGE}-universal.jar']
    for jar in base:
        if not jar.is_file():
            raise FileNotFoundError(jar)

    for version in (f'neoforge-{NEOFORGE}', MINECRAFT):
        metadata = install / 'versions' / version / f'{version}.json'
        for entry in json.loads(metadata.read_bytes())['libraries']:
            relative = entry.get('downloads', {}).get('artifact', {}).get('path')
            if relative and (libraries / relative).is_file():
                base.append(libraries / relative)

    installed = sorted(path for path in mods.iterdir()
                       if path.is_file() and path.suffix == '.jar' and path.name != own_jar)
    # NeoForge loads bundled dependencies at runtime. javac needs their files
    # on its classpath, so read the bundled JARs into this build's scratch space.
    pending = [*base[:3], *installed]
    bundled = []
    for jar in pending:
        with zipfile.ZipFile(jar) as archive:
            for entry in archive.namelist():
                if entry.startswith('META-INF/jarjar/') and entry.endswith('.jar'):
                    library = scratch / f'embedded-{len(bundled)}.jar'
                    library.write_bytes(archive.read(entry))
                    bundled.append(library)
                    pending.append(library)
    return list(dict.fromkeys([*base, *installed, *bundled]))


def build(module, install, mods, javac, output):
    info = json.loads((module / 'module.json').read_bytes())
    sources = sorted((module / 'src').rglob('*.java'))
    if not sources:
        raise ValueError(f'No Java source in {module.name}')
    with tempfile.TemporaryDirectory(prefix='reforged-addon-') as directory:
        scratch = Path(directory)
        classes = scratch / 'classes'
        cp = classpath(install, mods, info['jar'], scratch)
        options = ['--release', '21', '-encoding', 'UTF-8', '-proc:none', '-classpath',
                   os.pathsep.join(map(str, cp)), '-d', str(classes), *map(str, sources)]
        args = scratch / 'javac.args'
        args.write_text('\n'.join(f'"{arg.replace(chr(92), "/")}"' for arg in options), encoding='utf-8')
        subprocess.run([javac, '@' + str(args)], check=True)

        output.mkdir(parents=True, exist_ok=True)
        staged = scratch / info['jar']
        with zipfile.ZipFile(staged, 'w', zipfile.ZIP_DEFLATED) as archive:
            for folder in (classes, module / 'resources'):
                for path in sorted(folder.rglob('*')):
                    if path.is_file():
                        archive.write(path, path.relative_to(folder).as_posix())
        final = output / info['jar']
        shutil.copyfile(staged, final)
        return final


def main():
    modules = {path.parent.name: path.parent for path in ADDONS.glob('*/module.json')}
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('module', choices=sorted(modules))
    parser.add_argument('--install-dir', type=Path, required=True, help='Launcher Install folder containing libraries and versions')
    parser.add_argument('--mods-dir', type=Path, required=True, help='Folder containing the local mod dependencies')
    parser.add_argument('--java-home', type=Path, default=os.environ.get('JAVA_HOME'), help='Java 21 JDK folder')
    parser.add_argument('--output-dir', type=Path, default=ADDONS / 'dist')
    args = parser.parse_args()
    javac = str(args.java_home.resolve() / 'bin' / ('javac.exe' if os.name == 'nt' else 'javac')) if args.java_home else shutil.which('javac')
    if not javac or not Path(javac).is_file():
        parser.error('Set --java-home to a Java 21 JDK or add its javac to PATH.')
    print(build(modules[args.module], args.install_dir.resolve(), args.mods_dir.resolve(), javac, args.output_dir.resolve()))


if __name__ == '__main__':
    main()
