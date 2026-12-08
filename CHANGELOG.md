# Changelog

## Maintained by [@rukiroki](https://github.com/rukiroki)

### v2.0.3 NBT Editor: Major UI Performance Boost

新增

- 创建超平坦世界添加了 1.18+ 的最低 -64 格支持
- 添加了 NBT 编辑器的 ListTag 合法性检查，ListTag 下不允许存在不同种类的标签

优化

- 将 NBT 编辑器改为使用新的 UI 架构，UI 性能大提升

New Features

- Added minimum y = -64 support for 1.18+ when creating superflat worlds
- Added ListTag validity check for NBT editor, different tag types are not allowed under ListTag

Optimizations

- Refactored NBT editor to use the new UI architecture, significantly improving UI performance

### v2.0.2 Fixed some bugs

修复

- 修复了由于使用新版游戏加载旧版世界导致的截取世界全图区域不全的问题
- 修复了截取世界全图的区域分析会出现空区块的位置的问题
- 修复了涉及替换方块的区块无法成功替换并且会飞上天的问题
- 修复了 y < 0 的高度图读取不正确的问题
- 修复了末地的非空无方块区块加载过慢的问题

新增

- 添加了没有高度图数据的地图（通过转换器转换的）也能正确读取到高度图和卫星图的功能

Fixes

- Fixed the issue where capturing the world full map had incomplete areas when loading older worlds with newer game versions
- Fixed the issue where empty chunk positions appeared during area analysis of world full map capture
- Fixed the issue where chunks involving block replacement failed to replace and caused blocks to fly into the sky
- Fixed the issue where heightmap reading was incorrect for y < 0
- Fixed the issue where non-empty chunks in The End loaded too slowly

New Features

- Added support for correctly reading heightmaps and satellite maps for maps without heightmap data (converted via converters)

### v2.0.1 Little Update

修复

- 修复了无读权限就会卡死的 bug

优化

- 优化了"截取世界全图"性能
- 优化了世界列表世界大小读取方法

新增

- 世界列表添加图片显示
- 世界详情页添加图片显示

修改

- 修改了实体标记和方块实体标记默认关闭

Fixes

- Fixed the bug where the program would freeze without read permissions

Optimizations

- Optimized the performance of "Capture World Full Map"
- Optimized the world size reading method for the world list

New Features

- Added image display to the world list
- Added image display to the world detail page

Changes

- Changed entity markers and block entity markers to be disabled by default

### v2.0.0 Large Update

🔧 核心功能完全恢复

- 完整功能恢复 – 完全恢复并更新原始功能，兼容最新版本游戏。
- 实体、方块实体与方块列表更新 – 将所有实体、方块实体和方块定义同步更新至版本 1.26.30。
- 多语言支持 – 为大部分 UI 资源添加多语言本地化支持。

🐛 Bug 修复

- 修复了多个从旧版本遗留的 Bug。

⚡ 极致性能优化

- 图块渲染优化 – 大幅优化空区块"棋盘格"图块的渲染速度（提升数百倍）。
- 分析捕获区域大小 – 计算速度提升数百倍。
- 查找在线玩家列表 – 查询性能大幅提升（提升数百倍）。

✨ 新增功能

- 导出游戏内保存的结构文件 – 便捷导出世界中结构方块保存的结构文件。
- 数据库键值搜索 – 在 NBT 数据存储中快速定位特定键值。
- NBT 编辑器保存到文件 – 在 NBT 编辑器中新增"保存到文件"功能。
- 添加自定义世界列表目录 – 支持从用户自定义目录浏览和加载世界。
- 屏幕（地图）截图 – 直接将当前地图视图捕获为图像文件。
- 实体标签与方块实体标签分离 – 拆分为两个独立列表，并提供各自的开关选项，实现更精细的控制。
- 解除全图捕获尺寸限制 – 移除了 32,767 × 32,767 方块的尺寸上限，超出部分不再被裁剪。
- 新版本游戏存档路径 – 新增对最新版本游戏存档目录的支持，在部分设备上可直接读取和编辑，无需手动复制到旧版本游戏存储目录。
- 高级选择 NBT 查询选项 – 在高级选择面板中扩展了更多 NBT 查询选项。

