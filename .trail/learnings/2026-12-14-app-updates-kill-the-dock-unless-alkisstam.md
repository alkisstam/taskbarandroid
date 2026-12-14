---
title: App updates kill the dock unless it is restarted explicitly
author: Alkisstam
date: 2026-12-14
standing: true
id: l-cbd55974
scope: repo
status: active
src: init-review
---

## Watch out
- An update kills the app process and Android does not restart services, so users without the accessibility service lost the dock after updating.
- In the code: Keep MY_PACKAGE_REPLACED handled in BootReceiver alongside boot.

_From PR #15 here, Dec 6._
