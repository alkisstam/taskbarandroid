---
title: "If Play Store uploads drop with SSL errors, force them over IPv4"
author: Alkisstam
date: 2026-12-14
standing: true
id: l-a09fe766
scope: repo
status: active
src: init-sessions
---

## Watch out
- Three uploads failed with `SSL_connect ... unexpected eof`. IPv6 connections to Google from the release machine's Wi-Fi failed about 30% of the time, IPv4 never.
- In the code: Force IPv4 for the `fastlane android deploy` process only (a small Ruby preload kept outside the repo); do not change system network settings.

_From past Claude sessions here, Dec 13._
