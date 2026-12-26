package com.example.rotemboltpituach

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import org.osmdroid.tileprovider.tilesource.TileSourcePolicy
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

/** A map with a marker in every place where a high score was recorded. */
class MapFragment : Fragment() {

    companion object {
        private const val SCORE_ZOOM = 15.0
        private const val DEFAULT_ZOOM = 7.5
        private const val DEFAULT_LAT = 31.5 // Israel, shown when no score has a location
        private const val DEFAULT_LON = 34.9

        // OpenStreetMap images. We define the source ourselves because the built-in one ignores
        // the app name we set in App.kt, and the server blocks apps that do not identify.
        private val MAP_SOURCE = XYTileSource(
            "ScooterDriveMap", 0, 19, 256, ".png",
            arrayOf("https://tile.openstreetmap.org/"),
            "© OpenStreetMap contributors",
            TileSourcePolicy(
                2, // at most 2 downloads at the same time
                TileSourcePolicy.FLAG_NO_BULK or
                    TileSourcePolicy.FLAG_NO_PREVENTIVE or
                    TileSourcePolicy.FLAG_USER_AGENT_MEANINGFUL
            )
        )
    }

    private lateinit var mapView: MapView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_map, container, false)
        mapView = view.findViewById(R.id.mapView)
        mapView.setTileSource(MAP_SOURCE)
        mapView.setMultiTouchControls(true) // zoom with two fingers

        moveTo(DEFAULT_LAT, DEFAULT_LON, DEFAULT_ZOOM)
        addMarkers()
        return view
    }

    private fun addMarkers() {
        val scoresWithLocation = HighScoresManager.getScores()
            .filter { it.lat != null && it.lon != null }

        for (highScore in scoresWithLocation) {
            val marker = Marker(mapView)
            marker.position = GeoPoint(highScore.lat!!, highScore.lon!!)
            marker.title = getString(R.string.score_format, highScore.score)
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            mapView.overlays.add(marker)
        }

        // Start at the best score that has a location
        scoresWithLocation.firstOrNull()?.let { zoom(it.lat!!, it.lon!!) }
    }

    /** Called by the activity when a score is clicked in the list. */
    fun zoom(lat: Double, lon: Double) {
        moveTo(lat, lon, SCORE_ZOOM)
    }

    private fun moveTo(lat: Double, lon: Double, zoom: Double) {
        mapView.controller.setZoom(zoom)
        mapView.controller.setCenter(GeoPoint(lat, lon))
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        mapView.onPause()
    }
}
