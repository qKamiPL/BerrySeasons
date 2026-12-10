# BerrySeasons 1.0.1

Seasonal events plugin for **Paper 1.21.11** and **Java 21**.

## Features
- Automatic calendar-based seasons: Christmas, Easter, Summer and Halloween.
- Manual event control for administrators.
- /season GUI with current event and mission progress.
- Missions: block breaking, mob kills, fishing, crafting and online time.
- BerryTokens awarded for completed missions.
- Event shop with configurable console-command rewards.
- Player progress and tokens saved in players.yml.
- Missions reset separately for each seasonal year, so rewards can be earned again next year.
- Events, dates, missions and rewards configured in seasons.yml.

## Commands
| Command | Description |
|---|---|
| /season | Opens the seasonal event menu |
| /season shop | Opens the current event shop |
| /season admin start <id> | Manually activates a season |
| /season admin stop | Manually disables seasonal events |
| /season admin auto | Returns to automatic calendar mode |
| /season admin reload | Reloads configuration files |
| /season admin status | Shows current mode and active season |

## Permissions
- berryseasons.use — everyone by default
- berryseasons.admin — operators by default

## Default schedule
- Christmas: December 1 – January 7
- Easter: March 15 – April 25 (adjust dates yearly if needed)
- Summer: June 1 – August 31
- Halloween: October 1 – October 31

Dates use MM-dd. A season whose start date is later than its end date correctly crosses New Year.

## Installation
1. Download BerrySeasons-1.0.1.jar from the GitHub Actions artifact.
2. Stop the server and put the JAR into the plugins folder.
3. Start the server once to generate the configuration files.
4. Customize plugins/BerrySeasons/seasons.yml.

Configured shop rewards use normal Minecraft items and console commands. Custom resource packs/models are not included.
