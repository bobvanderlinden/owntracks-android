package org.owntracks.android.services

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.owntracks.android.data.waypoints.WaypointModel
import org.owntracks.android.data.waypoints.WaypointsRepo
import org.owntracks.android.location.geofencing.Geofence
import org.owntracks.android.preferences.Preferences
import org.owntracks.android.preferences.types.MonitoringMode

@Singleton
class WaypointAwareMonitoring
@Inject
constructor(
    private val preferences: Preferences,
    private val waypointsRepo: WaypointsRepo,
) {
  private var insideAnyWaypoint = false

  private val mutableEffectiveMonitoringMode = MutableStateFlow(resolveEffectiveMonitoringMode())
  val effectiveMonitoringMode: StateFlow<MonitoringMode> = mutableEffectiveMonitoringMode

  fun getEffectiveMonitoringMode(): MonitoringMode = effectiveMonitoringMode.value

  fun refreshMonitoringPreferences(): MonitoringMode = publishEffectiveMonitoringMode()

  fun refreshStateFromWaypoints(waypoints: List<WaypointModel>): MonitoringMode {
    insideAnyWaypoint = waypoints.any { it.lastTransition == Geofence.GEOFENCE_TRANSITION_ENTER }
    return publishEffectiveMonitoringMode()
  }

  suspend fun refreshStateFromWaypoints(): MonitoringMode =
      refreshStateFromWaypoints(waypointsRepo.getAll())

  private fun publishEffectiveMonitoringMode(): MonitoringMode {
    val effectiveMonitoringMode = resolveEffectiveMonitoringMode()
    mutableEffectiveMonitoringMode.value = effectiveMonitoringMode
    return effectiveMonitoringMode
  }

  private fun resolveEffectiveMonitoringMode(): MonitoringMode =
      if (preferences.waypointAwareMonitoringEnabled &&
          preferences.monitoring == MonitoringMode.Move &&
          insideAnyWaypoint) {
        preferences.waypointAwareMonitoringInsideMode
      } else {
        preferences.monitoring
      }
}
