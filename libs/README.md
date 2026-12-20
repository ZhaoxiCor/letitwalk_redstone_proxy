# libs

构建本模组需要将下列第三方 mod jar 复制到此目录。这些文件不纳入仓库：

- `let_it_walk-1.0.0.jar`
- `sable-neoforge-1.21.1-2.0.6.jar`
- `sable-companion-common-1.21.1-1.6.0.jar`（从 Sable jar 内的 `META-INF/jarjar/sable-companion-common-1.21.1-1.6.0.jar` 提取）

`build.gradle` 仅将它们作为 `compileOnly` 依赖使用。
