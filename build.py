"""Build Goety Relics from stable Java 17 sources and static Forge resources."""
from pathlib import Path
import argparse, hashlib, json, os, re, shutil, subprocess, tempfile, tomllib, zipfile

root = Path(__file__).resolve().parent
src = root / "src/main"
parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument("--mods", type=Path, help="Minecraft instance mods directory")
parser.add_argument("--libraries", type=Path, help="Forge launcher libraries directory")
parser.add_argument("--output", type=Path, help="Output JAR path")
mode = parser.add_mutually_exclusive_group()
mode.add_argument("--compile", action="store_true", help="Compile without packaging")
mode.add_argument("--test-only", action="store_true", help="Run standalone Java tests without Forge")
mode.add_argument("--resources-only", action="store_true", help="Check assets and recipes without Forge")
args = parser.parse_args()
if not __debug__:
    parser.error("Run Python without -O so validation is enabled.")
local = root / "build.local.toml"
config = tomllib.loads(local.read_text("utf-8-sig")) if local.exists() else {}
javac = config.get("javac") or shutil.which("javac")
if not javac and not args.resources_only:
    parser.error("Add a JDK 17+ to PATH or set javac in build.local.toml.")
compiler = [javac, "-J-Duser.language=en", "--release", "17", "-encoding", "UTF-8", "-proc:none"]
if args.test_only:
    java = Path(javac).with_name("java.exe" if os.name == "nt" else "java")
    sources = [src / "java/goetyrelics" / (name + ".java")
               for name in ("ArmyHealth", "FusionRules", "Mustering", "AstralDrape", "ItemIds")]
    checks = sorted((root / "tests").glob("Check*.java"))
    assert checks
    with tempfile.TemporaryDirectory(prefix="GoetyRelics-tests-") as tmp:
        subprocess.run([*compiler, "-d", tmp, *sources, *checks], check=True)
        for test in checks:
            subprocess.run([java, "-ea", "-cp", tmp, "goetyrelics." + test.stem], check=True)
    raise SystemExit(0)

if not args.resources_only:
    mods = args.mods or config.get("mods")
    libs = args.libraries or config.get("libraries")
    if not mods or not libs:
        parser.error("Provide --mods and --libraries or set both in build.local.toml.")
    mods, libs = Path(mods), Path(libs)
    cp = []
    for line in (root / "libraries.txt").read_text("utf-8").splitlines():
        if line and not line.startswith("#"):
            lib = libs / line
            if not lib.is_file():
                raise FileNotFoundError(lib)
            cp.append(str(lib))
    for pattern in ("*goety-2.5*.jar", "curios-forge*.jar", "*goeticlegacy*.jar","*goety_ladder*.jar","*twilightforest-1.20*.jar"):
        matches = list(mods.glob(pattern))
        if len(matches) != 1:
            raise RuntimeError((pattern, matches))
        cp.append(str(matches[0]))
resources = src / "resources"
files = {f.relative_to(resources).as_posix(): f.read_bytes() for f in resources.rglob("*") if f.is_file()}
meta = tomllib.loads(files["META-INF/mods.toml"].decode())
assert meta["license"] == "MIT"
files["META-INF/LICENSE"] = (root / "LICENSE").read_bytes()
assert files["META-INF/LICENSE"].startswith(b"MIT License")
mod = meta["mods"][0]
assert mod["modId"] == "goetyrelics"
manifest = "META-INF/MANIFEST.MF"
expected = ("Manifest-Version: 1.0\r\n"
            f"Implementation-Title: {mod['modId']}\r\n"
            f"Implementation-Version: {mod['version']}\r\n"
            "MixinConfigs: goetyrelics.mixins.json\r\n\r\n").encode()
if files[manifest].replace(b"${version}", mod["version"].encode()).replace(b"\r\n", b"\n") != expected.replace(b"\r\n", b"\n"):
    raise ValueError("Invalid JAR manifest, version or mixin config")
files[manifest] = expected
assert files[mod["logoFile"]][:8] == b"\x89PNG\r\n\x1a\n"
default = f"build/libs/goetyrelics-forge-1.20.1-{mod['version']}.jar"
out = args.output or root / config.get("output", default)
if out.suffix.lower() != ".jar":
    parser.error("Expected a .jar output path")
if not args.resources_only:
    with tempfile.TemporaryDirectory(prefix="GoetyRelics-") as tmp:
        subprocess.run([*compiler, "-cp", os.pathsep.join(cp), "-d", tmp,
                        *sorted((src/"java").rglob("*.java"))], check=True)
        if args.compile:
            raise SystemExit(0)
        for f in Path(tmp).rglob("*.class"):
            files[f.relative_to(tmp).as_posix()] = f.read_bytes()
def read(n):
    return json.loads(files[n])
