package org.owntracks.android.services

import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.owntracks.android.data.waypoints.WaypointModel
import org.owntracks.android.data.waypoints.WaypointsRepo
import org.owntracks.android.location.geofencing.Geofence
import org.owntracks.android.preferences.InMemoryPreferencesStore
import org.owntracks.android.preferences.Preferences
import org.owntracks.android.preferences.types.MonitoringMode
import org.owntracks.android.test.SimpleIdlingResource

class WaypointAwareMonitoringTest {
  private lateinit var preferences: Preferences
  private lateinit var subject: WaypointAwareMonitoring

  @Before
  fun setup() {
    preferences = Preferences(InMemoryPreferencesStore(), SimpleIdlingResource("mock", true))
    subject = WaypointAwareMonitoring(preferences, mock<WaypointsRepo>())
  }

  @Test
  fun `Move mode stays active inside waypoints when feature is disabled`() {
    preferences.monitoring = MonitoringMode.Move

    assertEquals(MonitoringMode.Move, subject.refreshStateFromWaypoints(listOf(enteredWaypoint())))
  }

  @Test
  fun `Move mode becomes significant inside a waypoint when feature is enabled`() {
    preferences.monitoring = MonitoringMode.Move
    preferences.waypointAwareMonitoringEnabled = true

    assertEquals(
        MonitoringMode.Significant, subject.refreshStateFromWaypoints(listOf(enteredWaypoint())))
  }

  @Test
  fun `Move mode stays active outside waypoints when feature is enabled`() {
    preferences.monitoring = MonitoringMode.Move
    preferences.waypointAwareMonitoringEnabled = true

    assertEquals(MonitoringMode.Move, subject.refreshStateFromWaypoints(listOf(exitedWaypoint())))
  }

  @Test
  fun `Non-Move configured modes are not overridden inside a waypoint`() {
    preferences.waypointAwareMonitoringEnabled = true

    MonitoringMode.entries
        .filter { it != MonitoringMode.Move }
        .forEach {
          preferences.monitoring = it
          subject.refreshMonitoringPreferences()

          assertEquals(it, subject.refreshStateFromWaypoints(listOf(enteredWaypoint())))
        }
  }

  @Test
  fun `Inside mode preference is used while inside a waypoint`() {
    preferences.monitoring = MonitoringMode.Move
    preferences.waypointAwareMonitoringEnabled = true
    preferences.waypointAwareMonitoringInsideMode = MonitoringMode.Manual
    subject.refreshMonitoringPreferences()

    assertEquals(
        MonitoringMode.Manual, subject.refreshStateFromWaypoints(listOf(enteredWaypoint())))
  }

  @Test
  fun `Move mode is restored only after the last active waypoint is exited`() {
    preferences.monitoring = MonitoringMode.Move
    preferences.waypointAwareMonitoringEnabled = true

    assertEquals(
        MonitoringMode.Significant,
        subject.refreshStateFromWaypoints(listOf(enteredWaypoint(), exitedWaypoint())),
    )
    assertEquals(
        MonitoringMode.Significant,
        subject.refreshStateFromWaypoints(listOf(exitedWaypoint(), enteredWaypoint())),
    )
    assertEquals(
        MonitoringMode.Move,
        subject.refreshStateFromWaypoints(listOf(exitedWaypoint(), exitedWaypoint())),
    )
  }

  private fun enteredWaypoint() = WaypointModel(lastTransition = Geofence.GEOFENCE_TRANSITION_ENTER)

  private fun exitedWaypoint() = WaypointModel(lastTransition = Geofence.GEOFENCE_TRANSITION_EXIT)
}
