
package com.example.diaryflipbook

import java.time.LocalDate

object DiaryGenerator {
    fun generate2026(): List<DiaryPage> {
        val start = LocalDate.of(2026,1,1)
        val end = LocalDate.of(2026,12,31)
        val pages = mutableListOf<DiaryPage>()
        var cur = start
        while (!cur.isAfter(end)) {
            pages.add(DiaryPage(cur))
            cur = cur.plusDays(1)
        }
        return pages
    }
}
