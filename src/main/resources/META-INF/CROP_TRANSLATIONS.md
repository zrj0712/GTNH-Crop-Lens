# 作物名称翻译来源

适配 GTNH 2.8.4，附加模组版本为 1.6.0。新增 79 个名称键，包含 74 个 Crops++ 定义、汉麻和 4 个 IC2 金属作物定义。实际注册受模组和配置影响。

## 署名与许可

复用译文来自 Kiwi233/Translation-of-GTNH 的汉化贡献者，包括 Kiwi、MuXiu1997、ChromicRedBrick、Sky_Cat、huajijam、BloCamLimb、JackMeds、YPXxiao、Wired、albus12138、iouter、wumingzhiren、anti、Yesterday、TOCN、doctormdk，以及 Paratranz 和原模组汉化贡献者。完整署名以原项目为准。

原项目 README 将汉化部分声明为 CC-BY-NC-SA，未注明协议版本。本包复用及改编的翻译部分沿用该协议要求，包括署名、非商业性使用与相同方式共享。

修改包括将现成译文映射到 IC2 / Crops++ 旧版名称键、去除产物部位说明，以及补译 5 个名称。这里的翻译许可适用于翻译资源。

- https://github.com/Kiwi233/Translation-of-GTNH/tree/2.8.4
- https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/README.md
- https://paratranz.cn/projects/4964

## 搜索和选词

先对照上游 2.8.4 的语言文件，再对照其后续 Crops NH 名称翻译。Witchery 的 Artichoke 对应水洋蓟，避免误用同名食物朝鲜蓟。Magic Metal Berry 支持多种金属产物，因此采用魔法金属浆果。

IC2 的四个金属作物暂未找到可直接复用的中文词条，按本地 2.2.828 实现中的金属属性、矿物要求或产物补为铜叶草、锡叶草、铅叶草、银叶草。这四项及魔法金属浆果属于本次补译。

参考查询的 IC2 官方作物资料如下。最终词义还与本地版本实现交叉核对。

https://wiki.industrial-craft.net/index.php?title=Crops

## 逐项映射

