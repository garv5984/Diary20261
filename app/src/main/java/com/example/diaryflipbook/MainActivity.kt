
package com.example.diaryflipbook

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.diaryflipbook.databinding.ActivityMainBinding
import com.google.android.material.tabs.TabLayoutMediator
import java.io.OutputStream
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: DiaryAdapter
    private lateinit var pages: List<DiaryPage>
    private lateinit var prefs: androidx.preference.PreferenceManager

    private var useSimmmcTheme = false

    private val exportLauncher = registerForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri: Uri? ->
        if (uri != null) exportAllMarkdown(uri)
    }

    private val exportCsvLauncher = registerForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri: Uri? ->
        if (uri != null) exportAllCsv(uri)
    }

    private val exportPdfLauncher = registerForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri: Uri? ->
        if (uri != null) exportAllPdf(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        pages = DiaryGenerator.generate2026()
        adapter = DiaryAdapter(pages, getSharedPreferences("notes", Context.MODE_PRIVATE))
        binding.viewPager.adapter = adapter
        binding.viewPager.orientation = ViewPager2.ORIENTATION_HORIZONTAL
        binding.viewPager.setPageTransformer(BookFlipPageTransformer())
        binding.viewPager.offscreenPageLimit = 2

        // Month tabs
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            val month = pages[position].date.month
            if (pages[position].date.dayOfMonth == 1) {
                tab.text = month.getDisplayName(TextStyle.FULL, Locale.getDefault())
            } else {
                tab.text = ""
            }
        }.attach()

        binding.toolbar.setOnMenuItemClickListener { item -> handleMenu(item) }

        binding.fabExport.setOnClickListener {
            exportLauncher.launch("Diary_2026.md")
        }
    }

    private fun handleMenu(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_next -> { binding.viewPager.currentItem = (binding.viewPager.currentItem + 1).coerceAtMost(pages.size-1); true }
            R.id.action_prev -> { binding.viewPager.currentItem = (binding.viewPager.currentItem - 1).coerceAtLeast(0); true }
            R.id.action_jump -> { showDatePicker(); true }
            R.id.action_export -> { showExportOptions(); true }
            R.id.action_theme -> { toggleTheme(); true }
            R.id.action_transformer -> { toggleTransformer(); true }
            else -> false
        }
    }

    private fun showDatePicker(){
        val dp = DatePickerDialog(this,
            { _, y, m, d ->
                val target = LocalDate.of(y, m+1, d)
                val idx = pages.indexOfFirst { it.date == target }
                if (idx >= 0) binding.viewPager.currentItem = idx
            }, 2026, 0, 1
        )
        dp.show()
    }

    private fun showExportOptions(){
        // Simple flow: export all as Markdown/CSV/PDF via SAF
        // For demo, we trigger three prompts sequentially; you can refine as a dialog
        exportLauncher.launch("Diary_2026.md")
        exportCsvLauncher.launch("Diary_2026.csv")
        exportPdfLauncher.launch("Diary_2026.pdf")
    }

    private fun toggleTheme(){
        useSimmmcTheme = !useSimmmcTheme
        // Persist choice
        getSharedPreferences("settings", Context.MODE_PRIVATE).edit().putBoolean("useSimmmcTheme", useSimmmcTheme).apply()
        recreate()
    }

    private fun toggleTransformer(){
        val useCurl = getSharedPreferences("settings", Context.MODE_PRIVATE).getBoolean("useCurl", false)
        val newVal = !useCurl
        getSharedPreferences("settings", Context.MODE_PRIVATE).edit().putBoolean("useCurl", newVal).apply()
        binding.viewPager.setPageTransformer(if (newVal) CurlPageTransformer() else BookFlipPageTransformer())
    }

    private fun exportAllMarkdown(uri: Uri){
        contentResolver.openOutputStream(uri)?.use { os ->
            val sb = StringBuilder()
            pages.forEachIndexed { i, p ->
                val title = "${p.date.dayOfMonth} ${p.date.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${p.date.year}"
                val notes = adapter.getNotesFor(p)
                sb.append("## ").append(title).append('
')
                sb.append(notes).append("

")
            }
            os.write(sb.toString().toByteArray())
        }
    }

    private fun exportAllCsv(uri: Uri){
        contentResolver.openOutputStream(uri)?.use { os ->
            val sb = StringBuilder()
            sb.append("date,notes
")
            pages.forEach { p ->
                val iso = p.date.toString()
                val notes = adapter.getNotesFor(p).replace('
', ' ').replace('"', ''')
                sb.append(iso).append(',').append('"').append(notes).append('"').append("
")
            }
            os.write(sb.toString().toByteArray())
        }
    }

    private fun exportAllPdf(uri: Uri){
        val pdf = android.graphics.pdf.PdfDocument()
        val paint = android.graphics.Paint().apply { color = android.graphics.Color.BLACK; textSize = 14f }
        val titlePaint = android.graphics.Paint().apply { color = android.graphics.Color.BLACK; textSize = 18f; isFakeBoldText = true }
        val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 points
        var pageNum = 1
        var y = 40
        var page = pdf.startPage(pageInfo)
        val canvas = page.canvas
        pages.forEach { p ->
            val title = "${p.date.dayOfMonth} ${p.date.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${p.date.year}"
            canvas.drawText(title, 40f, y.toFloat(), titlePaint)
            y += 24
            val notes = adapter.getNotesFor(p)
            for (line in wrap(notes, 80)) {
                if (y > 800) {
                    pdf.finishPage(page)
                    pageNum += 1
                    val pi = android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, pageNum).create()
                    page = pdf.startPage(pi)
                    y = 40
                }
                page.canvas.drawText(line, 40f, y.toFloat(), paint)
                y += 18
            }
            y += 18
        }
        pdf.finishPage(page)
        contentResolver.openOutputStream(uri)?.use { os -> pdf.writeTo(os) }
        pdf.close()
    }

    private fun wrap(text: String, width: Int): List<String> {
        val words = text.split(' ')
        val lines = mutableListOf<String>()
        var line = StringBuilder()
        for (w in words) {
            if (line.length + w.length + 1 > width) {
                lines.add(line.toString())
                line = StringBuilder(w)
            } else {
                if (line.isNotEmpty()) line.append(' ')
                line.append(w)
            }
        }
        if (line.isNotEmpty()) lines.add(line.toString())
        return lines
    }
}
