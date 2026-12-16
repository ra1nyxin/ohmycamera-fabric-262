# ohmycamera

Minecraft 26.2 Fabric 客户端自由相机。输入 `/ohmycamera on` 开启，`/ohmycamera off` 关闭。WASD、空格、Shift 移动；鼠标控制视角，按住右键时左右倾斜、前后缩放。滚轮切换滤镜，中键恢复无滤镜，左键将照片复制到剪贴板。

滤镜包括电影画幅、鱼眼、不同强度的对比度和模糊、柔光、灰度、黑白、移轴、冷暖色调和复古色调。截图通过 Windows 或 macOS 图片剪贴板复制，无需保存临时图片。

使用 `/ohmycamera set freecam speed 2` 调整移动速度。设置仅保留到游戏退出。服务器不需要安装模组；远离角色时只能看到已加载的区块和实体。

项目使用 GitHub Actions 构建。需要 Java 25、Fabric Loader、Fabric API 和 Minecraft 26.2。命令仅在客户端执行，不需要服务器安装模组或给予 OP 权限。
