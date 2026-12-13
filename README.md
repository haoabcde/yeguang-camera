<div align="center">
  <img src="app/src/main/res/drawable-nodpi/yeguang_launcher_art.png" width="80" alt="">
  <h1>页光相机</h1>
  <p><strong>纸稿扫成 PDF，清单转成 Excel</strong></p>
  <p>Android 9+ · 离线识别印刷与手写稿</p>
  <p>
    <a href="https://github.com/haoabcde/yeguang-camera/releases/download/v1.0.0-rc.16/YeguangCamera-1.0.0-rc.16-arm64.apk"><strong>下载 APK (rc.16)</strong></a> ·
    <a href="https://github.com/haoabcde/yeguang-camera/releases">版本</a> ·
    <a href="https://github.com/haoabcde/yeguang-camera/releases/download/v1.0.0-rc.16/editable-table-example.xlsx">Excel 示例</a>
  </p>
</div>

<br>

<p align="center">
  <a href="docs/images/scan-corners.png"><img src="docs/images/scan-corners.png" width="31%" alt="拖动四个角，框选倾斜的采购清单"></a>&nbsp;
  <a href="docs/images/scan-enhanced.png"><img src="docs/images/scan-enhanced.png" width="31%" alt="校正透视并提亮纸面，保留红色印章"></a>&nbsp;
  <a href="docs/images/scan-review.png"><img src="docs/images/scan-review.png" width="31%" alt="在手机上校对识别出的 13 行 6 列表格"></a>
</p>
<p align="center"><sub>四角裁切　→　画质增强　→　表格校对</sub></p>

## 从照片到 Excel

将这张[示例采购单](app/src/androidTest/assets/printed-table.jpg)保存到手机，试试把它转成一张 13 行、6 列的表格。

1. **导入照片**　在首页点「导入照片」，选取采购单。拖动四个角对齐纸边，点「应用裁切」。在「增强」里调整画质，再保存文档。
2. **提取表格**　在文档详情里点「提取表格」→「印刷」。双指缩放表格，拖动列标或行号的边界调整大小。
3. **对照原图**　点「看原图」，检查编号、单位和金额。第三张截图里，「1000 枚」被读成了 `1000$`。点 `C9` 就能改正。
4. **导出 Excel**　点右上角「导出 Excel」，选好保存位置，得到可继续编辑的 `.xlsx` 文件。

> 手写清单请在拍摄前选「提取表格」→「手写或混合」。先核对存疑项，列没对齐时可在校对菜单里按原图调整分列。识别结果明显不可靠时，应用会提示重试，并保留原图和已有校对稿。[了解识别限制](docs/recognition-quality.md)

## 常用功能

在首页点「拍照扫描」，拍前就能选模式。已有照片或 PDF，可以直接打开「工具」。

| 入口 | 操作 |
| --- | --- |
| 相机 → 扫描文件 | 默认连拍。点右下角缩略图，长按拖动调整页序，合成一份 PDF。 |
| 相机 → 扫描证件 | 分别拍摄正反面，合在一页预览。 |
| 相机 → 提取文字 | 选择印刷或手写，对照原稿改字，导出 Word。 |
| 相机 → 提取表格 | 对照照片检查分列、编号和金额，导出 Excel。 |
| 相机 → 扫码 | 拍下二维码读取内容。已有截图可用「工具」里的「读二维码」。 |
| 工具 → 文档增强 | 减淡纸面阴影，提亮背景，让字迹更清晰。 |
| 工具 → 书页处理 | 拆分对开页，或预览书页展平效果。应用后仍可恢复原稿。 |
| 工具 → PDF | 合并、拆分、调整页序或压缩文件，也可转成图片、Word 或 Excel。 |
| 文件 → 搜索 | 按文件名、已识别的正文或编号查找，回到命中页或单元格。 |

**原件和校对稿保存在手机上。** 识别模型随应用安装，第一次使用也可以离线。需要备份或换机时，请先把重要文件导出到应用之外。

## 下载与版本

**[下载页光相机 rc.16 · ARM64 APK · 200.7 MB](https://github.com/haoabcde/yeguang-camera/releases/download/v1.0.0-rc.16/YeguangCamera-1.0.0-rc.16-arm64.apk)**　[版本说明](https://github.com/haoabcde/yeguang-camera/releases/tag/v1.0.0-rc.16) · [SHA-256 校验文件](https://github.com/haoabcde/yeguang-camera/releases/download/v1.0.0-rc.16/SHA256SUMS.txt)

适用于 Android 9 及以上的 ARM64 手机。此预发布版沿用开发验收签名，已安装同签名旧版的用户可直接覆盖更新。

本版比上一版少下载 **15.2 MB**，完整保留离线识别和书页展平模型。首页可以继续校对草稿，调整大表格的行高和列宽更流畅。导出时可在同一面板选择整份 PDF 或当前页图片。[体积对比与构建说明](docs/apk-size.md#rc16-arm64)

rc.16 在 Android 16 ARM64 模拟器上通过了 **150 项测试**。20 张印刷表格和 6 份手写样本的输出与上一版一致。不同手机的相机表现和处理速度仍需真机验证。[查看测试方法与结果](docs/validation.md)

## 本地构建

准备 JDK 17、Android SDK Platform 36 和 Build Tools 36.0.0，设置 `JAVA_HOME` 与 `ANDROID_HOME`，在项目根目录运行以下命令。

```sh
./gradlew :app:assembleDebug
```

调试包位于 `app/build/outputs/apk/debug/`，默认包含 ARM64 和 x86_64。首次构建需要联网下载依赖。

<details>
<summary>仅构建 ARM64 手机版本，或在设备上运行测试</summary>

```sh
# 仅打包 ARM64 架构
./gradlew -PscanAbis=arm64-v8a :app:assembleDebug

# 连接手机或启动模拟器后运行
./gradlew :app:connectedDebugAndroidTest
```

要复现 200.7 MB 的精简版，还需[从源码编译 OpenCV 的指定模块](docs/apk-size.md#rc16-arm64)。部分测试需要另行准备[外部样张](docs/validation.md)。

</details>

---

[产品设计](design/产品页面与功能架构.md)　·　[扫描功能调研](docs/quark-research.md)　·　[Apache 2.0 许可证](LICENSE)　·　[第三方组件与模型](THIRD_PARTY_NOTICES.md)
