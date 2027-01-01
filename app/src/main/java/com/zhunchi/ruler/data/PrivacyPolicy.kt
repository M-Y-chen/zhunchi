package com.zhunchi.ruler.data

/** A titled group of policy paragraphs shown in-app and mirrored on the public page. */
data class PolicySection(
    val title: String,
    val paragraphs: List<String>,
)

/**
 * Single source of truth for the developer identity and privacy commitments shown
 * in the first-launch consent gate, the in-app policy and the public policy page.
 *
 * Bump [VERSION] whenever the policy changes in a way that requires fresh consent:
 * [RulerApp] compares the stored version with this value and shows the gate again
 * on mismatch.
 */
object PrivacyPolicy {
    const val VERSION = "2027-01-01.1"
    const val EFFECTIVE_DATE = "2027年1月1日"
    const val UPDATED_DATE = "2027年1月1日"

    const val APP_NAME = "准尺"
    const val PACKAGE_NAME = "com.zhunchi.ruler"
    const val DEVELOPER_NAME = "陈名洋"
    const val CONTACT_EMAIL = "myaiwa@outlook.com"
    const val PUBLIC_URL = "https://m-y-chen.github.io/zhunchi/privacy.html"

    val summary: List<String> = listOf(
        "无网络权限，也没有账号、统计、推送或崩溃上报 SDK。",
        "仅在你开始分贝测量时请求麦克风权限；音频只在本机实时计算，不录音、不保存、不上传。",
        "磁场计与水平仪读取本机磁力计、加速度计，数据只在本机实时处理，无需额外权限。",
        "校准值、单位偏好、麦克风校准偏移、水平归零值、隐私同意版本与最多 100 条测量记录只保存在本机。",
        "可逐条删除或清空测量记录、清除校准与归零值，或卸载应用删除全部数据。",
    )

