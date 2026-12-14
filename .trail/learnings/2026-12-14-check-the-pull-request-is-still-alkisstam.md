---
title: Check the pull request is still open before pushing follow-up commits
author: Alkisstam
date: 2026-12-14
standing: true
id: l-c63f1853
scope: repo
status: active
src: init-sessions
---

## Watch out
- Twice a pull request was merged before later commits were pushed, leaving main without fixes, or without the version already uploaded to the Play Store.
- In the code: Run `gh pr view <n> --json state` before pushing more to its branch. If merged, open a new PR and verify with `git merge-base --is-ancestor <sha> origin/main`.

_From past Claude sessions here, Dec 6._
