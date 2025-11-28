
package com.example.diaryflipbook

import android.content.SharedPreferences
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.diaryflipbook.databinding.ItemPageBinding
import java.time.format.TextStyle
import java.util.Locale

class DiaryAdapter(private val items: List<DiaryPage>, private val prefs: SharedPreferences) : RecyclerView.Adapter<DiaryAdapter.VH>() {
    class VH(val binding: ItemPageBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val inf = LayoutInflater.from(parent.context)
        return VH(ItemPageBinding.inflate(inf, parent, false))
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val page = items[position]
        val title = "${page.date.dayOfMonth} ${page.date.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${page.date.year}"
        holder.binding.title.text = title
        holder.binding.dow.text = page.date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
        holder.binding.pageIdx.text = "Page ${position+1}"
        val key = keyFor(page)
        val saved = prefs.getString(key, "") ?: ""
        holder.binding.notes.setText(saved)
        holder.binding.notes.addTextChangedListener(object: TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                prefs.edit().putString(key, s?.toString() ?: "").apply()
            }
        })
    }

    fun getNotesFor(page: DiaryPage): String {
        return prefs.getString(keyFor(page), "") ?: ""
    }

    private fun keyFor(page: DiaryPage) = "notes_" + page.date.toString()
}