🔧 追加修复

- **修复了一些关于y<0的bug。

注意： 本版本完全兼容游戏版本 1.26.30 及更早版本。

🔧 Core Restoration

- Full Compatibility Restore – Fully restored and updated original functionality for the latest game version.
- Entity, Block Entity & Block List Update – Synchronized all entity, block entity, and block definitions up to version 1.26.30.
- Multilingual Support – Added multilingual localization for the majority of UI resources.

🐛 Bug Fixes

- Fixed various legacy bugs carried over from previous versions.

⚡ Extreme Performance Optimizations

- Tile Rendering – Massively optimized empty-chunk "checkerboard" tile rendering (hundreds of times faster).
- Analyze Capture Area Size – Improved calculation speed by several hundred times.
- Find Online Player List – Drastically optimized query performance (hundreds of times faster).

✨ New Features

- Export Structure Files Saved In-Game – Easily export structure blocks saved within the world.
- Search Keys in the Database – Quickly locate specific keys across NBT data stores.
- Save to File – Added a "Save to File" option directly in the NBT editor.
- Add Custom World List Directory – Browse and load worlds from user-defined directories.
- Screen (Map) Capture – Capture the current map view directly to an image file.
- Separate Entity Tags & Block Entity Tags – Split into two distinct lists with individual toggles for finer control.
- Extended Capture Whole World Map – Removed the 32,767 × 32,767 block size limit; excess areas are no longer clipped.
- New-Version Game Save Storage Path – Added support for the latest game save directory, allowing direct read/edit without manual copying on supported devices.
- Advanced Selection NBT Queries – Expanded available NBT query options in the Advanced Selection panel.

🔧 Additional Fixes

- **Fixed several bugs related to y < 0.

Note: This release is fully compatible with game version 1.26.30 and earlier.

## Maintained by [@oO0oO0oO0o0o00](https://github.com/oO0oO0oO0o0o00), [@flagmaggot](https://github.com/flagmaggot) and [@MithrilMania](https://github.com/MithrilMania)

### v1.9.4 Nether Biome Support | Traditional Chinese Support

As Title.

### v1.9.3 Minor Fixes

Fixed worlds not loaded on Android Q+

Minor fixes

### v1.9.2-1 Minor Fixes

Backup & restore

Tile entity icons

Code clean up

### v1.9.2 Backup & Restore and Some Fixes

With additional Leak Canary.

### v1.9.1 Minor fixes

Meow...

### v1.9.0 Adapted to 1.13+ block format

As title.

more than 2x size apk due to newly included high-res block icons.

### v1.8.10 MCBE 1.13.x Supported

Supported and only poorly supported.

### v1.8.8 Support for unsupported blocks

Unsupported blocks will now remain as-is after editing.

### v1.8.7 Change Biome | Export Picture

Features added:

- Change biome;
- Export picture;
- Pick biome instead of entering id for new flat worlds.

Bugs fixed:

- Fixed crashes in Advanced Locator.

Other updates:

- Blocks list updated from @MithrilMania's

### v1.8.6 Selection, find and replace

We've planned to make Blocktopograph not only a map viewer but also a visual editor, with similar functionalities of PC's MCEdit. This update was a first step.

Well, we may give up at any time haha so don't expect much :)

### v1.8.5 Flat Worlds; *etease Support

- Can now create flat worlds of any kind now.
- Reordered home page icons and menu items.
- Added support for *etease version of Minecraft. Those worlds would be shown in the list now.
- Improved stability.

### v1.8.3

Entity display bug fix

### v1.8.1 Chinese simplified added

As title.

### v1.8 Hardware acceleration and code cleanup

