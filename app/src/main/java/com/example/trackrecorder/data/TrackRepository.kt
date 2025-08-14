package com.example.trackrecorder.data

import com.example.trackrecorder.data.local.TrackDao
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TrackRepository @Inject constructor(
    private val trackDao: TrackDao
) {
    fun getAllTracks() = trackDao.getAllTracks()

    fun getTrackWithPoints(trackId: Long) = trackDao.getTrackWithPoints(trackId)

    suspend fun getTrackWithPointsOnce(trackId: Long) = trackDao.getTrackWithPointsOnce(trackId)

    suspend fun insertTrackWithPoints(trackWithPoints: com.example.trackrecorder.data.local.TrackWithPoints) {
        trackDao.insertTrackWithPoints(trackWithPoints)
    }

    suspend fun deleteTrack(trackId: Long) = trackDao.deleteTrack(trackId)

    fun getAnnotationsForTrack(trackId: Long) = trackDao.getAnnotationsForTrack(trackId)

    suspend fun insertAnnotation(annotation: com.example.trackrecorder.data.local.Annotation) {
        trackDao.insertAnnotation(annotation)
    }
}
