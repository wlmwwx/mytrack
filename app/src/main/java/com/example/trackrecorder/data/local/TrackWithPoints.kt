package com.example.trackrecorder.data.local

import androidx.room.Embedded
import androidx.room.Relation

data class TrackWithPoints(
    @Embedded val track: Track,
    @Relation(
        parentColumn = "id",
        entityColumn = "trackId"
    )
    val points: List<LocationPoint>
)