- Hardware acceleration enabled by simply replacing `Bitmap.setPixel` within 2x loops to `Canvas.drawRect`, how could they draw pixels manually like that... Now it's 20 times faster.
- Tried to solve (some of) memory leak problem by using lots of `WeakReference` and making `AsyncTask`s static. Still pretty much leaks that we've no idea about.
- Support for MCPE 1.2.13+ chunk format rewritten in Java, to overcome the fucking JNI latency and better fit into the existing design pattern.
- All features works for new level format now.
- Sorry but in previous release we filled the `packageName` wrong, so uninstall previous version if you had it installed from release page of this git repository.
- Ignore the strange characters below.
- 使用了支持硬件加速的渲染方式，应该比之前快20倍左右；解决了部分内存泄漏但是反复使用还可能OOM崩溃；上次填错了包名，如果从这个Github项目下载了之前的版本，需要手动卸载。

### v1.7-patch1 Support MCPE 1.2~1.9

...As a temporary workaround before official update. Crashes frequently and have limited features. At least it won't destroy your map. Ignore these strange symbols below:

（仅在原作者更新前临时使用，权利仍归原作者。崩溃频繁，功能有限。emmm至少不会搞♂坏地图）

Original version（原版）: https://github.com/MithrilMania/blocktopograph

## Maintained by Proto Lambda

### v1.7

Update 1.7, experimental support for MCPE 1.1.0 (beta)

### v1.6.1

Beta release, missing some features (see roadmap).

New features:

- The End support!
- MCPE 1.0 support.
- Marker filter
- Lots of bugfixes and small improvements.

### v1.5.0

Beta release, missing some features (see roadmap).

New features:

- Nether support!
- Markers show up in only one dimension (Overworld, Nether, etc.) at a time.
- Teleport your player to the nether! And back! Just long-press on the map to open a menu, then tap teleport.
- You can switch between the dimensions - and map types - by tapping on an option in the drawer menu (swipe inwards from left edge of the screen).

### v1.4.0

Beta release, missing some features (see roadmap).

New features:

- Slime chunks map type! Reverse engineered the MCPE slime chunk algorithm with @jocopa3.
- The algorithm itself can be found on: this gist on GitHub (click).
- Bugfixes.

### v1.3.0

Beta release, missing some features (see roadmap).

New features:

- Immersive mode, good for making screenshots. Advertisement is moved to world list screen.
- Improved cave map type: dungeons and mineshafts show on the map.
- Improved heightmap: smooth-step function between blue and red, height contrast with green.
- Experimental support for custom markers, saved in "markers.txt" in the world folder.
- Less memory usage, map uses RGB_565 instead of ARGB_8888.
- Fixed map issue: overworld map renders y=128 to y=120 as well now.
- "Go to custom marker" & "go to coordinate" button added.
- Fixed "moving chunks" issue, chunk-cache returned wrong chunks.
- Lots of bugfixes.

### v1.2.0

Beta release, missing some features (see roadmap).

New features:

- Fixed the invalid value crash (on "-") in the NBT editor
- Fixed corrupted villager data (couldn't load/save empty list tags properly, this should work now)
- Added more mob-icons (husk, stray, horse-types, and including a fix for the villagers having an iron-golem icon)!
- Tested for Minecraft 0.15.0 worlds! It works!
- Removed Herobrine from MCPE 0.15.0

### v1.1.0

Beta release, missing some features (see roadmap).

This update adds support to arm64-v8a and x86_64 architectures, and removes support for armeabi (34 old devices, NOT armeabi-v7a).

Currently supported: arm64-v8a, armeabi-v7a, mips, x86, x86_64. Current android api level: 16

### v1.0.0

Beta release, missing some features (see roadmap).

Included features:

- NBT Editor: copy (overwrite, subtag), delete, create (subtag, sub-root), rename, change-value.
- World map:
   - Coordinate grid
   - map-types:
      - Overworld
      - Cave
      - Heightmap
      - Biome
      - Grass color
      - X-RAY (diamond, lapis, redstone, emerald, gold, iron)
      - Block-light
   - Markers: players, spawn, all mobs.
- Player teleportation.
