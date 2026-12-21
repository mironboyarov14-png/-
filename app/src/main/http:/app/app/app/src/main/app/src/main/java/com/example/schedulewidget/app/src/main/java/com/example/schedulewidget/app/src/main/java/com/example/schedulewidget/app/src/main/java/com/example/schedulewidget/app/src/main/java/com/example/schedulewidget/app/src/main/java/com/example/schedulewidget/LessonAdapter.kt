package com.example.schedulewidget

import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.recyclerview.widget.RecyclerView

class LessonAdapter(
    private val items: MutableList<Lesson>,
    private val slots: List<TimeSlot>
) : RecyclerView.Adapter<LessonAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val num: EditText = view.findViewById(R.id.et_num)
        val time: EditText = view.findViewById(R.id.et_time)
        val name: EditText = view.findViewById(R.id.et_name)
        val teacher: EditText = view.findViewById(R.id.et_teacher)
        val room: EditText = view.findViewById(R.id.et_room)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_lesson, parent, false)
        return VH(v)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val lesson = items[position]
        val slot = slots.getOrNull(position)

        holder.num.setText((position + 1).toString())
        holder.num.isEnabled = false
        holder.time.setText(if (slot != null) "${slot.start}–${slot.end}" else "")
        holder.time.isEnabled = false

        holder.name.setText(lesson.name)
        holder.teacher.setText(lesson.teacher)
        holder.room.setText(lesson.room)

        (holder.name.tag as? TextWatcher)?.let { holder.name.removeTextChangedListener(it) }
        (holder.teacher.tag as? TextWatcher)?.let { holder.teacher.removeTextChangedListener(it) }
        (holder.room.tag as? TextWatcher)?.let { holder.room.removeTextChangedListener(it) }

        fun watcher(field: String): TextWatcher {
            return object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    val old = items.getOrNull(position) ?: return
                    items[position] = when (field) {
                        "name" -> old.copy(name = s?.toString() ?: "")
                        "teacher" -> old.copy(teacher = s?.toString() ?: "")
                        else -> old.copy(room = s?.toString() ?: "")
                    }
                }
            }
        }

        val wn = watcher("name").also {
            holder.name.tag = it
            holder.name.addTextChangedListener(it)
        }
        val wt = watcher("teacher").also {
            holder.teacher.tag = it
            holder.teacher.addTextChangedListener(it)
        }
        val wr = watcher("room").also {
            holder.room.tag = it
            holder.room.addTextChangedListener(it)
        }
    }
}
