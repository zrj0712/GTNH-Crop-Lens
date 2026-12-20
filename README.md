# 🌱 GTNH Crop Lens

**English** · [简体中文](README.zh-CN.md)

GTNH Crop Lens is a lightweight client-side addon for **GregTech: New Horizons** that helps you compare crops and select seeds while crossbreeding.

Point at a crop or hover over a seed bag to see its stats in Waila or the item tooltip. You can decide which seeds to keep before scanning them.

## ✨ Features

- **Crop inspection** — See the name, tier, Growth, Gain and Resistance (GGR) of an unscanned crop.
- **Seed inspection** — Hover over an unknown seed bag to reveal the crop name and stats.
- **In-game settings** — Press `F9` to edit your formula and preview the result in real time.
- **Custom scoring** — Combine Growth, Gain and Resistance to match your breeding goals.
- **Native tooltips** — Crop Lens follows the modpack’s existing tooltip layout and colors.
- **Client-only installation** — Keep the original mods in place. No additional server components are required.

## 📦 Supported Versions

| GTNH version | Crop system | Crop Lens version | Branch |
| --- | --- | --- | --- |
| 2.9.x | Crops NH | [1.1.0](https://github.com/zrj0712/GTNH-Crop-Lens/releases/tag/gtnh-2.9.x-v1.1.0) | [`gtnh/2.9.x`](https://github.com/zrj0712/GTNH-Crop-Lens/tree/gtnh/2.9.x) |
| 2.8.x | IC2 Crops | [1.6.0](https://github.com/zrj0712/GTNH-Crop-Lens/releases/tag/gtnh-2.8.x-v1.6.0) | [`gtnh/2.8.x`](https://github.com/zrj0712/GTNH-Crop-Lens/tree/gtnh/2.8.x) |

Tested with GTNH 2.9.3 and 2.8.4. Compatibility with other patch versions remains unverified.

## ⚙️ Custom Scoring

Choose a formula that suits your breeding goals.

These examples use Growth `5`, Gain `6` and Resistance `7`.

| Scoring method | Formula | Display |
| --- | --- | --- |
| Default split | `{gr}+{ga}\|{re}` | `11+7` |
| Sum of all stats | `{gr}+{ga}+{re}` | `18` |
| Weighted Gain | `{gr}+{ga}*0.8\|{re}` | `9.8+7` |
| Ignore Resistance | `{gr}+{ga}` | `11` |

## ⚠️ Usage Notes

Crop Lens only reads crop and seed data available to your client. It leaves crop stats, scan status, crossbreeding odds and other game mechanics unchanged.

In multiplayer, the information you see depends on the data the server sends. Crop Lens can reveal information that would normally require scanning, so check your server’s rules before using it.

---

[Build from source](docs/BUILD.md) · [Translation credits and license (2.8.x)](https://github.com/zrj0712/GTNH-Crop-Lens/blob/gtnh/2.8.x/TRANSLATIONS.md)
