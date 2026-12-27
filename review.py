"""GitHub operations for the local Goety Relics PR workflow."""
import json
from pathlib import Path
import re
import shutil
import subprocess
import sys

ROOT = Path(__file__).resolve().parent
REPO = "Buuuuutcher/goety-relics"
ORIGIN = f"https://github.com/{REPO}.git"


def git(*args):
    return subprocess.check_output(["git", *args], cwd=ROOT).decode("utf-8").strip()


def require(ok, message):
    if not ok:
        raise SystemExit(message)


def setting(key):
    paths = git("config", "--local", "--list", "--name-only").splitlines()
    return git("config", "--local", key) if key.lower() in paths else None


def api(path, *args):
    cli = setting("relics.ghPath") or shutil.which("gh")
    require(cli, "Install GitHub CLI or configure relics.ghPath locally.")
    result = subprocess.check_output([cli, "api", "--hostname", "github.com",
                                      f"repos/{REPO}/{path}", *args], cwd=ROOT)
    return json.loads(result)


def project():
    for options in [(), ("--push",)]:
        require(git("remote", "get-url", "--all", *options, "origin") == ORIGIN,
                "Unexpected origin URL.")


def branch():
    name = git("branch", "--show-current")
    require(re.fullmatch(r"codex/[a-z0-9][a-z0-9-]{0,60}", name),
            "Use --start <short-name> from main before editing.")
    return name


def start(slug):
    project()
    require(re.fullmatch(r"[a-z0-9][a-z0-9-]{0,60}", slug), "Use a lowercase task name.")
    require(git("branch", "--show-current") == "main" and not git("status", "--porcelain"),
            "Start from a clean main branch.")
    git("fetch", "origin", "main")
    git("merge", "--ff-only", "origin/main")
    require(git("rev-parse", "HEAD") == git("rev-parse", "origin/main"), "Local main is ahead.")
    git("switch", "-c", "codex/" + slug)


def pull(name):
    owner = REPO.split("/")[0]
    matches = api(f"pulls?state=open&base=main&head={owner}:{name}")
    if not matches:
        return None
    require(len(matches) == 1 and matches[0]["head"]["repo"]["full_name"] == REPO,
            "Unexpected PR head repository.")
    return matches[0]


def push(tree):
    project()
    name = branch()
    sha = git("rev-parse", "HEAD")
    require(git("rev-parse", sha + "^{tree}") == tree, "HEAD changed after validation.")
    git("fetch", "origin", "main")
    require(git("rev-list", "--count", "origin/main..HEAD") != "0", "No changes for a PR.")
    require(git("merge-base", "origin/main", "HEAD") == git("rev-parse", "origin/main"),
            "Update this branch from origin/main and validate again.")
    ref = "refs/heads/" + name
    git("push", "origin", sha + ":" + ref)
    require(git("ls-remote", "--exit-code", "origin", ref).split()[0] == sha,
            "Remote branch differs from the validated commit.")
    git("branch", "--set-upstream-to=origin/" + name, name)
    pr = pull(name)
    if not pr:
        body = ("## 变更\n" + git("log", "--format=- %s", "origin/main..HEAD") +
                "\n\n## 验证\n本地独立测试和完整 Forge 构建已通过。"
                "云端检查见 Checks。游戏内效果需另行验收。")
        pr = api("pulls", "-f", "base=main", "-f", "head=" + name,
                 "-f", "title=" + git("log", "-1", "--format=%s"), "-f", "body=" + body)
    print(pr["html_url"], sha, flush=True)
    require(pr["head"]["sha"] == sha, "GitHub has not yet updated the PR head. Check --status.")
    git("config", "--local", "relics.validated", sha)


def after_merge(base, commit):
    script = setting("relics.deployScript")
    if not script or not git("diff", "--name-only", base, commit, "--", "src/main"):
        print("No local deployment requested or no runtime changes.")
        return
    path = Path(script)
    require(path.is_absolute() and path.is_file() and not path.resolve().is_relative_to(ROOT),
            "Review the configured external deployment script.")
    subprocess.run([sys.executable, "-B", "-X", "utf8", path, commit, "--apply"], check=True)


def ready(pr, sha, base, runs, reviews):
    require(pr["state"] == "open" and not pr["draft"] and pr["base"]["ref"] == "main",
            "Expected an open, ready PR targeting main.")
    require(pr["head"]["sha"] == sha and pr["base"]["sha"] == base,
            "PR head or base changed. Re-check the diff.")
    checks = [r for r in runs if r["head_sha"] == sha and r["event"] == "pull_request"
              and r["path"] == ".github/workflows/checks.yml"
              and r["head_branch"] == pr["head"]["ref"]
              and any(p["number"] == pr["number"] for p in r["pull_requests"])]
    require(checks and max(checks, key=lambda r: r["id"])["conclusion"] == "success",
            "No successful current PR workflow.")
    decisions = {}
    for review in reviews:
        if review["state"] in {"APPROVED", "CHANGES_REQUESTED", "DISMISSED"}:
            decisions[review["user"]["login"]] = review["state"]
    require("CHANGES_REQUESTED" not in decisions.values(), "Outstanding change request.")


def inspect_pr(reviewed=None):
    project()
    name = branch()
    pr = pull(name)
    require(pr, "No open PR for this branch.")
    number, sha = pr["number"], pr["head"]["sha"]
    print(pr["html_url"], sha, flush=True)
    runs = api(f"actions/runs?event=pull_request&head_sha={sha}&per_page=100")["workflow_runs"]
    reviews = api(f"pulls/{number}/reviews?per_page=100")
    comments = api(f"pulls/{number}/comments?per_page=100")
    for run in runs:
        print(run["name"], run["conclusion"] or run["status"], run["html_url"])
    for entry in reviews + comments:
        print(entry["user"]["login"], entry.get("state", "comment"),
              entry.get("commit_id", ""), entry["html_url"])
    if not reviewed:
        return
    require(len(reviews) < 100 and len(comments) < 100, "Review pagination needs manual inspection.")
    require(reviewed == sha == git("rev-parse", "HEAD") == setting("relics.validated")
            and not git("status", "--porcelain"),
            "Expected the self-reviewed, locally validated full HEAD SHA and a clean tree.")
    git("fetch", "origin", "main")
    base = git("rev-parse", "origin/main")
    require(git("rev-parse", "main") == base == git("merge-base", base, sha),
            "Update local main and the PR before merging.")
    ready(pr, sha, base, runs, reviews)
    result = api(f"pulls/{number}/merge", "-X", "PUT", "-f", "sha=" + sha, "-f", "merge_method=merge")
    require(result["merged"], result["message"])
    git("fetch", "origin", "main")
    require(git("rev-parse", "origin/main") == result["sha"] and
            git("rev-parse", "origin/main^{tree}") == git("rev-parse", sha + "^{tree}"),
            "Remote main changed after merge. Inspect before deploying.")
    git("switch", "main")
    git("merge", "--ff-only", "origin/main")
    print("Verified main", result["sha"])
    after_merge(base, result["sha"])
