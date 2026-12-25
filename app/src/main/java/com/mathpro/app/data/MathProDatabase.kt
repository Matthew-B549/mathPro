package com.mathpro.app.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.mathpro.app.engine.AttemptRecord
import com.mathpro.app.model.DailyPracticeStat
import com.mathpro.app.model.GradeLevel
import com.mathpro.app.model.MathSkill
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

class MathProDatabase(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "mathpro_offline.db"
        private const val DB_VERSION = 1

        private const val TABLE_ATTEMPTS = "attempts"
        private const val TABLE_DAILY = "daily_practice"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_ATTEMPTS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                skill TEXT NOT NULL,
                grade_index INTEGER NOT NULL,
                is_correct INTEGER NOT NULL,
                timestamp_ms INTEGER NOT NULL,
                date_iso TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            "CREATE INDEX idx_attempts_grade_skill ON $TABLE_ATTEMPTS(grade_index, skill, timestamp_ms)"
        )
        db.execSQL(
            """
            CREATE TABLE $TABLE_DAILY (
                date_iso TEXT PRIMARY KEY,
                seconds_practiced INTEGER NOT NULL DEFAULT 0,
                problems_solved INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ATTEMPTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_DAILY")
        onCreate(db)
    }

    private fun todayIso(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    fun recordAttempt(
        skill: MathSkill,
        grade: GradeLevel,
        isCorrect: Boolean,
        elapsedSeconds: Int = 12
    ) {
        val db = writableDatabase
        val now = System.currentTimeMillis()
        val dateIso = todayIso()
        val coreSkill = if (skill == MathSkill.MIXED) MathSkill.ADDITION else skill

        db.beginTransaction()
        try {
            val attemptValues = ContentValues().apply {
                put("skill", coreSkill.id)
                put("grade_index", grade.index)
                put("is_correct", if (isCorrect) 1 else 0)
                put("timestamp_ms", now)
                put("date_iso", dateIso)
            }
            db.insert(TABLE_ATTEMPTS, null, attemptValues)

            val addSeconds = elapsedSeconds.coerceIn(3, 180)
            db.execSQL(
                """
                INSERT INTO $TABLE_DAILY (date_iso, seconds_practiced, problems_solved)
                VALUES (?, ?, 1)
                ON CONFLICT(date_iso) DO UPDATE SET
                    seconds_practiced = seconds_practiced + ?,
                    problems_solved = problems_solved + 1
                """.trimIndent(),
                arrayOf<Any>(dateIso, addSeconds, addSeconds)
            )
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun recordStudySeconds(seconds: Int) {
        if (seconds <= 0) return
        val db = writableDatabase
        val dateIso = todayIso()
        val safeSec = seconds.coerceIn(1, 300)
        db.execSQL(
            """
            INSERT INTO $TABLE_DAILY (date_iso, seconds_practiced, problems_solved)
            VALUES (?, ?, 0)
            ON CONFLICT(date_iso) DO UPDATE SET
                seconds_practiced = seconds_practiced + ?
            """.trimIndent(),
            arrayOf<Any>(dateIso, safeSec, safeSec)
        )
    }

    fun getAttemptsForGrade(grade: GradeLevel): List<AttemptRecord> {
        val db = readableDatabase
        val list = mutableListOf<AttemptRecord>()
        db.rawQuery(
            "SELECT skill, grade_index, is_correct, timestamp_ms FROM $TABLE_ATTEMPTS WHERE grade_index = ? ORDER BY timestamp_ms DESC",
            arrayOf(grade.index.toString())
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val skillId = cursor.getString(0)
                val gradeIdx = cursor.getInt(1)
                val correct = cursor.getInt(2) == 1
                val ts = cursor.getLong(3)
                list.add(
                    AttemptRecord(
                        skill = MathSkill.fromId(skillId),
                        grade = GradeLevel.fromIndex(gradeIdx),
                        isCorrect = correct,
                        timestampMs = ts
                    )
                )
            }
        }
        return list
    }

    fun getLast7DaysStats(): List<DailyPracticeStat> {
        val db = readableDatabase
        val map = mutableMapOf<String, Pair<Int, Int>>() // dateIso -> (seconds, problems)
        db.rawQuery("SELECT date_iso, seconds_practiced, problems_solved FROM $TABLE_DAILY", null).use { c ->
            while (c.moveToNext()) {
                map[c.getString(0)] = c.getInt(1) to c.getInt(2)
            }
        }

        val isoFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayFmt = SimpleDateFormat("EEE", Locale.US)
        val result = mutableListOf<DailyPracticeStat>()
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -6)

        for (i in 0..6) {
            val date = cal.time
            val iso = isoFmt.format(date)
            val label = if (i == 6) "Today" else dayFmt.format(date)
            val (sec, probs) = map[iso] ?: (0 to 0)
            val mins = if (sec > 0) ceil(sec / 60.0).toInt().coerceAtLeast(1) else 0
            result.add(DailyPracticeStat(iso, label, mins, probs))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return result
    }

    fun getCurrentStreakDays(): Int {
        val db = readableDatabase
        val activeDates = mutableSetOf<String>()
        db.rawQuery(
            "SELECT date_iso FROM $TABLE_DAILY WHERE seconds_practiced > 0 OR problems_solved > 0",
            null
        ).use { c ->
            while (c.moveToNext()) {
                activeDates.add(c.getString(0))
            }
        }
        if (activeDates.isEmpty()) return 0

        val isoFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        val today = isoFmt.format(cal.time)

        // If not practiced today yet, check if yesterday keeps the streak alive
        if (!activeDates.contains(today)) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
            if (!activeDates.contains(isoFmt.format(cal.time))) {
                return 0
            }
        }

        var streak = 0
        while (activeDates.contains(isoFmt.format(cal.time))) {
            streak++
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return streak
    }

    fun getTotalProblemsSolved(): Int {
        val db = readableDatabase
        db.rawQuery("SELECT COALESCE(SUM(problems_solved), 0) FROM $TABLE_DAILY", null).use { c ->
            return if (c.moveToFirst()) c.getInt(0) else 0
        }
    }

    fun clearAllProgress() {
        val db = writableDatabase
        db.delete(TABLE_ATTEMPTS, null, null)
        db.delete(TABLE_DAILY, null, null)
    }
}