for n,b in files.items():
    if n.endswith(".json"):
        json.loads(b)
    assert "moonrelics" not in n and b"moonrelics" not in b.lower(),n
    if n.endswith(".class"):
        assert all(a not in b for a in (b"dev/latvian/",b"com/k1sak1/",b"net/v_black_cat/")),n
mixins = read("goetyrelics.mixins.json")
declarations = {name for f in (src / "java/goetyrelics/mixin").glob("*.java")
                for name in re.findall(r"\b(?:class|interface)\s+(\w+)", f.read_text("utf8"))}
for k in mixins["mixins"] + mixins.get("client", []):
    assert k in declarations, k
    if not args.resources_only:
        assert "goetyrelics/mixin/"+k+".class" in files
recipes={Path(n).stem:read(n) for n in files if n.startswith("data/goetyrelics/recipes/")}
optional = dict.fromkeys("veil eclipse caldera barrage skip".split(),"goetyawaken")
optional["heart"]="goetydelight"
optional.update(requiem="goeticlegacy",balance="goeticlegacy",bane="goety_ladder",prison="goety_revelation",wings="goety_revelation")
paths = dict(re.findall(r'Map.entry\("(\w+)", "(\w+)"\)', (src/"java/goetyrelics/ItemIds.java").read_text("utf8")))
keys = {path:key for key,path in paths.items()}
assert len(recipes)==len(keys)==32 and recipes.keys()==paths.keys()
tab=(src/"java/goetyrelics/GoetyRelics.java").read_text("utf8").split("for(String key:List.of(",1)[1].split("))",1)[0]
order=json.loads("["+tab+"]")
assert set(order)==set(recipes) and len(order)==len(recipes)
slots=set()
for n in files:
    if not n.startswith("data/curios/tags/items/"):
        continue
    for v in read(n)["values"]:
        val=v if isinstance(v,str) else v["id"]
        name=keys[val.split(":")[1]]
        assert v==({"id":val,"required":False} if name in optional else val)
        slots.add(name)
assert slots==recipes.keys()
for key,d in recipes.items():
    dep=optional.get(key)
    assert d.get("conditions",[])==([{"type":"forge:mod_loaded","modid":dep}] if dep else [])
    assert d["result"]["item"]=="goetyrelics:"+paths[key]
    if key=="heart":
        assert d["activation_item"]=={"item":"minecraft:enchanted_golden_apple"}
        assert d["ingredients"]==[{"tag":"farmersdelight:feasts"}]*3+[{"item":"goety:magic_fabric"}]
    for ingredient in [d["activation_item"],*d["ingredients"]]:
        if "tag" in ingredient:
            assert key=="heart" and ingredient=={"tag":"farmersdelight:feasts"}
            continue
        ns,id=ingredient["item"].split(":")
        assert ns in ("minecraft","goety","goetyrelics",dep)
        if ns=="goetyrelics":
            assert id in keys and optional.get(keys[id]) in (None,dep)
    for part in ("models/item/%.json","textures/item/%.png","textures/entity/%.png"):
        assert "assets/goetyrelics/"+part.replace("%",paths[key] if part.startswith("models/") else key) in files
    for lang in ("zh_cn","en_us"):
        prefix="assets/goety/patchouli_books/black_book/"+lang+"/"
        entry=read(prefix+"entries/goetyrelics/"+key+".json")
        category=read(prefix+"categories/"+entry["category"][6:]+".json")
        assert entry.get("flag")==category.get("flag")==("mod:"+dep if dep else None)
        assert entry["icon"]=="goetyrelics:"+paths[key]
        assert entry["pages"][-1]["recipe"]=="goetyrelics:"+key
for key in recipes:
    icon=files["assets/goetyrelics/textures/item/"+key+".png"]
    assert icon[16:24]==(16).to_bytes(4,"big")*2,key
effects={Path(n).stem for n in files if n.startswith("assets/goetyrelics/textures/mob_effect/") and n.endswith(".png")}
assert len(effects)==10
for lang in ("zh_cn","en_us"):
    names=read("assets/goetyrelics/lang/"+lang+".json")
    assert names["itemGroup.goetyrelics"]
    assert all("effect.goetyrelics."+key in names for key in effects)
if args.resources_only:
    print(f"Validated {len(recipes)} recipes, Curios slots, translations, textures and Mixin sources.")
    raise SystemExit(0)
out.parent.mkdir(parents=True, exist_ok=True)
with zipfile.ZipFile(out,"w",8) as jar:
    for name,b in sorted(files.items()):
        jar.writestr(zipfile.ZipInfo(name),b,compress_type=zipfile.ZIP_DEFLATED)
digest=hashlib.sha256(out.read_bytes()).hexdigest()
(out.parent/"manifest.json").write_text(json.dumps(dict(name=out.name,sha256=digest,base=sorted(recipes.keys()-optional.keys()),optional=optional),indent=2),encoding="utf8")
print(out.name,digest)
