package com.papernotes.app.data

/** 笔记模型。0.3.0 阶段用内存假数据，0.4.0 换成 Room 实体。 */
data class Note(
    val id: Long,
    val title: String,
    val body: String,
    val pinned: Boolean = false,
    val archived: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
) {
    val preview: String get() = body.take(42)
    val dateText: String get() = dateOf(updatedAt)
}

fun dateOf(ts: Long): String {
    val dayFmt = java.text.SimpleDateFormat("yyyy年M月d日", java.util.Locale.CHINA)
    val timeFmt = java.text.SimpleDateFormat("HH:mm", java.util.Locale.CHINA)
    return if (kotlin.math.abs(ts - System.currentTimeMillis()) > 86_400_000L) {
        dayFmt.format(java.util.Date(ts))
    } else {
        "${dayFmt.format(java.util.Date(ts))} ${timeFmt.format(java.util.Date(ts))}"
    }
}

object FakeNotes {
    private fun t(daysAgo: Int, hour: Int, minute: Int): Long {
        val cal = java.util.Calendar.getInstance(java.util.TimeZone.getDefault())
        cal.add(java.util.Calendar.DAY_OF_YEAR, -daysAgo)
        cal.set(java.util.Calendar.HOUR_OF_DAY, hour)
        cal.set(java.util.Calendar.MINUTE, minute)
        return cal.timeInMillis
    }

    val all: List<Note> = listOf(
        Note(1, "给纸墨排版定稿", "朱砂只用在印章和强调上，正文永远墨色。标题用衬线，正文用无衬线，行高 1.7，卡片圆角 20dp。\n今天把动效节奏也定了：入场错峰 35ms，弹簧阻尼 0.72。",
            pinned = true, createdAt = t(1, 9, 12), updatedAt = t(0, 15, 40)),
        Note(2, "周四读书会提纲", "一、《如何阅读一本书》检视阅读四问；二、纸质笔记本的三种用法；三、速写练习 15 分钟。\n带三支笔：朱砂、墨、淡褐。", createdAt = t(2, 20, 5), updatedAt = t(1, 8, 30)),
        Note(3, "采购清单", "宣纸一刀、毛边纸两刀、朱砂印泥、松烟墨条、狼毫小楷。\n预算 400 以内，印泥别贪便宜。", createdAt = t(3, 12, 0), updatedAt = t(2, 21, 15)),
        Note(4, "纸感调研笔记", "摸过六种纸：米黄道林最像「纸」，冷白胶版纸像屏幕。\n结论：底色 #F6F1E7，卡面 #FFFDF7，描边 #E3DACA。",
            createdAt = t(5, 10, 30), updatedAt = t(3, 9, 0)),
        Note(5, "给妈妈的信（草稿）", "妈，天冷了，记得穿那件枣红色的外套。我下个月回家，给你带新茶。\n——还没写完，别删。", createdAt = t(7, 22, 40), updatedAt = t(6, 23, 10)),
        Note(6, "散步路线", "老城南门 → 梧桐巷 → 邮局旧址 → 江边。全程四十分钟。\n春天去邮局后面看玉兰。", createdAt = t(9, 7, 20), updatedAt = t(8, 18, 45)),
        Note(7, "声音收藏", "雨打芭蕉、地铁报站、自行车铃、卖栀子花。\n下雨天录一段，配白噪音做睡前音。", createdAt = t(12, 21, 0), updatedAt = t(10, 21, 30)),
        Note(8, "待办：把旧账本数字化", "2019 年之前的账本都在樟木箱子里。扫描二维码建索引，标签用年份。\n周末开箱，先拍封面。", createdAt = t(15, 14, 10), updatedAt = t(13, 10, 25)),
    )
}
