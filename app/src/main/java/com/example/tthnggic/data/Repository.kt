package com.example.tthnggic.data

import android.content.Context
import android.os.Build
import com.example.tthnggic.model.AppData
import com.example.tthnggic.model.AttendanceEntry
import com.example.tthnggic.model.Project
import com.example.tthnggic.model.WorkAmount
import com.example.tthnggic.model.Worker
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

class Repository(context: Context) {
    private val store = JsonStore(context.applicationContext)
    private val dateFmt = DateTimeFormatter.ISO_LOCAL_DATE // yyyy-MM-dd

    fun getProjects(): List<Project> =
        store.read().projects.sortedByDescending { it.id }

    fun getProjectById(id: Long): Project? =
        store.read().projects.firstOrNull { it.id == id }

    fun insertProject(p: Project): Long {
        val data = store.read()
        val nextId = nextProjectId(data.projects)
        val created = p.copy(id = nextId)

        store.write(data.copy(projects = data.projects + created))
        return nextId
    }

    fun updateProject(p: Project): Int {
        val data = store.read()
        val idx = data.projects.indexOfFirst { it.id == p.id }
        if (idx == -1) return 0

        val newList = data.projects.toMutableList().apply { this[idx] = p }
        store.write(data.copy(projects = newList))
        return 1
    }

    fun deleteProject(id: Long): Int {
        val data = store.read()
        val before = data.projects.size
        val newList = data.projects.filterNot { it.id == id }
        if (newList.size == before) return 0

        store.write(data.copy(projects = newList))
        return 1
    }

    private fun nextProjectId(existing: List<Project>): Long =
        (existing.maxOfOrNull { it.id } ?: 0L) + 1L

    fun getWorkers(): List<Worker> = store.read().workers.sortedBy { it.fullName.lowercase() }

    fun upsertWorker(id: String?, fullName: String, code: String, team: String) {
        val data = store.read()
        val newId = id ?: UUID.randomUUID().toString()
        val updated = Worker(newId, fullName.trim(), code.trim(), team.trim())

        val newWorkers = data.workers.filterNot { it.id == newId } + updated
        store.write(data.copy(workers = newWorkers))
    }

    fun deleteWorker(workerId: String) {
        val data = store.read()
        val newWorkers = data.workers.filterNot { it.id == workerId }
        val newAttendance = data.attendance.filterNot { it.workerId == workerId }
        store.write(data.copy(workers = newWorkers, attendance = newAttendance))
    }

    fun getAttendanceForDate(date: LocalDate): Map<String, AttendanceEntry> {
        val key = date.format(dateFmt)
        return store.read().attendance
            .filter { it.dateKey == key }
            .associateBy { it.workerId }
    }

    fun saveAttendanceForDate(date: LocalDate, entries: List<AttendanceEntry>) {
        // Replace all entries for this dateKey
        val key = date.format(dateFmt)
        val data = store.read()
        val kept = data.attendance.filterNot { it.dateKey == key }
        store.write(data.copy(attendance = kept + entries))
    }

    fun getMonthlyTotals(year: Int, month: Int): Map<String, Double> {
        val data = store.read()
        val prefix = String.format("%04d-%02d-", year, month)
        val totals = mutableMapOf<String, Double>()
        for (e in data.attendance) {
            if (!e.dateKey.startsWith(prefix)) continue
            totals[e.workerId] = (totals[e.workerId] ?: 0.0) + e.amount.value
        }
        return totals
    }

    // -------- Lunar-month totals (Âm lịch) (API 24+) --------
    // Uses ISO dateKey -> Gregorian y/m/d -> ChineseCalendar -> lunar y/m
    fun getLunarMonthlyTotals(lunarYear: Int, lunarMonth: Int): Map<String, Double> {
        if (Build.VERSION.SDK_INT < 24) {
            throw UnsupportedOperationException("Lunar month calculation requires API 24+")
        }

        val data = store.read()
        val totals = mutableMapOf<String, Double>()

        for (e in data.attendance) {
            val (ly, lm) = lunarYearMonthFromIsoApi24(e.dateKey) ?: continue
            if (ly != lunarYear || lm != lunarMonth) continue
            totals[e.workerId] = (totals[e.workerId] ?: 0.0) + e.amount.value
        }

        return totals
    }

    private fun lunarYearMonthFromIsoApi24(iso: String): Pair<Int, Int>? {
        val (y, m, d) = parseIsoYmdOrNull(iso) ?: return null

        val cal = android.icu.util.ChineseCalendar()
        cal.set(y, m - 1, d)

        val lunarYear = cal.get(android.icu.util.ChineseCalendar.EXTENDED_YEAR) - 2637
        val lunarMonth = cal.get(android.icu.util.ChineseCalendar.MONTH) + 1
        return Pair(lunarYear, lunarMonth)
    }

    private fun parseIsoYmdOrNull(iso: String): Triple<Int, Int, Int>? {
        // Expected: yyyy-MM-dd
        if (iso.length != 10 || iso[4] != '-' || iso[7] != '-') return null
        return runCatching {
            val y = iso.substring(0, 4).toInt()
            val m = iso.substring(5, 7).toInt()
            val d = iso.substring(8, 10).toInt()
            Triple(y, m, d)
        }.getOrNull()
    }

    fun defaultAmount(): WorkAmount = WorkAmount.PRESENT
}