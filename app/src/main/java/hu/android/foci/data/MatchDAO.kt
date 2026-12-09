package hu.android.foci.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface MatchDAO {

    @Query("SELECT * FROM football_match ORDER BY date")
    fun findAllByDate(): List<FootballMatch>

    @Query("SELECT * FROM football_match ORDER BY name")
    fun findAllByName(): List<FootballMatch>

    @Query("SELECT * FROM football_match WHERE watched = 0 ORDER BY date")
    fun findNotWatchedByDate(): List<FootballMatch>

    @Query("SELECT * FROM football_match WHERE watched = 0 ORDER BY name")
    fun findNotWatchedByName(): List<FootballMatch>

    @Insert
    fun insertMatch(match: FootballMatch): Long

    @Delete
    fun deleteMatch(match: FootballMatch)

    @Update
    fun updateMatch(match: FootballMatch)

    @Query("DELETE FROM football_match")
    fun deleteAll()
}
