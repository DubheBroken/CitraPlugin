# Citra 功能扩展模块（Xposed / LSPatch）
这是一个用于 扩展 Citra 模拟器功能 的 Xposed 模块，用于增强官方 / MMJ 版本的交互能力，不修改模拟核心。

# 已实现的扩展功能
- 速度限制输入增强：点击速度限制时，可直接输入具体倍率数值

# 兼容性说明
适配版本：Citra 20251112 MMJ

# 使用方式
在[Releases页](https://github.com/DubheBroken/CitraPlugin/releases) 下载模块  
不同使用方式下功能完全一样
## 方式一：Xposed / LSPosed 模块模式
安装本模块，在LSPosed等模块管理器中启用本模块，勾选作用域Citra即可。

## 方式二：LSPatch 修补 APK 模式
安装本模块，在LSPatch中修补Citra并重新安装。  

## 方式三：直接安装修补版 APK

由于签名不一致，方式二和三安装时需要先卸载已有的Citra，请备份好游戏存档。  

**⚠️注意**
**Android 16 使用 LSPatch 模式可能出现闪退**

# 推荐搭配版本
推荐搭配我[基于MMJ二次魔改的 Citra](https://github.com/DubheBroken/citra/releases)使用：
- 魔改版本将速度限制上限提升至 20倍，与本模块的"直接输入倍率"功能配合食用效果更加。
