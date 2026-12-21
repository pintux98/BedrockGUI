![BedrockGUI Banner](https://cdn.modrinth.com/data/cached_images/255ef9cc052bffa506f3e9c4d65692b25bc5ad58.jpeg)

# BedrockGUI v2

BedrockGUI gives Bedrock players on your Java server native Bedrock forms instead of chest GUIs. It runs on Paper, Folia, Velocity and BungeeCord, uses Floodgate to tell Bedrock players apart, and you write the menus in YAML.

[Web Designer](https://designer.pintux.org/) | [Documentation](https://pintux.gitbook.io/pintux-support) | [Discord](https://discord.com/invite/FD2MTETnyQ)

## Features

### Form types

- Simple forms: button menus. Button images can come from a URL, a texture path or a player head.
- Modal forms: yes/no confirmations.
- Custom forms: text inputs, sliders, dropdowns and toggles for collecting data.
- Dynamic forms: components that show or hide based on permissions or player state.

### Actions

Buttons run actions written in a curly-brace syntax, and you can chain them to walk a player through several steps. Actions can run commands as the player or the console, check and change balances through your economy plugin, send messages, titles, action bars and sounds, and give, take or check items. `delay`, `random` and `conditional` handle flow control, and `bungee` sends players to another server over plugin messaging.

### Integrations

- Floodgate detects Bedrock players.
- PlaceholderAPI placeholders work in titles, button text and action values.
- The Essentials addon adds shop actions for ShopGUI+ and EconomyShopGUI.
- The Bedwars addon replaces the shop, team upgrades, arena selector, stats, spectator and party menus of BedWars2023, BedWars1058 and ScreamingBedWars. It detects which one is installed.
- The Homestead addon turns Homestead's GUIs into Bedrock forms.
- The PhoenixDuels addon does the same for PhoenixDuels and PhoenixDuelsLite.

Menus reload from YAML, so you can change them without a restart.

### Modules

| Module | Target | Output |
|--------|--------|--------|
| `common` | Shared API and core logic | `BedrockGUI-API.jar` |
| `paper` | Paper and Folia 1.20.6+ | `BedrockGUI-Paper.jar` |
| `velocity` | Velocity proxy | `BedrockGUI-Velocity.jar` |
| `bungeecord` | BungeeCord / Waterfall | `BedrockGUI-Bungee.jar` |
| `essentials-addon` | ShopGUI+ and EconomyShopGUI | `BedrockGUI-EssentialsAddon.jar` |
| `bedwars-addon` | BedWars2023, BedWars1058, ScreamingBedWars | `BedrockGUI-BedwarsAddon.jar` |
| `homestead-addon` | Homestead | `BedrockGUI-HomesteadAddon.jar` |
| `phoenixduels-addon` | PhoenixDuels / PhoenixDuelsLite | `BedrockGUI-PhoenixDuelsAddon.jar` |

## Commands

`/bgui` is an alias for `/bedrockgui`.

| Command | Description | Permission |
|---------|-------------|------------|
| `/bgui reload` | Reloads configs and forms | `bedrockgui.admin` |
| `/bgui open <menu> [args]` | Opens a menu for yourself | none |
| `/bgui openfor <player> <menu> [args]` | Opens a menu for another player | `bedrockgui.openfor` |
| `/bgui convert` | Moves forms from `config.yml` into the `forms/` folder, after backing up the config | `bedrockgui.admin` |

## Building from source

You need JDK 25. The Paper modules target Java 21 and the Velocity module targets Java 25. The repo includes the Gradle wrapper.

```bash
# Build everything
./gradlew build

# Build one module
./gradlew buildPaper
./gradlew buildVelocity
./gradlew buildBungeecord
./gradlew buildEssentialsAddon
./gradlew buildBedwarsAddon
./gradlew buildHomesteadAddon
./gradlew buildPhoenixDuelsAddon
```

Each module writes its JAR to its own `build/libs/` folder.

Dependency versions all live in [`gradle.properties`](gradle.properties), so an upgrade is a one-line change there.

## Tools

- The [Web Designer](https://designer.pintux.org/) lets you build forms visually instead of editing YAML by hand.
- The [wiki](https://pintux.gitbook.io/pintux-support) has the full configuration guide and a page for every action.

## Action reference

| Action | Description | Example |
|--------|-------------|---------|
| `command` | Run as player | `command { - "me hello" }` |
| `server` | Run as console | `server { - "say Hello!" }` |
| `message` | Colorized chat | `message { - "&aWelcome!" }` |
| `title` | Title/subtitle | `title { - "Welcome!:Enjoy:10:60:10" }` |
| `actionbar` | Hotbar message | `actionbar { - "&eLoading..." }` |
| `sound` | Play sound | `sound { - "ui.button.click:0.8:1.0" }` |
| `economy` | Balance ops | `economy { - "check:500" - "remove:500" }` |
| `inventory` | Item ops | `inventory { - "give:diamond:3" }` |
| `open` | Open another menu | `open { - "shop_menu" }` |
| `delay` | Wait, then run | `delay { - "1000" - "message:Done!" }` |
| `random` | Weighted pick | `random { - "message:A:2" - "message:B:1" }` |
| `conditional` | If/else logic | See the [Action System](https://pintux.gitbook.io/pintux-support/forms-and-actions/action-system#conditional) page |
| `broadcast` | Global message | `broadcast { - "Welcome!" }` |
| `bungee` | Send to another server | See the [Action System](https://pintux.gitbook.io/pintux-support/forms-and-actions/action-system#bungee) page |

## Project structure

```
BedrockGUI/
├── common/              # Shared API, form builders, action system
├── paper/               # Paper/Folia platform
├── velocity/            # Velocity proxy platform
├── bungeecord/          # BungeeCord/Waterfall platform
├── essentials-addon/    # ShopGUI+ & EconomyShopGUI bridges
├── bedwars-addon/       # BedWars2023 / BedWars1058 / ScreamingBedWars forms
├── homestead-addon/     # Homestead forms
├── phoenixduels-addon/  # PhoenixDuels / PhoenixDuelsLite forms
├── gradle.properties    # Centralized dependency versions
└── build.gradle         # Root build config
```

## Developers

If you're writing your own addon, start with [Building an Addon](https://pintux.gitbook.io/pintux-support/developers/building-an-addon) on the wiki. It goes from project setup and `plugin.yml` through providers, form services, custom actions and triggers, intercepting another plugin's GUIs for Bedrock players, config, reload and testing. The [BedrockGUI API](https://pintux.gitbook.io/pintux-support/developers/bedrockgui-api) page is the reference for the API itself. The four addon modules in this repo are complete working examples.

## License

This project is proprietary. All rights reserved.
