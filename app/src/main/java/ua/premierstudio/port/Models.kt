package ua.premierstudio.port

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.room.Ignore
import androidx.compose.ui.graphics.toArgb
// Модель обладнання (поштучний + кількісний облік + паспортні дані)
import androidx.room.Entity
import androidx.room.PrimaryKey
// Фірмова палітра P.O.R.T. (Premier-Studio)
val PortDarkBg = Color(0xFF121518)
val PortCardBg = Color(0xFF1C2127)
val PortCyan = Color(0xFF00E5FF)
val PortOrange = Color(0xFFFF6D00)
val PortTextMain = Color(0xFFF5F7FA)
val PortTextMuted = Color(0xFF9AA5B1)
val StatusGreen = Color(0xFF00E676)
val StatusRed = Color(0xFFFF5252)



@Entity(tableName = "equipment")
data class DemoEquipment(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val subtitle: String,
    val statusText: String,
    val statusColorArgb: Int,
    val warningText: String? = null,
    val totalQty: Int = 1,
    val availableQty: Int = 1,
    val serialNumber: String? = null,
    val description: String? = null,
    val purchaseInfo: String? = null
) {
    @Ignore
    constructor(
        id: String,
        name: String,
        category: String,
        subtitle: String,
        statusText: String,
        statusColor: Color,
        warningText: String? = null,
        totalQty: Int = 1,
        availableQty: Int = 1,
        serialNumber: String? = null,
        description: String? = null,
        purchaseInfo: String? = null
    ) : this(
        id = id,
        name = name,
        category = category,
        subtitle = subtitle,
        statusText = statusText,
        statusColorArgb = statusColor.toArgb(),
        warningText = warningText,
        totalQty = totalQty,
        availableQty = availableQty,
        serialNumber = serialNumber,
        description = description,
        purchaseInfo = purchaseInfo
    )

    val statusColor: Color
        get() = Color(statusColorArgb)
}

@Entity(tableName = "events")
data class StudioEvent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val dateTime: String,
    val location: String,
    val price: String,
    val equipmentQuantities: Map<String, Int>,
    val equipmentNames: List<String>,
    val isCompleted: Boolean = false
)

// Універсальна картка обладнання
@Composable
fun EquipmentCard(
    item: DemoEquipment,
    onClick: () -> Unit = {}
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = PortCardBg),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = item.id,
                        color = PortCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (!item.serialNumber.isNullOrBlank()) {
                        Surface(
                            color = PortCyan.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "S/N",
                                color = PortCyan,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                Surface(
                    color = item.statusColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = item.statusText,
                        color = item.statusColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = item.name,
                color = PortTextMain,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = item.subtitle,
                color = PortTextMuted,
                fontSize = 13.sp
            )

            if (!item.warningText.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = item.warningText,
                    color = StatusRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}