package com.pulsealarm.app.domain.progress

import com.pulsealarm.app.data.local.entity.AlarmEventEntity

data class DisciplineStats(
    val score: Int,
    val morningsPct: Int,
    val exercisePct: Int,
    val speedPct: Int,
    val totalEvents: Int,
    val completed: Int,
    val totalReps: Int
)

object DisciplineCalculator {
    fun compute(events: List<AlarmEventEntity>): DisciplineStats {
        val total = events.size
        if (total == 0) return DisciplineStats(0, 0, 0, 0, 0, 0, 0)

        val completed = events.count { it.result == "COMPLETED" }
        val morningsPct = ((completed.toFloat() / total) * 100).toInt()

        val reqSum = events.sumOf { it.repsRequired }.coerceAtLeast(1)
        val doneSum = events.sumOf { it.repsDone }
        val exercisePct = ((doneSum.toFloat() / reqSum) * 100).toInt().coerceIn(0, 100)

        // speed: how fast they started after ring (<=10s = 100%, >120s = 0%)
        val speeds = events.filter { it.startAt != null }.map {
            val d = (it.startAt!! - it.ringAt).coerceAtLeast(0)
            (100 - (d / 1000f) * 0.8f).coerceIn(0f, 100f)
        }
        val speedPct = if (speeds.isEmpty()) 0 else speeds.average().toInt()

        val score = ((morningsPct * 0.6f) + (exercisePct * 0.25f) + (speedPct * 0.15f)).toInt().coerceIn(0, 100)

        return DisciplineStats(
            score = score,
            morningsPct = morningsPct,
            exercisePct = exercisePct,
            speedPct = speedPct,
            totalEvents = total,
            completed = completed,
            totalReps = doneSum
        )
    }
}
