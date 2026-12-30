package com.example.map

import com.example.data.catalog.MapPoint
import com.example.data.catalog.ZooAnimal
import com.example.data.catalog.ZooCatalog
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

enum class AnimalActivity {
    ACTIVE, GRAZING, RESTING, FEEDING
}

data class LiveAnimalPosition(
    val animal: ZooAnimal,
    val position: MapPoint,
    val headingDegrees: Float,
    val activity: AnimalActivity,
    val latLabel: String,
    val lngLabel: String,
    val speedMetersPerSec: Float
)

/**
 * Generates smooth simulated live park telemetry for all 18 zoo animals along their enclosure waypoints.
 */
object ParkTelemetryEngine {

    fun observeLivePositions(intervalMs: Long = 180L): Flow<List<LiveAnimalPosition>> = flow {
        var tick = 0.0
        while (true) {
            val positions = ZooCatalog.animals.mapIndexed { index, animal ->
                val waypoints = animal.patrolWaypoints
                val n = waypoints.size
                val phase = (tick * animal.patrolSpeed + index * 0.73) % n.toDouble()
                val idxA = phase.toInt() % n
                val idxB = (idxA + 1) % n
                val frac = (phase - phase.toInt()).toFloat()

                val pA = waypoints[idxA]
                val pB = waypoints[idxB]
                val smoothFrac = (0.5f - 0.5f * cos(frac * PI.toFloat()))
                val x = pA.x + (pB.x - pA.x) * smoothFrac
                val y = pA.y + (pB.y - pA.y) * smoothFrac
                val heading = Math.toDegrees(atan2((pB.y - pA.y).toDouble(), (pB.x - pA.x).toDouble())).toFloat()

                val cycle = ((tick * 0.05 + index * 1.1) % 4.0).toInt()
                val activity = when (cycle) {
                    0 -> AnimalActivity.ACTIVE
                    1 -> AnimalActivity.GRAZING
                    2 -> AnimalActivity.FEEDING
                    else -> AnimalActivity.RESTING
                }

                // Derive realistic park GPS-like readout relative to sanctuary origin
                val lat = 37.7680 + (1.0f - y) * 0.0085
                val lng = -122.4820 + x * 0.0110
                val speed = when (activity) {
                    AnimalActivity.ACTIVE -> 1.4f + (sin(tick + index).toFloat() * 0.3f)
                    AnimalActivity.GRAZING -> 0.4f
                    AnimalActivity.FEEDING -> 0.2f
                    AnimalActivity.RESTING -> 0.0f
                }

                LiveAnimalPosition(
                    animal = animal,
                    position = MapPoint(x, y),
                    headingDegrees = heading,
                    activity = activity,
                    latLabel = "%.5f° N".format(lat),
                    lngLabel = "%.5f° W".format(-lng),
                    speedMetersPerSec = speed.coerceAtLeast(0f)
                )
            }
            emit(positions)
            tick += 0.14
            delay(intervalMs)
        }
    }
}
