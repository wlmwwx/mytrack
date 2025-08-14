package com.example.trackrecorder.util

import com.example.trackrecorder.data.local.LocationPoint
import com.example.trackrecorder.data.local.Track
import com.example.trackrecorder.data.local.TrackWithPoints
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.*

object GpxImporter {

    private val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    fun fromGpxStream(stream: InputStream): TrackWithPoints? {
        try {
            val factory = XmlPullParserFactory.newInstance()
            val parser = factory.newPullParser()
            parser.setInput(stream, null)

            var trackName: String? = null
            val points = mutableListOf<LocationPoint>()
            var currentLat: Double? = null
            var currentLon: Double? = null
            var currentEle: Double? = null
            var currentTime: Long? = null

            var eventType = parser.eventType
            while (eventType != XmlPullParser.END_DOCUMENT) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        when (parser.name) {
                            "trk" -> {
                                // A new track starts
                            }
                            "name" -> {
                                if (trackName == null) {
                                    trackName = parser.nextText()
                                }
                            }
                            "trkpt" -> {
                                currentLat = parser.getAttributeValue(null, "lat")?.toDoubleOrNull()
                                currentLon = parser.getAttributeValue(null, "lon")?.toDoubleOrNull()
                            }
                            "ele" -> {
                                currentEle = parser.nextText()?.toDoubleOrNull()
                            }
                            "time" -> {
                                currentTime = sdf.parse(parser.nextText())?.time
                            }
                        }
                    }
                    XmlPull.END_TAG -> {
                        if (parser.name == "trkpt") {
                            if (currentLat != null && currentLon != null && currentTime != null) {
                                points.add(
                                    LocationPoint(
                                        // id and trackId will be set when inserted into db
                                        id = 0,
                                        trackId = 0,
                                        latitude = currentLat,
                                        longitude = currentLon,
                                        altitude = currentEle ?: 0.0,
                                        timestamp = currentTime
                                    )
                                )
                            }
                            currentLat = null
                            currentLon = null
                            currentEle = null
                            currentTime = null
                        }
                    }
                }
                eventType = parser.next()
            }

            if (points.isNotEmpty()) {
                val startTime = points.first().timestamp
                val endTime = points.last().timestamp
                val track = Track(startTime = startTime, endTime = endTime)
                return TrackWithPoints(track, points)
            }

        } catch (e: Exception) {
            e.printStackTrace()
            // In a real app, handle this error more gracefully
        }
        return null
    }
}
