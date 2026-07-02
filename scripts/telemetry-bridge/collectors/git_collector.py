import json
import os
import subprocess
from dataclasses import dataclass
from datetime import datetime, timezone
from typing import List, Optional


@dataclass(frozen=True)
class GitCommitEvent:
    commit_hash: str
    timestamp: datetime
    title: str
    files_changed: int
    insertions: int
    deletions: int
    repo_path: str

    def to_envelope(self) -> dict:
        return {
            "id": f"git-{self.commit_hash}",
            "timestamp": self.timestamp.isoformat().replace("+00:00", "Z"),
            "source": "GIT",
            "type": "git.commit.created",
            "repoPath": redact_path(self.repo_path),
            "projectId": None,
            "durationMs": None,
            "status": None,
            "title": self.title,
            "summary": f"{self.files_changed} file(s) changed, {self.insertions} insertion(s)(+), {self.deletions} deletion(s)(-)",
            "payloadJson": json.dumps({
                "filesChanged": self.files_changed,
                "insertions": self.insertions,
                "deletions": self.deletions,
                "commitHash": self.commit_hash
            })
        }


def redact_path(path: str) -> str:
    home = os.path.expanduser("~")
    if path.startswith(home):
        return "~" + path[len(home):]
    return path


def collect_new_commits(repo_path: str, since_ref: Optional[str] = None) -> List[GitCommitEvent]:
    """Collect commits newer than since_ref (or all commits if None)."""
    if not os.path.isdir(os.path.join(repo_path, ".git")):
        return []

    range_arg = f"{since_ref}..HEAD" if since_ref else "HEAD"
    try:
        log = subprocess.check_output(
            ["git", "-C", repo_path, "log", range_arg, "--pretty=format:%H%x1f%s%x1f%ci", "--shortstat"],
            text=True,
            stderr=subprocess.PIPE
        )
    except subprocess.CalledProcessError:
        return []

    events: List[GitCommitEvent] = []
    raw_commits = log.split("\n\n")
    for block in raw_commits:
        lines = [line.strip() for line in block.strip().splitlines() if line.strip()]
        if len(lines) < 2:
            continue
        header_parts = lines[0].split("\x1f")
        if len(header_parts) < 3:
            continue
        commit_hash, title, ts_str = header_parts[0], header_parts[1], header_parts[2]
        stat_line = lines[-1]
        files_changed, insertions, deletions = _parse_shortstat(stat_line)
        timestamp = datetime.fromisoformat(ts_str.replace("Z", "+00:00")).astimezone(timezone.utc)
        events.append(GitCommitEvent(
            commit_hash=commit_hash,
            timestamp=timestamp,
            title=title,
            files_changed=files_changed,
            insertions=insertions,
            deletions=deletions,
            repo_path=repo_path
        ))
    return events[::-1]  # oldest first


def _parse_shortstat(line: str):
    files_changed = 0
    insertions = 0
    deletions = 0
    parts = line.split(", ")
    for part in parts:
        tokens = part.strip().split()
        if not tokens:
            continue
        value = int(tokens[0])
        if "file" in part:
            files_changed = value
        elif "insertion" in part:
            insertions = value
        elif "deletion" in part:
            deletions = value
    return files_changed, insertions, deletions


def get_current_branch(repo_path: str) -> Optional[str]:
    try:
        return subprocess.check_output(
            ["git", "-C", repo_path, "rev-parse", "--abbrev-ref", "HEAD"],
            text=True,
            stderr=subprocess.PIPE
        ).strip()
    except subprocess.CalledProcessError:
        return None
