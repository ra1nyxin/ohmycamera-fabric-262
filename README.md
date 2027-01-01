<img width="100%" height="100%" alt="image" src="https://github.com/user-attachments/assets/53b89e8e-3c6d-4a30-be53-1f1097262cc1" />

### ohmycamera 是一个 Minecraft Fabric 客户端拍照模组：用自由相机飞到想去的位置，调整画面倾斜和缩放，再选一个喜欢的滤镜。按下鼠标左键，照片就会进入系统剪贴板。

[![Release](https://img.shields.io/github/v/release/ra1nyxin/ohmycamera-fabric-262?include_prereleases&display_name=tag&style=flat-square&color=8b5cf6)](https://github.com/ra1nyxin/ohmycamera-fabric-262/releases)
[![Build](https://img.shields.io/github/actions/workflow/status/ra1nyxin/ohmycamera-fabric-262/build.yml?branch=main&style=flat-square&label=build)](https://github.com/ra1nyxin/ohmycamera-fabric-262/actions/workflows/build.yml)
[![Downloads](https://img.shields.io/github/downloads/ra1nyxin/ohmycamera-fabric-262/total?style=flat-square&color=2ea44f)](https://github.com/ra1nyxin/ohmycamera-fabric-262/releases)
[![License](https://img.shields.io/github/license/ra1nyxin/ohmycamera-fabric-262?style=flat-square&color=blue)](LICENSE)

![Minecraft](https://img.shields.io/badge/Minecraft-26.2%20%7C%2026.3%20%7C%2026.4%20%7C%2026.4.1-62B47A?style=flat-square)
![Fabric](https://img.shields.io/badge/Mod%20loader-Fabric-dbc8a4?style=flat-square)
![Client](https://img.shields.io/badge/Environment-client--side-4c9aff?style=flat-square)
![Java](https://img.shields.io/badge/Java-25%2B-ED8B00?style=flat-square)
![Clipboard](https://img.shields.io/badge/Image%20clipboard-Windows%20%7C%20macOS%20%7C%20Linux-ff69b4?style=flat-square)
![GLSL](https://img.shields.io/badge/Shaders-GLSL%20330-5686a5?style=flat-square)

## 可以做什么

- **自由移动镜头**：脱离角色视角，使用键盘飞到适合构图的位置。
- **调整构图**：按住鼠标右键，左右移动让画面倾斜，前后移动调整缩放。
- **切换滤镜**：滚动鼠标滚轮切换滤镜，按下鼠标中键重置滤镜与镜头构图。
- **拍照分享**：按下鼠标左键播放简易快门声，将画面复制到 Windows、macOS 或 Linux 图片剪贴板，无需保存临时图片文件。
- **客户端使用**：命令在客户端执行，不需要服务器安装模组，也不需要 OP 权限。

滤镜包括动态模糊、强动态模糊、拖影、强拖影、胶片、古老胶片、噪点复古、暖复古和冷复古，以及电影黑边、鱼眼、对比度、柔光、模糊、灰度、黑白、移轴、暖色、冷色、复古、两档泛光、三档光圈风格模糊，以及霓虹、黑色电影和色散效果的赛博朋克滤镜。26.4 和 26.4.1 在 Vulkan 后端下还提供棱镜、霓虹和海报效果；这些滤镜通过游戏的 Vulkan GPU 管线执行，其他后端不会显示。滤镜使用 GLSL 屏幕空间后处理；光圈和移轴模糊按画面位置模拟，并不读取真实场景深度。

## 安装

1. 为对应游戏版本安装 [Fabric Loader](https://fabricmc.net/use/installer/) 和 [Fabric API](https://modrinth.com/mod/fabric-api)。
2. 打开 [Releases](https://github.com/ra1nyxin/ohmycamera-fabric-262/releases)，在最新的预发布版本中选择与你的 Minecraft 版本一致的 JAR：

   | Minecraft | 文件名 |
   | --- | --- |
   | 26.2 | `ohmycamera-fabric-26.2-<模组版本>.jar` |
   | 26.3 | `ohmycamera-fabric-26.3-<模组版本>.jar` |
   | 26.4 | `ohmycamera-fabric-26.4-<模组版本>.jar` |
   | 26.4.1 | `ohmycamera-fabric-26.4.1-<模组版本>.jar` |

3. 将 JAR 放进对应游戏实例的 `mods` 文件夹，并移除同一实例中旧版本的 ohmycamera。
4. 启动游戏，进入单人世界或服务器即可使用。

各个游戏版本分别适配，请选择对应的文件；其他 Minecraft 版本不在当前支持范围内。游戏需要 Java 25 或更高版本。

Linux 拍照需要桌面会话及剪贴板工具：Wayland 使用 `wl-copy`（通常由 `wl-clipboard` 包提供），X11 使用 `xclip`。同时可用时会先尝试 Wayland，再回退到 X11。

## 使用方法

进入世界后按 `F7` 开关相机，或在聊天栏输入 `/ohmycamera on`。F7 可在游戏的「选项 → 控制 → 按键绑定」中修改。

| 操作 | 作用 |
| --- | --- |
| `W` / `A` / `S` / `D` | 前后左右移动相机 |
| `空格` / `Shift` | 上升 / 下降 |
| 移动鼠标 | 调整视角方向 |
| 按住鼠标右键并左右移动 | 倾斜画面 |
| 按住鼠标右键并前后移动 | 调整画面缩放 |
| 鼠标滚轮 | 切换滤镜 |
| 鼠标中键 | 重置滤镜、相机位置、视角、缩放和倾斜 |
| 鼠标左键 | 拍照并复制到剪贴板 |

调整自由相机移动速度，例如：

```text
/ohmycamera set freecam speed 2
```

速度默认值为 `1`，可设置范围为 `0.01` 至 `20`。完成拍摄后输入 `/ohmycamera off` 关闭相机。输入 `/ohmycamera reset` 可恢复默认速度、滤镜、缩放和倾斜，并将相机重新放到角色视角。

视角、倾斜、缩放、滤镜和速度设置只保留在当前游戏运行期间。关闭相机后再次开启，会保留之前的镜头设置，但相机位置会回到角色附近；重启游戏后设置会重置。

默认情况下，相机会跟随玩家位置变化，同时保留手动调整的镜头偏移。使用 `/ohmycamera syncpos off` 关闭跟随，`/ohmycamera syncpos on` 重新开启；设置仅在当前游戏进程中保留。

自由相机只改变本地视角，角色仍留在原地。远离角色时，能看到的区块和实体受客户端已加载内容的限制。

## 工作原理

```mermaid
flowchart LR
    A[客户端命令与输入] --> B[自由相机状态]
    B --> C[相机位置与视角]
    C --> D[游戏场景渲染]
    D --> E[滤镜后处理]
    E --> F[最终画面]
    F --> G[左键拍照]
    G --> H[编码图片]
    H --> I{操作系统}
    I -->|Windows| J[PNG 和位图剪贴板]
    I -->|macOS| K[PNG 图片剪贴板]
    I -->|Linux| M[wl-copy 或 xclip]
    J --> L[粘贴分享]
    K --> L
    M --> L
```

相机、滤镜和截图都在客户端处理；服务器不需要安装本模组。截图使用系统图片剪贴板，能否直接粘贴也取决于目标应用是否接受图片。

## 开发与构建

项目通过 GitHub Actions 构建，不需要在本机启动测试客户端。

| 分支 | 游戏版本 | 构建配置 |
| --- | --- | --- |
| `main` | 26.2 | Fabric Loader 0.19.3、Fabric API 0.154.2+26.2 |
| `263` | 26.3 | Fabric Loader 0.20.1、Fabric API 0.164.0+26.3 |
| `264` | 26.4 | Fabric Loader 0.20.1、Fabric API 0.169.4+26.4 |
| `2641` | 26.4.1 | Fabric Loader 0.20.1、Fabric API 0.170.0+26.4.1 |

如果需要本地构建，请先准备 JDK 25 和 Gradle 9.8.2，然后在对应分支的项目目录执行：

```sh
gradle build
```

构建产物位于 `build/libs/`。本地首次构建会下载游戏和构建依赖；工作流会分别构建四个版本，并上传各自的 JAR。

### 发布约定

仓库只保留**一个最新的 Git 标签和一个 Release**。不同 Minecraft 客户端版本的 JAR 放在同一个预发布 Release 中，方便从同一页面下载。

发布新版本时：

1. 更新并提交四个版本分支，确认 `main` 的工作流引用了要发布的 `263`、`264` 和 `2641` 分支提交。
2. 推送新的 `v*` 标签，让 GitHub Actions 构建四个 JAR 并创建预发布 Release。
3. 确认新 Release 构建成功，且四个版本的 JAR 都已上传。
4. 删除旧 Release 和旧标签，确认最终只剩下最新的一个 Release 和一个标签。

这个清理步骤需要在发布后执行；当前工作流不会自动删除旧 Release 或标签。

## 反馈

遇到问题或者有想法，欢迎在 [Issues](https://github.com/ra1nyxin/ohmycamera-fabric-262/issues) 留言。报错时附上游戏版本、模组版本和相关日志，会更方便定位问题 qwq。

## 许可证

本项目使用 [MIT License](LICENSE)。
