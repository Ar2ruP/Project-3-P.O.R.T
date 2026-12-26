package ua.premierstudio.port

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// Конвертери, щоб Room вмів зберігати Color, Map<String, Int> та List<String>
class PortConverters {

    @TypeConverter
    fun fromQtyMap(map: Map<String, Int>): String =
        map.entries.joinToString("||") { "${it.key}==${it.value}" }

    @TypeConverter
    fun toQtyMap(data: String): Map<String, Int> {
        if (data.isBlank()) return emptyMap()
        return data.split("||").mapNotNull { entry ->
            val parts = entry.split("==")
            if (parts.size == 2) parts[0] to (parts[1].toIntOrNull() ?: 1) else null
        }.toMap()
    }

    @TypeConverter
    fun fromStringList(list: List<String>): String = list.joinToString("||")

    @TypeConverter
    fun toStringList(data: String): List<String> =
        if (data.isBlank()) emptyList() else data.split("||")
}

@Dao
interface PortDao {

    // --- ТЕХНІКА ---
    @Query("SELECT * FROM equipment ORDER BY id ASC")
    fun observeAllEquipment(): Flow<List<DemoEquipment>>

    @Query("SELECT COUNT(*) FROM equipment")
    suspend fun getEquipmentCount(): Int

    @Query("SELECT * FROM equipment WHERE id = :id LIMIT 1")
    suspend fun getEquipmentById(id: String): DemoEquipment?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllEquipment(items: List<DemoEquipment>)

    @Update
    suspend fun updateEquipment(item: DemoEquipment)

    // --- ПОДІЇ ---
    @Query("SELECT * FROM events ORDER BY isCompleted ASC, id DESC")
    fun observeAllEvents(): Flow<List<StudioEvent>>

    @Query("SELECT COUNT(*) FROM events")
    suspend fun getEventsCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: StudioEvent)

    @Update
    suspend fun updateEvent(event: StudioEvent)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEquipment(item: DemoEquipment)

    @Delete
    suspend fun deleteEquipment(item: DemoEquipment)
}

@Database(
    entities = [DemoEquipment::class, StudioEvent::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(PortConverters::class)
abstract class PortDatabase : RoomDatabase() {
    abstract fun portDao(): PortDao

    companion object {
        @Volatile
        private var INSTANCE: PortDatabase? = null

        fun getInstance(context: Context): PortDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PortDatabase::class.java,
                    "port_studio.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}