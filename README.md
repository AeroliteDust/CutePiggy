# Cute Piggy · 可爱猪

<img src="src/main/resources/logo.png" alt="可爱猪" width="400">

可爱猪（`cute_piggy`）是面向 Minecraft Java 26.1.2 的 NeoForge 模组。[CutePiggyEntity](src/main/java/net/cutepiggy/entity/CutePiggyEntity.java) 继承原版 `Pig`，并注册为独立的实体类型。

本项目在程序开发过程中使用了 GPT 辅助。

## 工作区结构

Java 源码位于 [net.cutepiggy](src/main/java/net/cutepiggy)，通用入口为 [CutePiggyMod](src/main/java/net/cutepiggy/CutePiggyMod.java)，客户端入口为 [PiggyClient](src/main/java/net/cutepiggy/client/PiggyClient.java)。

- `entity/` 实现实体行为、驯服和骑乘，`network/` 负责同步信任进度。
- `client/` 负责模型、渲染和动画播放，骨骼与动画数据见 [pig.json](src/main/resources/assets/cute_piggy/pig.json)。
- `init/` 注册实体与物品，`configuration/` 定义配置项，`world/` 处理群系生成规则。

[src/main/resources](src/main/resources) 下的 `assets/` 存放客户端资源，`data/` 存放生成规则、掉落表、交易和标签。

## 构建与调试

用 JDK 25 将仓库根目录作为 Gradle 工程导入。[gradle.properties](gradle.properties) 中的 `neo_version` 指定开发版本（26.1.2.130），`neo_min_version` 指定最低兼容版本（26.1.2.71）。

在项目根目录运行 `./gradlew build`（Windows 下用 `.\gradlew.bat build`），生成的 JAR 位于 `build/libs/`。将 `build` 换成 `runClient` 或 `runServer` 即可启动开发客户端或服务端。

## 许可

代码采用 [MIT 许可](LICENSE-CODE.txt)。模型、贴图、动画等[美术资产](LICENSE-ASSETS.txt)由[异星之尘](https://www.mcmod.cn/author/26694.html)保留所有权利。
