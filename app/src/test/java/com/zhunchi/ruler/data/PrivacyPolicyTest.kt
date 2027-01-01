package com.zhunchi.ruler.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrivacyPolicyTest {

    @Test
    fun developerIdentityMatchesTheConfirmedStoreProfile() {
        assertEquals("陈名洋", PrivacyPolicy.DEVELOPER_NAME)
        assertEquals("myaiwa@outlook.com", PrivacyPolicy.CONTACT_EMAIL)
        assertEquals("准尺", PrivacyPolicy.APP_NAME)
        assertEquals("com.zhunchi.ruler", PrivacyPolicy.PACKAGE_NAME)
    }

    @Test
    fun publicPolicyUrlIsTheLiveHttpsSite() {
        assertEquals("https://m-y-chen.github.io/zhunchi/privacy.html", PrivacyPolicy.PUBLIC_URL)
        assertTrue(PrivacyPolicy.PUBLIC_URL.startsWith("https://"))
        assertFalse(PrivacyPolicy.PUBLIC_URL.contains("example"))
    }

    @Test
    fun policyCoversTheRequiredDisclosures() {
        assertTrue(PrivacyPolicy.sections.size >= 10)
        assertEquals(PrivacyPolicy.sections.size, PrivacyPolicy.sections.map { it.title }.distinct().size)
        val allText = PrivacyPolicy.sections.flatMap { listOf(it.title) + it.paragraphs }.joinToString("\n")
        for (keyword in listOf(
            "不收集",
            "不上传",
            "SharedPreferences",
            "INTERNET",
            "RECORD_AUDIO",
            "麦克风",
            "磁力计",
            "加速度计",
            "测量记录",
            "第三方 SDK",
            "清除校准数据",
            "未成年人",
            "政策更新",
            "陈名洋",
            "myaiwa@outlook.com",
        )) {
            assertTrue("policy should mention $keyword", allText.contains(keyword))
        }
        assertTrue(PrivacyPolicy.sections.all { section -> section.paragraphs.isNotEmpty() && section.paragraphs.none { it.isBlank() } })
    }

    @Test
    fun consentVersionAndSummaryAreReadyForTheGate() {
        assertTrue(PrivacyPolicy.VERSION.matches(Regex("\\d{4}-\\d{2}-\\d{2}(\\.\\d+)?")))
        assertTrue(PrivacyPolicy.EFFECTIVE_DATE.contains("2027"))
        assertTrue(PrivacyPolicy.UPDATED_DATE.contains("2027"))
        assertTrue(PrivacyPolicy.summary.size >= 5)
        assertTrue(PrivacyPolicy.summary.all { it.isNotBlank() })
        assertTrue(PrivacyPolicy.summary.any { it.contains("麦克风") })
    }
}
