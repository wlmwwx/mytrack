package com.example.trackrecorder.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrack(track: Track): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocationPoint(point: LocationPoint)

    @Transaction
    suspend fun insertTrackWithPoints(trackWithPoints: TrackWithPoints) {
        val trackId = insertTrack(trackWithPoints.track)
        val pointsWithTrackId = trackWithPoints.points.map { it.copy(trackId = trackId) }
        for (point in pointsWithTrackId) {
            insertLocationPoint(point)
        }
    }

    @Query("SELECT * FROM tracks ORDER BY startTime DESC")
    fun getAllTracks(): Flow<List<Track>>

    @Transaction
    @Query("SELECT * FROM tracks WHERE id = :trackId")
    fun getTrackWithPoints(trackId: Long): Flow<TrackWithPoints>

    @Transaction
    @Query("SELECT * FROM tracks WHERE id = :trackId")
    suspend fun getTrackWithPointsOnce(trackId: Long): TrackWithPoints?

    @Query("DELETE FROM tracks WHERE id = :trackId")
    suspend fun deleteTrack(trackId: Long)

    @Query("SELECT * FROM tracks ORDER BY startTime DESC LIMIT 1")
    suspend fun getLatestTrack(): Track?

    @Query("UPDATE tracks SET endTime = :endTime, distanceInMeters = :distance WHERE id = :id")
    suspend fun updateTrack(id: Long, endTime: Long, distance: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnotation(annotation: Annotation)

    @Query("SELECT * FROM annotations WHERE trackId = :trackId ORDER BY timestamp DESC")
    fun getAnnotationsForTrack(trackId: Long): Flow<List<Annotation>>
}
