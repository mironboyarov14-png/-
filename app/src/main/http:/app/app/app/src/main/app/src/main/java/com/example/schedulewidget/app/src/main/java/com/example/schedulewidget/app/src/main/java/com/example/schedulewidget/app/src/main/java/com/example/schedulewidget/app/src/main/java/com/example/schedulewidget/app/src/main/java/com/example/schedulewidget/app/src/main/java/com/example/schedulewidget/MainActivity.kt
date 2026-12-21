package com.example.schedulewidget

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.tabs.TabLayout

class MainActivity : AppCompatActivity() {

    private var days: MutableList<MutableList<Lesson>> = mutableListOf()
    private lateinit var slots: MutableList<TimeSlot>
    private var selectedDay = 0

    private lateinit var adapter: LessonAdapter
    private lateinit var rv: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        WidgetUpdateReceiver.start(this)

        slots = ScheduleRepository.loadSlots(this)
        days = ScheduleRepository.loadDays(this)

        for (d in 0..6) {
            while (days[d].size < slots.size) {
                days[d].add(Lesson("", "", ""))
            }
        }

        rv = findViewById(R.id.rvLessons)
        rv.layoutManager = LinearLayoutManager(this)

        val tabs = findViewById<TabLayout>(R.id.tabDays)
        val dayNames = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
        dayNames.forEach { tabs.addTab(tabs.newTab().setText(it)) }

        adapter = LessonAdapter(days[selectedDay], slots)
        rv.adapter = adapter

        tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                selectedDay = tab?.position ?: 0
                while (days[selectedDay].size < slots.size) {
                    days[selectedDay].add(Lesson("", "", ""))
                }
                adapter = LessonAdapter(days[selectedDay], slots)
                rv.adapter = adapter
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            for (d in 0..6) {
                while (days[d].size < slots.size) {
                    days[d].add(Lesson("", "", ""))
                }
            }
            ScheduleRepository.saveDays(this, days)
            ScheduleRepository.saveSlots(this, slots)
            ScheduleWidgetProvider.refreshAll(this)
            Toast.makeText(this, "Сохранено. Виджет обновлён.", Toast.LENGTH_SHORT).show()
        }

        val etSlots = findViewById<EditText>(R.id.etSlots)
        etSlots.setText(slots.joinToString("\n") { "${it.start}-${it.end}" })

        findViewById<Button>(R.id.btnSaveSlots).setOnClickListener {
            val lines = etSlots.text.toString().lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
            val newSlots = mutableListOf<TimeSlot>()
            for (line in lines) {
                val parts = line.split("-", "–").map { it.trim() }
                if (parts.size == 2) newSlots.add(TimeSlot(parts[0], parts[1]))
            }
            if (newSlots.isNotEmpty()) {
                slots = newSlots
                for (d in 0..6) {
                    while (days[d].size < slots.size) days[d].add(Lesson("", "", ""))
                    while (days[d].size > slots.size) days[d].removeAt(days[d].size - 1)
                }
                adapter = LessonAdapter(days[selectedDay], slots)
                rv.adapter = adapter
                ScheduleRepository.saveSlots(this, slots)
                ScheduleWidgetProvider.refreshAll(this)
                Toast.makeText(this, "Время обновлено", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
