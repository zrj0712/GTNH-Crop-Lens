"""Verify the archived release, rebuilt JAR entries and optionally the installed client."""

import argparse
import hashlib
from pathlib import Path
from zipfile import ZipFile


def digest(file):
    return hashlib.sha256(file.read_bytes()).hexdigest()


def contents(file):
    with ZipFile(file) as jar:
        entries = {item.filename: jar.read(item) for item in jar.infolist()}
        if len(entries) != len(jar.infolist()):
            raise SystemExit(f"Duplicate ZIP entries in {file}")
        return entries


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--version", default="1.6.0")
    parser.add_argument("--mods", type=Path, help="Also check the installed mod in this directory")
    args = parser.parse_args()
    root = Path(__file__).resolve().parents[1]
    release = root / "releases" / args.version
    manifest = (release / "SHA256SUMS.txt").read_text(encoding="ascii").splitlines()
    hashes = {name: value for value, name in (line.split() for line in manifest)}
    stem = f"GTNHCropLens-2.8.x-{args.version}"
    for name in (stem + ".jar", stem + "-sources.jar"):
        original = release / name
        if digest(original) != hashes[name]:
            raise SystemExit(f"Release SHA-256 mismatch: {name}")
        reference = contents(original)
        rebuilt = contents(root / "build" / "libs" / name)
        different = sorted(key for key in reference.keys() | rebuilt.keys()
                           if reference.get(key) != rebuilt.get(key))
        if different:
            raise SystemExit(f"{name} differs: {different}")
        print(f"OK {name}: release SHA-256 and {len(reference)} rebuilt entries")
    if args.mods:
        installed = args.mods / (stem + ".jar")
        if digest(installed) != hashes[installed.name]:
            raise SystemExit(f"Installed SHA-256 mismatch: {installed}")
        print(f"OK installed {installed.name}: {hashes[installed.name]}")


if __name__ == "__main__":
    main()
