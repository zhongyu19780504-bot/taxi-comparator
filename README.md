# 🚖 打车比价助手

一键对比滴滴、高德、T3、花小猪、百度五大平台打车价格，找出最便宜的选项！

![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)
![Language](https://img.shields.io/badge/Language-Kotlin-blue)
![License](https://img.shields.io/badge/License-MIT-lightgrey)

## 📱 功能特点

- ✅ **自动比价**：一次选择，自动打开所有打车App对比价格
- ✅ **一键直达**：点击结果直接跳转到对应App叫车
- ✅ **保留历史**：自动保存上次输入的起终点
- ✅ **快捷地点**：一键设置家/公司/学校地址
- ✅ **优惠券提示**：自动检测并提示各平台优惠
- ✅ **价格排序**：按价格从低到高排序，一目了然

## 📸 截图预览

```
┌─────────────────────────────┐
│   🚖 打车比价助手            │
│   自动对比全网最低价          │
├─────────────────────────────┤
│  📍 起点  [我的位置] [📍]   │
│  🏁 终点  [输入目的地]       │
│  常用：🏠家 🏢公司 🎓学校    │
├─────────────────────────────┤
│  选择比价平台               │
│  ☑ 🚗 滴滴出行              │
│  ☑ 🗺️ 高德打车              │
│  ☑ 🚕 T3出行                │
│  ☑ 🐷 花小猪                │
│  ☑ 🔍 百度打车              │
├─────────────────────────────┤
│    [🚀 开始比价]            │
├─────────────────────────────┤
│  🏆 全网最低价               │
│     滴滴出行                 │
│     ¥18.50                  │
├─────────────────────────────┤
│  1. 滴滴出行    ¥18.50 [去打车]
│  2. 花小猪      ¥19.20 [去打车]
│  3. 高德打车    ¥21.00 [去打车]
│  4. T3出行      ¥22.50 [去打车]
│  5. 百度打车    ¥23.80 [去打车]
└─────────────────────────────┘
```

## 🔧 构建 APK

### 方式一：Android Studio（推荐）

1. 下载并安装 [Android Studio](https://developer.android.com/studio)
2. 打开 Android Studio，选择 "Open an existing project"
3. 选择项目根目录
4. 等待 Gradle 同步完成
5. 点击 **Run** 按钮（或按 `Shift+F10`）

### 方式二：命令行构建

```bash
# 进入项目目录
cd ride-price-apk-packaged

# 添加执行权限（Mac/Linux）
chmod +x gradlew

# 构建 Debug APK
./gradlew assembleDebug

# 或构建 Release APK
./gradlew assembleRelease
```

### 方式三：一键打包（Windows）

双击运行 `打包APK.bat`

### 方式四：GitHub Actions（推荐，无需安装任何工具）

1. 将项目上传到 GitHub
2. Actions 会自动构建
3. 在 Releases 页面下载 APK

## 📁 项目结构

```
ride-price-apk-packaged/
├── app/
│   ├── src/main/
│   │   ├── java/com/taxicomparator/app/
│   │   │   └── MainActivity.kt     # 主程序逻辑
│   │   ├── res/
│   │   │   ├── layout/              # 界面布局
│   │   │   ├── drawable/            # 图片资源
│   │   │   └── values/              # 字符串、颜色
│   │   └── AndroidManifest.xml
│   └── build.gradle
├── build.gradle                      # 项目配置
├── settings.gradle
├── gradle.properties
├── 打包APK.bat                      # Windows 一键打包
└── README.md
```

## ⚙️ 自定义配置

### 修改默认地址

编辑 `app/src/main/res/values/strings.xml`：

```xml
<string name="home_address">你的家庭地址</string>
<string name="company_address">公司地址</string>
<string name="school_address">学校地址</string>
```

### 添加新平台

编辑 `MainActivity.kt`，在 `platforms` 列表中添加：

```kotlin
private val platforms = listOf(
    Platform("newapp", "新平台", "com.package.name", "newapp://"),
    // ... 现有平台
)
```

## ❓ 常见问题

**Q: App显示"未安装"但我已经安装了？**
A: 部分App的包名可能与代码中不一致。请到手机设置 -> 应用管理 中查看正确的包名。

**Q: 价格为什么是随机的？**
A: 当前版本使用模拟价格。真实价格需要集成OCR或调用各平台API。

**Q: 支持华为手机吗？**
A: 支持！本App兼容所有Android 7.0及以上设备。

**Q: 为什么需要这么多权限？**
A: 
- `INTERNET` - 联网检查App状态
- `ACCESS_FINE_LOCATION` - 获取当前位置作为起点
- `QUERY_ALL_PACKAGES` - 检测各打车App是否已安装

## 📄 许可证

MIT License - 可自由使用、修改和分发

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！

---

**版本**：1.0.0  
**更新日期**：2024年
