# EMERXLD — The Art of Mastery

Minecraft 1.21.1 / NeoForge 21.1.172 / Java 21.

Development alpha. The first implementation covers 15 professions, levels 1–200, skill allocation, resource discoveries, workshop-crafted insignia, craft quality and signatures, collections, rewards, rankings and profile reset. Most specialized skill effects, actual professional tools, final artwork, balance and modpack integration remain to be implemented.

## Build
Use Java 21 and Gradle 8.14.3:
```sh
gradle --no-daemon clean build smokeTests
```
The Actions workflow builds the mod and runs six domain smoke tests. Only successful builds publish a JAR artifact. No successful full build or game test has been established at the time of this commit.

## First test
Install the same JAR on the NeoForge server and client. Back up your world; use a separate test world. J opens the menu. Right-click a workshop to preview; sneak-right-click to craft. Dedicated-server profile wipe is disabled by default (world/emerxld/server.properties).

See docs/socle-01.md through socle-13.md where available, and docs/test-plan.md.
