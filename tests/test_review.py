import unittest
from unittest.mock import patch

import review


class ReviewTests(unittest.TestCase):
    def setUp(self):
        self.pr = dict(number=3, state="open", draft=False, base=dict(ref="main", sha="base"),
                       head=dict(sha="tip", ref="codex/task"))
        self.run = dict(id=2, event="pull_request", path=".github/workflows/checks.yml",
                        head_sha="tip", head_branch="codex/task", pull_requests=[dict(number=3)],
                        conclusion="success")

    def test_valid(self):
        review.ready(self.pr, "tip", "base", [self.run], [])

    def test_missing_or_wrong_run(self):
        for runs in ([], [dict(self.run, head_sha="old")], [dict(self.run, event="push")],
                     [dict(self.run, pull_requests=[dict(number=9)])],
                     [dict(self.run, path="other")], [dict(self.run, head_branch="codex/other")]):
            with self.assertRaises(SystemExit):
                review.ready(self.pr, "tip", "base", runs, [])

    def test_pending_and_failures(self):
        for state in (None, "cancelled", "failure", "skipped"):
            with self.assertRaises(SystemExit):
                review.ready(self.pr, "tip", "base", [self.run, dict(self.run, id=3, conclusion=state)], [])

    def test_changed_refs_or_draft(self):
        for pr, sha, base in ((self.pr, "old", "base"), (self.pr, "tip", "old"),
                              (dict(self.pr, draft=True), "tip", "base")):
            with self.assertRaises(SystemExit):
                review.ready(pr, sha, base, [self.run], [])

    def test_change_request(self):
        block = dict(state="CHANGES_REQUESTED", user=dict(login="reviewer"))
        with self.assertRaises(SystemExit):
            review.ready(self.pr, "tip", "base", [self.run], [block])
        review.ready(self.pr, "tip", "base", [self.run], [block, dict(block, state="APPROVED")])

    def test_main_is_not_a_task(self):
        with patch.object(review, "git", return_value="main"), self.assertRaises(SystemExit):
            review.branch()

    def test_tools_only_skip_deployment(self):
        with patch.object(review, "git", return_value="") as git, \
                patch.object(review, "setting", return_value="configured"), \
                patch.object(review.subprocess, "run") as run:
            review.after_merge("base", "commit")
            git.assert_called_once_with("diff", "--name-only", "base", "commit", "--", "src/main")
            run.assert_not_called()

    def test_deployment_script_cannot_come_from_pr(self):
        with patch.object(review, "git", return_value="src/main/java/File.java"), \
                patch.object(review, "setting", return_value=str(review.ROOT / "review.py")), \
                self.assertRaises(SystemExit):
            review.after_merge("base", "commit")
