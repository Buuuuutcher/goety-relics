"""Validate the staged Goety Relics tree, optionally commit it and sync main."""
import argparse
from pathlib import Path
import re
import shutil
import subprocess
import sys
import tempfile

ROOT = Path(__file__).resolve().parent
ORIGIN = "https://github.com/Buuuuutcher/goety-relics.git"
PRIVATE = re.compile(
    rb"(?i)(?:github_pat_[a-z0-9_]{25,}|gh[pousr]_[a-z0-9]{30,}|"
    rb"-----BEGIN (?:[A-Z]+ )?PRIVATE KEY-----|https?://[^/\s:]+:[^/\s]+@|"
    rb"[a-z]:[\\/]+(?:users|mc)[\\/]|/(?:home|users)/[^/\s]+/)"
)


def git(*args):
    return subprocess.check_output(["git", *args], cwd=ROOT).decode("utf-8").strip()


def check_files(folder):
    files = [p for p in folder.rglob("*") if p.is_file()]
    for path in files:
        name = path.relative_to(folder).as_posix()
        if (path.suffix.lower() in {".jar", ".class", ".zip", ".key", ".pem", ".p12"}
                or path.name.startswith(".env") or path.name == "build.local.toml"):
            raise SystemExit(f"Local file staged: {name}")
        if PRIVATE.search(path.read_bytes()):
            raise SystemExit(f"Review possible credential or machine path in {name}")
    print(f"Checked {len(files)} tracked files.", flush=True)


def validate(tree):
    # Export just the index. Local outputs, older sources and untracked files cannot
    # satisfy a missing dependency or silently enter the commit.
    with tempfile.TemporaryDirectory(prefix="relics-check-") as tmp:
        folder = Path(tmp)
        git("checkout-index", "--all", "--prefix=" + folder.as_posix() + "/")
        check_files(folder)
        config = ROOT / "build.local.toml"
        if config.is_file():
            shutil.copyfile(config, folder / config.name)
        build = [sys.executable, "-B", "-X", "utf8", "build.py"]
        subprocess.run([*build, "--test-only"], cwd=folder, check=True)
        subprocess.run([*build, "--output", "build/check.jar"], cwd=folder, check=True)
    if git("write-tree") != tree:
        raise SystemExit("The index changed during validation. Review the changes and retry.")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("-m", "--message", help="Commit already staged changes after validation")
    parser.add_argument("--push", action="store_true", help="Push the checked commit to origin/main")
    args = parser.parse_args()
    if args.push:
        if git("branch", "--show-current") != "main":
            parser.error("Push requires main.")
        if git("remote", "get-url", "--push", "--all", "origin") != ORIGIN:
            parser.error("Unexpected origin push URL.")
        if git("remote", "get-url", "origin") != ORIGIN:
            parser.error("Unexpected origin fetch URL.")
    changed = git("diff", "--cached", "--name-only")
    if changed and args.push and not args.message:
        parser.error("Staged changes need a commit message before pushing.")
    if args.message and not changed:
        parser.error("No staged changes to commit.")
    if git("diff", "--name-only"):
        parser.error("Review unstaged changes to tracked files first.")
    subprocess.run(["git", "-c", "core.whitespace=cr-at-eol,-blank-at-eof",
                    "diff", "--cached", "--check"], cwd=ROOT, check=True)
    tree = git("write-tree")
    validate(tree)
    if args.message:
        print(git("commit", "-m", args.message).splitlines()[0], flush=True)
    if args.push:
        commit = git("rev-parse", "HEAD")
        if git("rev-parse", commit + "^{tree}") != tree:
            raise SystemExit("HEAD differs from the validated tree.")
        git("push", "origin", commit + ":refs/heads/main")
        remote = git("ls-remote", "--exit-code", "origin", "refs/heads/main").split()[0]
        if remote != commit:
            raise SystemExit("Remote main differs from the checked commit.")
        print("Verified origin/main", remote)


if __name__ == "__main__":
    main()
