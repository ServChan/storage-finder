<img src="src/client/resources/assets/storagefinder/icon.png" alt="" width="56" align="right">

# Storage Finder

Find the barrel that holds your redstone, not just the warehouse it sits in. Storage Finder remembers containers you have opened, searches by item or tag, and draws a walkable route to a match. The standard client never opens containers for you.

**Minecraft 26.3 · Fabric · Java 25 · Client only**

[Руководство на русском](docs/USER_GUIDE_RU.md) · [English guide](docs/USER_GUIDE_EN.md) · [Changelog](CHANGELOG.md)

![An indexed storage barrel and its item sample](docs/media/01-catalog.png)

## Первый поиск

1. Открой сундук, бочку или шалкер обычным способом. Содержимое закрытого, ни разу не просмотренного сундука не попадает в индекс автоматически.
2. С пустой рукой нажми **правый Alt** и введи название, ID или тег, например `minecraft:redstone`. Стрелки выбирают строку, **Enter** включает поиск, **Shift+Enter** закрепляет предмет. С предметом в руке та же клавиша сразу ищет его.
3. Подсветка показывает подходящие хранилища. Если путь найден, линия ведет к нему в обход препятствий. Повторное нажатие по предмету снимает поиск. Радиус поиска, маршруты и положение HUD меняются в настройках через Mod Menu.

![Top-down route around an obstructed aisle to the matching container](docs/media/02-route.png)

*Иллюстрации принципа работы, не игровые скриншоты. [Редактируемые пластины PhotoCraft](docs/media/source/).*

## In game / скриншоты

![Actual Minecraft 26.3 search: nine matches for redstone with Redstone Dust selected](docs/media/after-search.png)

На узком экране все четыре действия остаются доступны. [Пустой результат при ширине GUI 320](docs/media/after-narrow-empty.png) · [Что проверено на этой сборке](qa/README.md#recorded-run).

## Install and build

- Minecraft **26.3**, Fabric Loader **0.19.3+**, Fabric API, Java **25**. Mod Menu opens the settings; LTS_Server Economy adds price hints. Both integrations are optional.
- This branch builds the candidate `storage-finder-1.2.3-rc.1-mc26.3-fabric.jar`. Copy **only the standard JAR** into the client’s `mods/` directory. The [release archive](https://github.com/ServChan/storage-finder/releases) labels earlier builds by game version; the 26.2 release is not for 26.3.
- Build from source with `.\gradlew.bat build` on Windows or `./gradlew build` on Linux/macOS. Look in `build/libs/`. The optional macro build can interact with nearby containers; it is **not** the standard player JAR. Check the [guide](docs/USER_GUIDE_EN.md) and applicable server rules.

## What to expect

| Situation | Result |
| --- | --- |
| Search an item you have not recorded | You can select it, but there may be no marked container. Open a matching container first. |
| Several containers hold the item | Matches are highlighted. Routes depend on reachability and budget; stored amounts are not a live inventory. |
| Switch worlds or servers | The local index separates these contexts. |

**Поддержка / Help:** [Issues](https://github.com/ServChan/storage-finder/issues). Include the mod, Minecraft and Fabric versions and the shortest steps that reproduce the issue. Do not attach your storage index or server addresses. [MIT license](LICENSE).
