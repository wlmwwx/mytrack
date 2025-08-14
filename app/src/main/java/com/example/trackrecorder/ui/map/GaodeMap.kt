package com.example.trackrecorder.ui.map

import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.amap.api.maps.AMap
import com.amap.api.maps.CameraUpdateFactory
import com.amap.api.maps.MapView
import com.amap.api.maps.model.LatLng
import com.amap.api.maps.model.LatLngBounds
import com.amap.api.maps.model.MarkerOptions
import com.amap.api.maps.model.PolylineOptions
import com.example.trackrecorder.data.local.Annotation
import com.example.trackrecorder.data.local.LocationPoint

@Composable
fun GaodeMap(
    modifier: Modifier = Modifier,
    points: List<LocationPoint>,
    annotations: List<Annotation> = emptyList(),
    onMapLongClick: (LatLng) -> Unit = {}
) {
    val context = LocalContext.current
    val mapView = remember { MapView(context) }
    val lifecycleOwner = LocalLifecycleOwner.current

    // Manually handle the lifecycle of the MapView
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_CREATE -> mapView.onCreate(Bundle())
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier
    ) { view ->
        view.map.let { aMap ->
            aMap.clear()
            aMap.setOnMapLongClickListener { latLng ->
                onMapLongClick(latLng)
            }

            if (points.size > 1) {
                val latLngPoints = points.map { LatLng(it.latitude, it.longitude) }
                aMap.addPolyline(
                    PolylineOptions()
                        .addAll(latLngPoints)
                        .width(10f)
                        .color(android.graphics.Color.RED)
                )

                // Move camera
                val boundsBuilder = LatLngBounds.builder()
                for (point in latLngPoints) {
                    boundsBuilder.include(point)
                }
                aMap.moveCamera(
                    CameraUpdateFactory.newLatLngBounds(boundsBuilder.build(), 100)
                )
            }

            annotations.forEach { annotation ->
                aMap.addMarker(
                    MarkerOptions()
                        .position(LatLng(annotation.latitude, annotation.longitude))
                        .title(annotation.note)
                )
            }
        }
    }
}
