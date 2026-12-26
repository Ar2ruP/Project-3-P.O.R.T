package ua.premierstudio.port

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ua.premierstudio.port.ui.theme.PortAppTheme
import kotlin.time.Duration.Companion.milliseconds

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PortAppTheme {
                var showSplash by remember { mutableStateOf(true) }

                if (showSplash) {
                    PortSplashScreen(onTimeout = { showSplash = false })
                } else {
                    PortMainScreen()
                }
            }
        }
    }
}

// --- 1. ЕКРАН ЗАВАНТАЖЕННЯ (SPLASH SCREEN) ---
@Composable
fun PortSplashScreen(onTimeout: () -> Unit) {
    var startAnim by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(
        targetValue = if (startAnim) 1f else 0f,
        animationSpec = tween(durationMillis = 800),
        label = "splash_alpha"
    )

    LaunchedEffect(Unit) {
        startAnim = true
        delay(1500.milliseconds)
        onTimeout()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PortDarkBg),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.alpha(alpha)
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_port),
                contentDescription = "P.O.R.T. Logo",
                modifier = Modifier
                    .size(210.dp)
                    .clip(RoundedCornerShape(36.dp))
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "PREMIER-STUDIO",
                color = PortCyan,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            CircularProgressIndicator(
                color = PortOrange,
                strokeWidth = 2.dp,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// Допоміжна функція для оновлення залишків складу прямо в базі Room
private suspend fun updateInventoryStockInDb(
    dao: PortDao,
    itemId: String,
    deltaAvailable: Int,
    eventTitleForSingle: String
) {
    val current = dao.getEquipmentById(itemId) ?: return
    val newAvailable = (current.availableQty + deltaAvailable).coerceIn(0, current.totalQty)

    val newStatusText: String
    val newStatusColor: Color

    if (current.totalQty == 1) {
        if (newAvailable > 0) {
            newStatusText = "Вільний"
            newStatusColor = StatusGreen
        } else {
            newStatusText = "На події: $eventTitleForSingle"
            newStatusColor = PortOrange
        }
    } else {
        if (newAvailable > 0) {
            newStatusText = "Доступно: $newAvailable з ${current.totalQty}"
            newStatusColor = StatusGreen
        } else {
            newStatusText = "Усі на подіях (0 з ${current.totalQty})"
            newStatusColor = PortOrange
        }
    }

    dao.updateEquipment(
        current.copy(
            availableQty = newAvailable,
            statusText = newStatusText,
            statusColorArgb = newStatusColor.toArgb()
        )
    )
}

// --- 2. ГОЛОВНЕ МЕНЮ, СКЛАД ТА ПОДІЇ (З БАЗОЮ ROOM) ---
@Composable
fun PortMainScreen() {
    val context = LocalContext.current
    val dao = remember { PortDatabase.getInstance(context).portDao() }
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Всі") }
    var showEventSheet by remember { mutableStateOf(false) }
    var showAddEquipmentSheet by remember { mutableStateOf(false) }
    var eventToEdit by remember { mutableStateOf<StudioEvent?>(null) }
    var selectedEquipmentForDetails by remember { mutableStateOf<DemoEquipment?>(null) }

    // Первинне наповнення бази даних при першому запуску на телефоні
    LaunchedEffect(Unit) {
        if (dao.getEquipmentCount() == 0) {
            dao.insertAllEquipment(InventoryData.getInitialInventory())
        }
        if (dao.getEventsCount() == 0) {
            InventoryData.getInitialEvents().forEach { dao.insertEvent(it.copy(id = 0)) }
        }
    }

    // Реактивні списки напряму з Room
    val inventoryList by dao.observeAllEquipment().collectAsState(initial = emptyList())
    val eventsList by dao.observeAllEvents().collectAsState(initial = emptyList())

    val filteredList = inventoryList.filter { item ->
        val matchesCategory = selectedCategory == "Всі" || item.category == selectedCategory
        val matchesSearch = item.name.contains(searchQuery, ignoreCase = true) ||
                item.id.contains(searchQuery, ignoreCase = true) ||
                item.subtitle.contains(searchQuery, ignoreCase = true) ||
                (item.serialNumber?.contains(searchQuery, ignoreCase = true) == true) ||
                (item.description?.contains(searchQuery, ignoreCase = true) == true)
        matchesCategory && matchesSearch
    }

    Scaffold(
        containerColor = PortDarkBg,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PortDarkBg)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "P.O.R.T.",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PortTextMain,
                        letterSpacing = 2.sp
                    )
                    Surface(color = PortCardBg, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = if (selectedTab == 0) "Склад (${filteredList.size})" else "Події (${eventsList.size})",
                            color = PortCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                if (selectedTab == 0) {
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Пошук (Sennheiser, MIC-001, S/N...)", color = PortTextMuted, fontSize = 14.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = PortCyan) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = PortCardBg,
                            unfocusedContainerColor = PortCardBg,
                            focusedBorderColor = PortCyan,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = PortTextMain,
                            unfocusedTextColor = PortTextMain
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(InventoryData.categories) { category ->
                            FilterChip(
                                selected = selectedCategory == category,
                                onClick = { selectedCategory = category },
                                label = { Text(category) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = PortCardBg,
                                    labelColor = PortTextMuted,
                                    selectedContainerColor = PortCyan,
                                    selectedLabelColor = Color.Black
                                )
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = PortCardBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .height(54.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val tabs = listOf(
                        Triple(0, "Склад", Icons.Default.Home),
                        Triple(1, "Події", Icons.Default.DateRange)
                    )

                    tabs.forEach { (index, title, icon) ->
                        val isSelected = selectedTab == index
                        val contentColor = if (isSelected) PortCyan else PortTextMuted

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable { selectedTab = index }
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = title,
                                tint = contentColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = title,
                                color = contentColor,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    if (selectedTab == 0) {
                        showAddEquipmentSheet = true
                    } else {
                        eventToEdit = null
                        showEventSheet = true
                    }
                },
                containerColor = if (selectedTab == 0) PortCyan else PortOrange,
                contentColor = if (selectedTab == 0) Color.Black else Color.White,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = {
                    Text(
                        text = if (selectedTab == 0) "Додати техніку" else "Нова подія",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        }
    ) { innerPadding ->
        when (selectedTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 84.dp)
                ) {
                    items(
                        items = filteredList,
                        key = { it.id }
                    ) { item ->
                        EquipmentCard(
                            item = item,
                            onClick = { selectedEquipmentForDetails = item }
                        )
                    }
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 84.dp)
                ) {
                    items(
                        items = eventsList,
                        key = { it.id }
                    ) { event ->
                        EventCard(
                            event = event,
                            onEditEvent = {
                                eventToEdit = event
                                showEventSheet = true
                            },
                            onCompleteEvent = {
                                scope.launch {
                                    dao.updateEvent(event.copy(isCompleted = true))
                                    event.equipmentQuantities.forEach { (eqId, qtyTaken) ->
                                        updateInventoryStockInDb(
                                            dao = dao,
                                            itemId = eqId,
                                            deltaAvailable = +qtyTaken,
                                            eventTitleForSingle = event.title
                                        )
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }

        if (showEventSheet) {
            val currentEditing = eventToEdit
            val selectable = inventoryList.filter { item ->
                item.availableQty > 0 || (currentEditing?.equipmentQuantities?.containsKey(item.id) == true)
            }

            EventFormBottomSheet(
                editingEvent = currentEditing,
                selectableEquipment = selectable,
                onDismiss = {
                    showEventSheet = false
                    eventToEdit = null
                },
                onSaveEvent = { title, dateTime, location, price, selectedMap ->
                    val finalTitle = title.ifBlank { "Нова трансляція #${eventsList.size + 1}" }
                    val finalPrice = if (price.isBlank()) "0 грн" else "$price грн"

                    val formattedNames = selectedMap.mapNotNull { (eqId, qty) ->
                        val item = inventoryList.find { it.id == eqId } ?: return@mapNotNull null
                        if (item.totalQty > 1) "${item.id} • ${item.name} — $qty шт." else "${item.id} • ${item.name}"
                    }

                    scope.launch {
                        if (currentEditing == null) {
                            val newEvent = StudioEvent(
                                id = 0,
                                title = finalTitle,
                                dateTime = dateTime.ifBlank { "Дата не вказана" },
                                location = location.ifBlank { "Локація не вказана" },
                                price = finalPrice,
                                equipmentQuantities = selectedMap,
                                equipmentNames = formattedNames,
                                isCompleted = false
                            )
                            dao.insertEvent(newEvent)
                        } else {
                            currentEditing.equipmentQuantities.forEach { (oldId, oldQty) ->
                                updateInventoryStockInDb(
                                    dao = dao,
                                    itemId = oldId,
                                    deltaAvailable = +oldQty,
                                    eventTitleForSingle = finalTitle
                                )
                            }

                            dao.updateEvent(
                                currentEditing.copy(
                                    title = finalTitle,
                                    dateTime = dateTime.ifBlank { "Дата не вказана" },
                                    location = location.ifBlank { "Локація не вказана" },
                                    price = finalPrice,
                                    equipmentQuantities = selectedMap,
                                    equipmentNames = formattedNames
                                )
                            )
                        }

                        selectedMap.forEach { (selectedId, qty) ->
                            updateInventoryStockInDb(
                                dao = dao,
                                itemId = selectedId,
                                deltaAvailable = -qty,
                                eventTitleForSingle = finalTitle
                            )
                        }
                    }

                    showEventSheet = false
                    eventToEdit = null
                    selectedTab = 1
                }
            )
        }

        selectedEquipmentForDetails?.let { eq ->
            EquipmentDetailSheet(
                item = eq,
                onDismiss = { selectedEquipmentForDetails = null },
                onSaveChanges = { updatedItem ->
                    selectedEquipmentForDetails = updatedItem
                    scope.launch {
                        dao.updateEquipment(updatedItem)
                    }
                },
                onDeleteEquipment = { itemToDelete ->
                    selectedEquipmentForDetails = null
                    scope.launch {
                        dao.deleteEquipment(itemToDelete)
                    }
                }
            )
        }

        if (showAddEquipmentSheet) {
            AddEquipmentBottomSheet(
                existingIds = inventoryList.map { it.id },
                onDismiss = { showAddEquipmentSheet = false },
                onAddEquipment = { newItem ->
                    scope.launch {
                        dao.insertEquipment(newItem)
                    }
                    showAddEquipmentSheet = false
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PortMainScreenPreview() {
    PortAppTheme {
        PortMainScreen()
    }
}