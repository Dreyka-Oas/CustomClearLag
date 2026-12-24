"""Checks what each built jar holds: the mod, OasCore, the icon, complete metadata. usage: jars.py"""
import io, json, pathlib, sys, zipfile
R = pathlib.Path(__file__).resolve().parents[2]
G = dict(l.split("=", 1) for l in (R / "gradle.properties").read_text().splitlines() if "=" in l)
cells = sorted((f.parts[-3], f.parts[-2]) for f in (R / "versions").glob("*/*/gradle.properties"))
good = 0
for loader, mc in cells:
    bad = []
    jar = zipfile.ZipFile(R / f"build/jars/{G['mod_id']}-{loader}-{mc}-{G['mod_version']}.jar")
    names = jar.namelist()
    inside = f"META-INF/{'jars' if loader == 'fabric' else 'jarjar'}/oascore-{loader}-{mc}-{G['oascore_version']}.jar"
    if inside not in names: bad.append("no OasCore")
    elif zipfile.ZipFile(io.BytesIO(jar.read(inside))).testzip(): bad.append("OasCore is damaged")
    if "logo.png" not in names: bad.append("no icon")
    if "LICENSE" not in names: bad.append("no licence")
    file = {"fabric": "fabric.mod.json", "neoforge": "META-INF/neoforge.mods.toml", "forge": "META-INF/mods.toml"}[loader]
    text = jar.read(file).decode()
    if "${" in text: bad.append("metadata not filled")
    for wanted in (G["mod_version"], "Dreyka Oas", "MIT", "logo.png", "patreon.com/DreykaOas", "/issues", "oascore"):
        if wanted not in text: bad.append(f"no {wanted} in the metadata")
    if loader == "fabric":
        meta = json.loads(text)
        if meta["jars"][0]["file"] != inside: bad.append("OasCore not declared")
        if "fabric-api" not in meta["depends"]: bad.append("Fabric API not required")
    elif json.loads(jar.read("META-INF/jarjar/metadata.json"))["jars"][0]["path"] != inside: bad.append("OasCore not declared")
    keys = [set(json.loads(jar.read(f"assets/{G['mod_id']}/lang/{l}.json"))) for l in ("en_us", "fr_fr")]
    if keys[0] != keys[1]: bad.append(f"texts missing in a language: {keys[0] ^ keys[1]}")
    good += not bad
    print("FAIL" if bad else "OK  ", f"{loader}-{mc}", "; ".join(bad))
print(f"{good}/{len(cells)}")
sys.exit(good != len(cells))