    val sections: List<PolicySection> = listOf(
        PolicySection(
            title = "一、我们收集哪些信息",
            paragraphs = listOf(
                "准尺是一款纯离线的现场测量工具箱，包含屏幕直尺、分贝计、磁场计、水平仪和本地测量记录。我们不收集、不保存、不上传、不共享任何个人信息，也不要求你注册或登录账号。",
                "分贝计只在你点击「开始测量」后访问麦克风，用于在本机计算当前声级、峰值、平均与趋势；原始音频不写入存储、不上传，也不会在后台录音。磁场计与水平仪使用本机磁力计、加速度计，传感器数据只在本机实时处理。",
                "应用不读取设备标识符、位置、通讯录、短信、照片、文件或相机，也不进行用户行为分析、个性化推荐或自动化决策。",
            ),
        ),
        PolicySection(
            title = "二、仅在设备本地保存的数据",
            paragraphs = listOf(
                "为了完成校准、保持使用习惯并保存你的测量记录，应用会在本机应用私有目录的 SharedPreferences（zhunchi_prefs）中保存：直尺校准值（px/mm、参照物名称与长度、屏幕签名、保存时间）、当前单位偏好、隐私政策同意版本、分贝计校准偏移、水平仪归零值，以及你主动保存的测量记录。",
                "测量记录包含测量类型（直尺、分贝、磁场、水平仪）、读数、补充信息与保存时间，最多保留 100 条；只有在你点击「保存读数」时才会写入。",
                "A/B 标线的位置只在本次使用期间保留在内存中，不写入持久化存储，冷启动后复位；分贝计处理的原始音频始终不落盘。",
                "应用已关闭系统备份（allowBackup=false），上述数据不参与云备份或设备迁移，也不会上传到我们的服务器——我们没有任何服务器。",
                "你可以在「测量记录」中逐条删除或清空全部记录，在「关于 → 清除校准数据」中删除直尺校准，在分贝计或水平仪里修改或清除校准值，在系统设置中清除应用数据，或卸载应用来删除全部本地数据。",
            ),
        ),
        PolicySection(
            title = "三、权限说明",
            paragraphs = listOf(
                "应用的 AndroidManifest 不声明 INTERNET，也不声明存储、相机、位置、通讯录等权限。为了让分贝计工作，Manifest 只额外声明麦克风权限 RECORD_AUDIO；它只会在你首次点击分贝计「开始测量」时按系统流程请求。",
                "拒绝麦克风权限不影响屏幕直尺、磁场计、水平仪与测量记录；分贝计会在你离开页面、暂停测量或应用退到后台时停止读取麦克风并释放录音资源，不做后台录音。",
                "磁场计与水平仪读取的磁力计、加速度计属于本机传感器，不需要运行时权限；传感器读数只在本机用于实时显示，除非你主动点击保存，否则不会写入存储。",
                "APK 中会自动合并一条 AndroidX 的签名级内部权限 com.zhunchi.ruler.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION，用于系统动态接收器的安全隔离。该权限不向用户申请，不涉及网络访问或个人信息收集。",
            ),
        ),
        PolicySection(
            title = "四、第三方 SDK 与对外提供",
            paragraphs = listOf(
                "应用不集成广告、统计、推送、崩溃上报、登录、支付、地图或社交分享 SDK，也没有任何第三方追踪代码。",
                "我们不会出售、出租、交换或以其他方式向任何第三方提供你的个人信息；由于应用不收集个人信息，也不存在对外提供或跨境传输的数据。",
            ),
        ),
        PolicySection(
            title = "五、数据安全与留存",
            paragraphs = listOf(
                "校准、设置与测量记录仅保存在你的设备的应用私有存储中，受 Android 应用沙箱保护。应用不设服务器，不进行云端同步；原始音频不会被留存。",
                "本地数据会保留到你主动删除、清除应用数据或卸载应用为止；卸载后系统会删除应用私有目录。",
            ),
        ),
        PolicySection(
            title = "六、你的权利",
            paragraphs = listOf(
                "你有权了解、更正或删除与本应用有关的本地数据。由于我们不收集、不保存你的个人信息，也没有账号系统，无需申请账号删除。",
                "删除方式：在「测量记录」中逐条删除或清空记录，在「关于」中清除直尺校准数据，在分贝计或水平仪中清除校准值，或在系统设置中清除应用数据、卸载应用。若你对隐私处理有任何疑问，可通过下方邮箱联系我们。",
            ),
        ),
        PolicySection(
            title = "七、未成年人保护",
            paragraphs = listOf(
                "准尺是一组通用现场测量工具，不专门面向儿童或未成年人设计。我们不主动收集任何人的个人信息，也不会收集未成年人的个人信息。",
            ),
        ),
        PolicySection(
            title = "八、政策更新",
            paragraphs = listOf(
                "本政策可能因功能或法规变化而更新，更新后会在本页面和 App 内标明更新日期与版本。若处理方式发生需要重新取得同意的变化（例如新增麦克风权限），App 会在下次启动时再次展示隐私同意说明。",
            ),
        ),
        PolicySection(
            title = "九、官网与网页版试尺",
            paragraphs = listOf(
                "官网的在线试尺只把校准值、缩放信息和语言偏好保存在你的浏览器 localStorage 中，不会上传；网页不加载分析、广告或第三方脚本。网页版不包含麦克风分贝计、磁场计或水平仪。",
                "官网托管在 GitHub Pages，托管服务方可能按其隐私政策记录常规访问日志（如 IP 地址、请求时间）；这不是本应用收集的数据。",
            ),
        ),
        PolicySection(
            title = "十、联系我们",
            paragraphs = listOf(
                "开发者：陈名洋",
                "联系邮箱：myaiwa@outlook.com",
                "应用名称：准尺；包名：com.zhunchi.ruler",
                "公开政策地址：https://m-y-chen.github.io/zhunchi/privacy.html",
                "我们会在收到邮件后尽快回复，通常不超过 15 个工作日。",
            ),
        ),
    )
}
