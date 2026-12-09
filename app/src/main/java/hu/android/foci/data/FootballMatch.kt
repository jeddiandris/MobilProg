package hu.android.foci.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "football_match")
data class FootballMatch(@PrimaryKey(autoGenerate = true) var matchId: Long?,
                         @ColumnInfo(name = "name") var name: String,
                         @ColumnInfo(name = "stadium") var stadium: String,
                         @ColumnInfo(name = "date") var date: String,
                         @ColumnInfo(name = "winner") var winner: String,
                         @ColumnInfo(name = "watched") var watched: Boolean
) : Serializable
