package com.example.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "character_profile")
data class CharacterEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val className: String,
    val skinToneIndex: Int,
    val hairStyleIndex: Int,
    val hairColorIndex: Int,
    val cloakColorIndex: Int,
    val eyeGlowIndex: Int,
    val currentHp: Int,
    val maxHp: Int,
    val inventoryJson: String
)

@Entity(tableName = "world_save")
data class WorldSaveEntity(
    @PrimaryKey val seed: Long,
    val name: String,
    val modifiedTilesJson: String,
    val playerX: Float,
    val playerY: Float,
    val lastPlayedTime: Long = System.currentTimeMillis()
)

@Dao
interface GameDao {
    @Query("SELECT * FROM character_profile WHERE id = 1")
    fun getCharacterProfile(): Flow<CharacterEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCharacterProfile(profile: CharacterEntity)

    @Query("SELECT * FROM world_save ORDER BY lastPlayedTime DESC LIMIT 1")
    fun getLastWorldSave(): Flow<WorldSaveEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveWorld(world: WorldSaveEntity)
}

@Database(entities = [CharacterEntity::class, WorldSaveEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao
}