| 原始名称 | 中文 | 原译文键或补译依据 |
| --- | --- | --- |
| Acacia Bonsai | 盆栽金合欢 | `cropsnh_crops.bonsaiAcacia` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Aluminium Oreberry | 铝矿莓 | `cropsnh_crops.aluminiumOreBerry` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Ardite Berry | 阿迪特矿莓 | `cropsnh_crops.arditeOreBerry` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Artichoke | 水洋蓟 | `item.witchery:ingredient.artichoke.name` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/2.8.4/resources/Witchery%5Bwitchery%5D/lang/zh_CN.lang)。去掉产物部位“球茎”，对应 Witchery 水洋蓟 |
| Bamboo | 竹子 | `tile.bamboo.name` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/2.8.4/resources/Biomes%20O%27%20Plenty%5Bbiomesoplenty%5D/lang/zh_CN.lang)。沿用 2.8.4 的竹子名称 |
| Barley | 大麦 | `cropsnh_crops.barley` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Belladonna | 颠茄 | `tile.witchery:belladonna.name` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/2.8.4/resources/Witchery%5Bwitchery%5D/lang/zh_CN.lang) |
| Berry | 浆果 | `cropsnh_crops.bopBerry` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Birch Bonsai | 盆栽白桦 | `cropsnh_crops.bonsaiBirch` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Black Stonelilly | 黑花岗莲 | `cropsnh_crops.blackGraniteLily` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang)。按旧版 StonelillyCrop 的产物材质对应新版石莲名称 |
| Blackberry | 黑莓 | `cropsnh_crops.blackberry` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Blightberry | 枯萎莓 | `cropsnh_crops.blightberry` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Blue Glowshroom | 蓝色荧光菇 | `cropsnh_crops.blueGlowshroom` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Blueberry | 蓝莓 | `cropsnh_crops.blueberry` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Cactus | 仙人掌 | `tile.witchery:cactus.name` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/2.8.4/resources/Witchery%5Bwitchery%5D/lang/zh_CN.lang)。沿用仙人掌通用译名 |
| Cinderpearl | 火焰草 | `tile.blockCustomPlant.3.name` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/2.8.4/resources/Thaumcraft%5Bthaumcraft%5D/lang/zh_CN.lang) |
| Cobalt Berry | 钴矿莓 | `cropsnh_crops.cobaltOreBerry` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Copper Oreberry | 铜矿莓 | `cropsnh_crops.copperOreBerry` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Cotton | 棉花 | `cropsnh_crops.cotton` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Dark Oak Bonsai | 盆栽深色橡树 | `cropsnh_crops.bonsaiDarkOak` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Duskberry | 黄昏莓 | `cropsnh_crops.duskberry` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Ember Moss | 安博苔藓 | `tile.witchery:embermoss.name` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/2.8.4/resources/Witchery%5Bwitchery%5D/lang/zh_CN.lang) |
| Essence Berry | 精华莓 | `cropsnh_crops.essenceOreBerry` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Eyebulb | 眼球花 | `cropsnh_crops.eyebulb` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Flowering Vines | 开花藤蔓 | `cropsnh_crops.floweringVine` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Garlic | 大蒜 | `item.witchery:garlic.name` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/2.8.4/resources/Witchery%5Bwitchery%5D/lang/zh_CN.lang) |
| Garnydinia | 石榴石草 | `cropsnh_crops.garnydinia` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Glint Weed | 闪烁草 | `tile.witchery:glintweed.name` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/2.8.4/resources/Witchery%5Bwitchery%5D/lang/zh_CN.lang) |
| Glowflower | 夜光花 | `tile.flowers.glowflower.name` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/2.8.4/resources/Biomes%20O%27%20Plenty%5Bbiomesoplenty%5D/lang/zh_CN.lang) |
| Glowing Earth Coral | 夜光珊瑚 | `cropsnh_crops.glowingCoral` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Glowshroom | 荧光菇 | `cropsnh_crops.glowshroom` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Gold Oreberry | 金矿莓 | `cropsnh_crops.goldOreBerry` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Goldfish Plant | 金鱼草 | `cropsnh_crops.goldfish` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Grass | 草 | `gui.message.grass.name` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/2.8.4/resources/Galacticraft%20Core%5Bgalacticraftmars%5D/lang/zh_CN.lang)。沿用草的通用译名 |
| Gray Stonelilly | 石莲 | `cropsnh_crops.stoneLily` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang)。按旧版 StonelillyCrop 的产物材质对应新版石莲名称 |
| Green Glowshroom | 绿色荧光菇 | `cropsnh_crops.greenGlowshroom` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Huckleberry | 黑木果 | `item.berry.huckle.name` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/2.8.4/resources/Crops%2B%2B%5Bbpp%5D/lang/zh_CN.lang) |
| Iron Oreberry | 铁矿莓 | `cropsnh_crops.ironOreBerry` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Ivy | 常春藤 | `cropsnh_crops.ivy` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Jungle Bonsai | 盆栽丛林树 | `cropsnh_crops.bonsaiJungle` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Knightly Oreberry | 骑士金属矿莓 | `cropsnh_crops.knightmetalOreBerry` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Magic Metal Berry | 魔法金属浆果 | 本地 MagicMetalBerryCrop 支持神秘、虚空和秘晶等多种金属产物，采用直译以覆盖所有变体 |
| Magical Nightshade | 魔力夜颠茄 | `cropsnh_crops.magicalNightshade` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Maloberry | 桑葚 | `cropsnh_crops.maloberry` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang)。采用新版明确的桑葚名称，避免旧版醋栗与桑葚同键冲突 |
| Mana Bean | 魔豆 | `cropsnh_crops.manaBean` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Mandragora | 曼德拉草 | `tile.witchery:mandrake.name` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/2.8.4/resources/Witchery%5Bwitchery%5D/lang/zh_CN.lang) |
| Moss | 苔藓 | `tile.TFPlant.3.name` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/2.8.4/resources/The%20Twilight%20Forest%5Btwilightforest%5D/lang/zh_CN.lang) |
| Nether Stonelilly | 地狱岩莲 | `cropsnh_crops.netherStoneLily` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang)。按旧版 StonelillyCrop 的产物材质对应新版石莲名称 |
| Oak Bonsai | 盆栽橡树 | `cropsnh_crops.bonsaiOak` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Papyrus | 纸莎草 | `cropsnh_crops.papyrus` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Primordial Berry | 元始浆果 | `cropsnh_crops.primordialBerry` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Purple Glowshroom | 紫色荧光菇 | `cropsnh_crops.purpleGlowshroom` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Raspberry | 树莓 | `cropsnh_crops.raspberry` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Red Stonelilly | 红花岗莲 | `cropsnh_crops.redGraniteLily` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang)。按旧版 StonelillyCrop 的产物材质对应新版石莲名称 |
| Saguaro Cactus | 巨型仙人掌 | `cropsnh_crops.saguaroCactus` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Shimmerleaf | 水银花 | `tile.blockCustomPlant.2.name` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/2.8.4/resources/Thaumcraft%5Bthaumcraft%5D/lang/zh_CN.lang) |
| Skyberry | 天莓 | `cropsnh_crops.skyberry` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Snowbell | 雪铃花 | `tile.witchery:snowbell.name` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/2.8.4/resources/Witchery%5Bwitchery%5D/lang/zh_CN.lang) |
| Space Plant | 空间之花 | `cropsnh_crops.spaceFlower` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Spanish Moss | 寄生藤 | `tile.witchery:spanishmoss.name` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/2.8.4/resources/Witchery%5Bwitchery%5D/lang/zh_CN.lang) |
| Spruce Bonsai | 盆栽云杉 | `cropsnh_crops.bonsaiSpruce` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Stingberry | 刺莓 | `cropsnh_crops.stingberry` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Strawberry | 草莓 | `cropsnh_crops.strawberry` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Sugar Beet | 甜菜 | `item.berry.sugarbeet.name` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/2.8.4/resources/Crops%2B%2B%5Bbpp%5D/lang/zh_CN.lang) |
| Thornvines | 荊藤 | `cropsnh_crops.thornvine` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Tin Oreberry | 锡矿莓 | `cropsnh_crops.tinOreBerry` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Torchberry | 火炬浆果 | `cropsnh_crops.torchberry` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Turnip | 芜菁 | `cropsnh_crops.turnip` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Vines | 藤蔓 | `cropsnh_crops.vine` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Waterlilly | 睡莲 | `cropsnh_crops.waterLily` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| White Stonelilly | 大理莲 | `cropsnh_crops.marbleLily` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang)。按旧版 StonelillyCrop 的产物材质对应新版石莲名称 |
| Wild Carrots | 野萝卜 | `cropsnh_crops.wildCarrot` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| Wolf's Bane | 狼毒草 | `tile.witchery:wolfsbane.name` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/2.8.4/resources/Witchery%5Bwitchery%5D/lang/zh_CN.lang) |
| Yellow Stonelilly | 末地石莲 | `cropsnh_crops.endStoneLily` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang)。按旧版 StonelillyCrop 的产物材质对应新版石莲名称 |
| Hemp | 汉麻 | `cropsnh_crops.hemp` [来源](https://github.com/Kiwi233/Translation-of-GTNH/blob/7b66f5491e2894de731d33261d0fa2d75e44931a/resources/Crops%20NH%5Bcropsnh%5D/lang/zh_CN.lang) |
| cyprium | 铜叶草 | 本地 CropCyprium 的 oreCopper / blockCopper 要求，参照 IC2 金叶草、铁叶草的命名 |
| plumbiscus | 铅叶草 | 本地 CropPlumbiscus 的 oreLead / blockLead 要求，参照 IC2 金属叶草命名 |
| shining | 银叶草 | 本地 CropShining 的 Silver 属性及 smallSilverDust 产物，参照 IC2 金属叶草命名 |
| stagnium | 锡叶草 | 本地 CropStagnium 的 oreTin / blockTin 要求，参照 IC2 金属叶草命名 |

## 兼容说明

通过 Minecraft 语言资源系统加载，选择简体中文时生效。保留 IC2 种子袋身份、NBT 和作物注册名称，种子袋原生标题与额外金色名称共用显示翻译。原有 GregTech 和 GoodGenerator 名称继续使用已加载语言文件的译名。
