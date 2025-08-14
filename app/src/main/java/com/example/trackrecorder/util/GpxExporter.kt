package com.example.trackrecorder.util

import android.util.Xml
import com.example.trackrecorder.data.local.TrackWithPoints
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object GpxExporter {

    private val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    fun toGpxString(trackWithPoints: TrackWithPoints): String {
        val serializer = Xml.newSerializer()
        val writer = StringWriter()

        serializer.setOutput(writer)
        serializer.startDocument("UTF-8", true)
        serializer.setPrefix("gpx", "http://www.topografix.com/GPX/1/1")
        serializer.startTag(null, "gpx")
        serializer.attribute(null, "version", "1.1")
        serializer.attribute(null, "creator", "TrackRecorder App")

        // Metadata
        serializer.startTag(null, "metadata")
        serializer.startTag(null, "name").text("Track from ${sdf.format(Date(trackWithPoints.track.startTime))}").endTag(null, "name")
        serializer.endTag(null, "metadata")

        // Track
        serializer.startTag(null, "trk")
        serializer.startTag(null, "name").text("Track ${trackWithPoints.track.id}").endTag(null, "name")

        // Track Segment
        serializer.startTag(null, "trkseg")
        for (point in trackWithPoints.points) {
            serializer.startTag(null, "trkpt")
            serializer.attribute(null, "lat", point.latitude.toString())
            serializer.attribute(null, "lon", point.longitude.toString())
            serializer.startTag(null, "ele").text(point.altitude.toString()).endTag(null, "ele")
            serializer.startTag(null, "time").text(sdf.format(Date(point.timestamp))).endTag(null, "time")
            serializer.endTag(null, "trkpt")
        }
        serializer.endTag(null, "trkseg")

        serializer.endTag(null, "trk")
        serializer.endTag(null, "gpx")
        serializer.endDocument()

        return writer.toString()
    }
}
