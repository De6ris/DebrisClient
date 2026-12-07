# DebrisClient 代码约定

## 入口与平台

- 本项目是面向 Minecraft Java Edition 的 Fabric 客户端模组，当前以 `26.4-rc-1` 为适配目标。根包的 `DebrisClient` 管理模组常量，`fabric.ModImpl` 注册 Fabric 客户端入口，`event.InitListener` 注册 MaLiLib 的配置、输入和渲染处理器。
- 平台操作放在 `util.Platform`。通过 `compat.ModReference.hasMod` 检查可选模组，再调用 `unsafe` 或 `integration` 中的集成代码。可选模组的 Mixin 放在 `mixin.compat`，用 Conditional Mixin 按模组 ID 限制加载。
- 本文未覆盖的写法参考同包的现有实现。

## Mixin 与方法

- 使用 Java 25、UTF-8、四空格缩进和显式导入。优先使用 Minecraft 或 Fabric API 公开接口及事件。
- 禁用反射和 `@Redirect`。访问私有成员时优先使用 `@Accessor`、`@Invoker` 或 `@Shadow`。包装调用使用 `@WrapOperation`，通过 `Operation.call` 保留原调用。只调整表达式结果时使用 `@ModifyExpressionValue`。
- 升级 Minecraft 时检查 `debrisclient.accesswidener`、Mixin 目标描述符和调用时序。注入方法保持单一职责，可提前返回的条件放在前面。

## 构建与依赖

- 使用仓库的 Gradle Wrapper、Fabric Loom 和 Java 25。Windows 下运行 `./gradlew.bat assemble` 生成构件，与仓库的 CI 构建任务一致。本机 JDK、Gradle 缓存及代理通过环境变量或本地命令行配置。
- 在 `gradle/libs.versions.toml` 固定依赖版本。选择与目标 Minecraft 匹配的构件。预发布阶段可使用已经发布到仓库且核验过的固定提交构件。
- Fabric Loader、Fabric API 和 MaLiLib 是客户端启动依赖。通过 `compileOnly` 保留未适配目标版本的可选集成接口，并只将已验证兼容的模组加入开发客户端运行时。切换到 26.4 正式版时重新核验这些依赖和 Mixin。

## 客户端冒烟测试

- 参考 `.agent/forge-client-smoke.zip` 的隔离方式，在 `.agent/fabric-client-smoke` 内维护 Fabric GameTest 的 Gradle init 脚本、PowerShell 启动脚本与场景源码。
- 从项目根目录运行 `& ./.agent/fabric-client-smoke/test-client.ps1`。测试在独立的 `.agent/client-smoke` 子目录启动客户端、进入临时世界、打开暂停菜单和 DebrisClient 配置界面、截图并验证 Escape 返回游戏。输入由 Fabric GameTest 在游戏进程内模拟。
- 成功以客户端正常退出、显式通过标记及两张截图为准。运行需要可用的图形后端，必要时传入 `-GraphicsBackend opengl` 或 `-GraphicsBackend vulkan`。

## 配置与界面

- 在 `DCCommonConfig` 或 `InventoryConfig` 中声明配置和热键，使用现有列表登记，行为在 `Callbacks` 中绑定。
- 界面放在 `gui`，复用 MaLiLib 配置控件或 Minecraft 原版控件。打开子界面时保留父界面供返回。界面文字写入 `assets/debrisclient/lang` 的中英文语言文件，通用按钮复用原版语言键。
- 导航和实体选择等客户端配置界面允许游戏继续运行。拼音搜索通过 `PinYinSupport.available()` 检查可选依赖，并复用现有匹配逻辑。
- 自定义列表编辑器通过 `ConfigStringList#setStrings` 提交变更以触发回调，再通过 `ConfigManager#onConfigsChanged` 保存。
