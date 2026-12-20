# letitwalk_redstone_proxy

Minecraft 1.21.1 NeoForge 模组：为 Let it Walk! 提供简体中文翻译，并添加“步行机红石代理”（`walker_redstone_proxy`）方块。

- Mod ID：`letitwalk_redstone_proxy`
- 版本：`1.0.8`
- 作者：ZhaoxiCor
- 许可证：MIT

## 功能

### 简体中文翻译

- `let_it_walk`：301 个语言键
- `dashpanels`：118 个语言键
- `letitwalk_remote`：34 个语言键

### 步行机红石代理（`walker_redstone_proxy`）

- 通过六个面的红石信号驱动步行机。
- 右键打开配置 GUI，使用下拉菜单分别为六个面选择动作。
- 可用动作：前进、后退、左转、右转、升高悬挂、降低悬挂、蟹行模式、跳跃、疾驰、飞行 / 尖刺、冲刺、足掌抓握、档位、无。
- 与 `letitwalk_remote:walker_receiver` 对应的 13 个功能通道全部覆盖；`档位` 用红石强度 1–5 直接选择档位 1–5。
- 其余动作支持红石强度 1–15 模拟量：驱动/转向强度会缩放速度与转向幅度。
- 放置在步行机上自动连接；也可先手持代理右键步行机核心绑定，再放到任意位置。
- 已放置的代理可以用已绑定的驾驶操控器或步行机遥控器右键重新绑定。
- 外观使用 `let_it_walk:klaxium_casing` 作为机壳材质，底面为黄色面板。

## 环境要求

| 依赖 | 版本要求 | 说明 |
| --- | --- | --- |
| Minecraft | 1.21.1 | |
| NeoForge | 21.1+（开发版本 21.1.268，模组包测试 21.1.248） | 必需 |
| Let it Walk! (`let_it_walk`) | 1.0.0+ | 必需 |
| Sable (`sable`) | 2.0 – 2.x | 必需 |
| Dashpanels (`dashpanels`) | 2.1+ | 可选，提供中文翻译 |
| Let it Walk: Remote Control (`letitwalk_remote`) | 1.2.0+ | 可选，提供中文翻译 |

## 安装

1. 将构建好的 `letitwalk_redstone_proxy-<version>.jar` 放入 `.minecraft/mods`（或对应版本实例的 `mods` 目录）。
2. 同时安装上表所列必需依赖。
3. 注意：本模组的 Mod ID 已从旧版 `letitwalk_zhcn` 迁移为 `letitwalk_redstone_proxy`，旧存档中已放置的旧 ID 方块不会自动迁移，请移除旧版 jar 并重新放置。

## 合成

`walker_redstone_proxy` 使用工作台合成：

```text
K C K
L P G
K R K
```

- `K`：`let_it_walk:klaxium_casing`
- `C`：青色染料
- `P`：紫色染料
- `L`：蓝色染料
- `G`：绿色染料
- `R`：红色染料

## 构建

要求 JDK 21。构建前把以下第三方依赖 jar 放入项目根目录的 `libs/` 中（由于版权与仓库体积原因，这些 jar 不提交到仓库）：

- `let_it_walk-1.0.0.jar`
- `sable-neoforge-1.21.1-2.0.6.jar`
- `sable-companion-common-1.21.1-1.6.0.jar`（从 Sable 的 `META-INF/jarjar/sable-companion-common-1.21.1-1.6.0.jar` 提取）

然后执行：

```bash
./gradlew build
```

Windows 下：

```bat
gradlew.bat build
```

构建产物输出到 `build/libs/letitwalk_redstone_proxy-<version>.jar`。

## 项目结构

```text
src/main/java/com/letitwalk/redstoneproxy/   模组源码
src/main/resources/assets/                  翻译与方块资源
src/main/resources/data/                    配方与战利品表
src/main/templates/META-INF/neoforge.mods.toml 模组元数据模板
```

## 许可证

本项目使用 MIT 许可证，详见 [LICENSE](LICENSE)。
