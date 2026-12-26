package ua.premierstudio.port

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// --- 1. КАРТКА ПОДІЇ ---
@Composable
fun EventCard(
    event: StudioEvent,
    onEditEvent: () -> Unit,
    onCompleteEvent: () -> Unit
) {
    var showConfirmDialog by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = PortCardBg),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = if (event.isCompleted) StatusGreen.copy(alpha = 0.15f) else PortOrange.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (event.isCompleted) "Завершено" else "Активна подія",
                        color = if (event.isCompleted) StatusGreen else PortOrange,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = event.price,
                        color = PortCyan,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    if (!event.isCompleted) {
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(
                            onClick = onEditEvent,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Редагувати подію",
                                tint = PortCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = event.title,
                color = PortTextMain,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DateRange, contentDescription = null, tint = PortTextMuted, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = event.dateTime, color = PortTextMuted, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = PortTextMuted, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = event.location, color = PortTextMuted, fontSize = 13.sp)
            }

            if (event.equipmentNames.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = PortDarkBg)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Техніка (${event.equipmentNames.size}):",
                    color = PortCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                event.equipmentNames.forEach { eqName ->
                    Text(
                        text = "• $eqName",
                        color = PortTextMain,
                        fontSize = 13.sp
                    )
                }
            }

            if (!event.isCompleted) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { showConfirmDialog = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusGreen),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Завершити подію і повернути техніку")
                }
            }
        }
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            containerColor = PortCardBg,
            title = {
                Text(
                    text = "Завершити подію?",
                    color = PortTextMain,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Ви впевнені, що хочете завершити «${event.title}» та повернути всю закріплену техніку (${event.equipmentNames.size} поз.) на склад?",
                    color = PortTextMuted,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDialog = false
                        onCompleteEvent()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StatusGreen,
                        contentColor = Color.Black
                    )
                ) {
                    Text("Так, завершити", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Скасувати", color = PortTextMuted)
                }
            }
        )
    }
}

// --- 2. ВІКНО СТВОРЕННЯ ТА РЕДАГУВАННЯ ПОДІЇ (2 КРОКИ: ДЕТАЛІ + ПОВНОЕКРАННИЙ ПІДБІР ТЕХНІКИ) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventFormBottomSheet(
    editingEvent: StudioEvent? = null,
    selectableEquipment: List<DemoEquipment>,
    onDismiss: () -> Unit,
    onSaveEvent: (String, String, String, String, Map<String, Int>) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var currentStep by remember { mutableIntStateOf(0) } // 0 = Деталі, 1 = Техніка

    var title by remember { mutableStateOf(editingEvent?.title ?: "") }
    var dateTime by remember { mutableStateOf(editingEvent?.dateTime ?: "20.11.2026 • 10:00 – 18:00") }
    var location by remember { mutableStateOf(editingEvent?.location ?: "") }
    var price by remember {
        mutableStateOf(editingEvent?.price?.replace(" грн", "")?.trim() ?: "")
    }
    var eqSearch by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Всі") }

    val selectedMap = remember {
        mutableStateMapOf<String, Int>().apply {
            if (editingEvent != null) putAll(editingEvent.equipmentQuantities)
        }
    }

    val sheetFilters = remember(selectedMap.size) {
        listOf("Всі", "Обрані (${selectedMap.size})") + InventoryData.categories.filter { it != "Всі" }
    }

    val filteredEquipment = selectableEquipment.filter { eq ->
        val matchesCategory = when {
            selectedFilter == "Всі" -> true
            selectedFilter.startsWith("Обрані") -> selectedMap.containsKey(eq.id)
            else -> eq.category == selectedFilter
        }
        val matchesSearch = eq.name.contains(eqSearch, ignoreCase = true) ||
                eq.id.contains(eqSearch, ignoreCase = true) ||
                eq.subtitle.contains(eqSearch, ignoreCase = true)
        matchesCategory && matchesSearch
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = PortDarkBg,
        unfocusedContainerColor = PortDarkBg,
        focusedBorderColor = PortCyan,
        focusedLabelColor = PortCyan,
        focusedTextColor = PortTextMain,
        unfocusedTextColor = PortTextMain
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        sheetGesturesEnabled = false,
        containerColor = PortCardBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.95f)
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp)
        ) {
            // Заголовок + закрити
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (editingEvent == null) "Нова подія" else "Редагувати подію",
                    color = PortTextMain,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Закрити", tint = PortTextMuted)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Перемикач кроків: 1. Деталі | 2. Техніка
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PortDarkBg, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val tabs = listOf(
                    0 to "1. Деталі",
                    1 to "2. Техніка (${selectedMap.size})"
                )
                tabs.forEach { (stepIndex, label) ->
                    val active = currentStep == stepIndex
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (active) PortCyan else Color.Transparent)
                            .clickable { currentStep = stepIndex }
                            .padding(vertical = 9.dp)
                    ) {
                        Text(
                            text = label,
                            color = if (active) Color.Black else PortTextMuted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (currentStep == 0) {
                // ================= КРОК 1: ДЕТАЛІ ПОДІЇ =================
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Назва події") },
                        placeholder = { Text("Напр. IT Forum Stream", color = PortTextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = dateTime,
                            onValueChange = { dateTime = it },
                            label = { Text("Дата і час") },
                            singleLine = true,
                            modifier = Modifier.weight(1.4f),
                            colors = fieldColors
                        )
                        OutlinedTextField(
                            value = price,
                            onValueChange = { price = it },
                            label = { Text("Ціна (грн)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = fieldColors
                        )
                    }

                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Локація (місто / зал)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { currentStep = 1 },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PortCyan,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = "Далі: Обрати техніку (${selectedMap.size}) →",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                // ================= КРОК 2: ПОВНОЕКРАННИЙ ПІДБІР ТЕХНІКИ =================
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Знайдено: ${filteredEquipment.size} • Обрано: ${selectedMap.size}",
                        color = PortTextMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (selectedMap.isNotEmpty()) {
                        Text(
                            text = "Очистити все",
                            color = StatusRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { selectedMap.clear() }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = eqSearch,
                    onValueChange = { eqSearch = it },
                    placeholder = { Text("Пошук: R6, Sennheiser, PWR, DJI...", fontSize = 13.sp, color = PortTextMuted) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = PortCyan, modifier = Modifier.size(20.dp)) },
                    trailingIcon = {
                        if (eqSearch.isNotEmpty()) {
                            IconButton(onClick = { eqSearch = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Очистити", tint = PortTextMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PortDarkBg,
                        unfocusedContainerColor = PortDarkBg,
                        focusedBorderColor = PortCyan,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = PortTextMain,
                        unfocusedTextColor = PortTextMain
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(sheetFilters) { filterName ->
                        val isChipSelected = if (filterName.startsWith("Обрані")) {
                            selectedFilter.startsWith("Обрані")
                        } else {
                            selectedFilter == filterName
                        }

                        FilterChip(
                            selected = isChipSelected,
                            onClick = { selectedFilter = filterName },
                            label = { Text(filterName, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = PortDarkBg,
                                labelColor = PortTextMuted,
                                selectedContainerColor = if (filterName.startsWith("Обрані")) PortOrange else PortCyan,
                                selectedLabelColor = if (filterName.startsWith("Обрані")) Color.White else Color.Black
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Великий список техніки на всю доступну висоту екрана
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(PortDarkBg, RoundedCornerShape(12.dp))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (filteredEquipment.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Нічого не знайдено", color = PortTextMuted, fontSize = 14.sp)
                            }
                        }
                    } else {
                        items(
                            items = filteredEquipment,
                            key = { it.id }
                        ) { eq ->
                            val previouslyTaken = editingEvent?.equipmentQuantities?.get(eq.id) ?: 0
                            val maxAllowed = eq.availableQty + previouslyTaken
                            val pickedQty = selectedMap[eq.id] ?: 0
                            val isSelected = pickedQty > 0

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) PortCyan.copy(alpha = 0.12f) else PortCardBg)
                                    .border(
                                        width = if (isSelected) 1.dp else 0.dp,
                                        color = if (isSelected) PortCyan else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        if (eq.totalQty == 1) {
                                            if (isSelected) selectedMap.remove(eq.id) else selectedMap[eq.id] = 1
                                        } else if (pickedQty == 0 && maxAllowed > 0) {
                                            selectedMap[eq.id] = 1
                                        }
                                    }
                                    .padding(vertical = 8.dp, horizontal = 10.dp)
                            ) {
                                if (eq.totalQty == 1) {
                                    Checkbox(
                                        checked = isSelected,
                                        onCheckedChange = { checked ->
                                            if (checked) selectedMap[eq.id] = 1 else selectedMap.remove(eq.id)
                                        },
                                        colors = CheckboxDefaults.colors(checkedColor = PortCyan, checkmarkColor = Color.Black)
                                    )
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = if (eq.totalQty > 1) 6.dp else 0.dp)
                                ) {
                                    Text(
                                        text = "${eq.id} • ${eq.name}",
                                        color = PortTextMain,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = eq.subtitle,
                                        color = PortTextMuted,
                                        fontSize = 12.sp
                                    )
                                }

                                if (eq.totalQty > 1) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                if (pickedQty > 1) selectedMap[eq.id] = pickedQty - 1
                                                else selectedMap.remove(eq.id)
                                            },
                                            enabled = pickedQty > 0,
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Text(
                                                text = "-",
                                                color = if (pickedQty > 0) PortCyan else PortTextMuted,
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Text(
                                            text = "$pickedQty / $maxAllowed",
                                            color = if (pickedQty > 0) PortCyan else PortTextMuted,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )

                                        IconButton(
                                            onClick = {
                                                if (pickedQty < maxAllowed) selectedMap[eq.id] = pickedQty + 1
                                            },
                                            enabled = pickedQty < maxAllowed,
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Text(
                                                text = "+",
                                                color = if (pickedQty < maxAllowed) PortCyan else PortTextMuted,
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = { currentStep = 0 },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("← Деталі", color = PortTextMuted, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = {
                            onSaveEvent(title, dateTime, location, price, selectedMap.toMap())
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PortOrange, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = if (editingEvent == null) "Створити (${selectedMap.size} поз.)" else "Зберегти (${selectedMap.size} поз.)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// --- 3. ДЕТАЛЬНА КАРТКА ОБЛАДНАННЯ (ПЕРЕГЛЯД, РЕДАГУВАННЯ, РЕМОНТ, ВИДАЛЕННЯ) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquipmentDetailSheet(
    item: DemoEquipment,
    onDismiss: () -> Unit,
    onSaveChanges: (DemoEquipment) -> Unit,
    onDeleteEquipment: (DemoEquipment) -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    var copied by remember(item.id) { mutableStateOf(false) }
    var isEditing by remember(item.id) { mutableStateOf(false) }
    var showDeleteConfirm by remember(item.id) { mutableStateOf(false) }

    var editName by remember(item) { mutableStateOf(item.name) }
    var editSubtitle by remember(item) { mutableStateOf(item.subtitle) }
    var editWarning by remember(item) { mutableStateOf(item.warningText ?: "") }
    var editSerial by remember(item) { mutableStateOf(item.serialNumber ?: "") }
    var editDescription by remember(item) { mutableStateOf(item.description ?: "") }
    var editPurchaseInfo by remember(item) { mutableStateOf(item.purchaseInfo ?: "") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = PortDarkBg,
        unfocusedContainerColor = PortDarkBg,
        focusedBorderColor = PortCyan,
        focusedLabelColor = PortCyan,
        focusedTextColor = PortTextMain,
        unfocusedTextColor = PortTextMain
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = PortCardBg,
        contentColor = PortTextMain
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Шапка: Код + Статус + Кнопки редагування та видалення
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "${item.id} • ${item.category}",
                    color = PortCyan,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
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
                    if (!isEditing) {
                        IconButton(
                            onClick = { isEditing = true },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Редагувати",
                                tint = PortCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Видалити",
                                tint = StatusRed,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            if (isEditing) {
                // ================= РЕЖИМ РЕДАГУВАННЯ =================
                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    label = { Text("Назва пристрою") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = editSubtitle,
                    onValueChange = { editSubtitle = it },
                    label = { Text("Короткі характеристики") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = editWarning,
                    onValueChange = { editWarning = it },
                    label = { Text("Примітка про поломку / попередження") },
                    placeholder = { Text("Напр. ⚠️ 1 шт: надламаний штекер", color = PortTextMuted) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = editSerial,
                    onValueChange = { editSerial = it },
                    label = { Text("Серійний номер (S/N)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = editDescription,
                    onValueChange = { editDescription = it },
                    label = { Text("Опис та комплектація") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = editPurchaseInfo,
                    onValueChange = { editPurchaseInfo = it },
                    label = { Text("Примітка про покупку / оренду") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = {
                            editName = item.name
                            editSubtitle = item.subtitle
                            editWarning = item.warningText ?: ""
                            editSerial = item.serialNumber ?: ""
                            editDescription = item.description ?: ""
                            editPurchaseInfo = item.purchaseInfo ?: ""
                            isEditing = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Скасувати", color = PortTextMuted)
                    }

                    Button(
                        onClick = {
                            val updated = item.copy(
                                name = editName.trim().ifBlank { item.name },
                                subtitle = editSubtitle.trim(),
                                warningText = editWarning.trim().ifBlank { null },
                                serialNumber = editSerial.trim().ifBlank { null },
                                description = editDescription.trim().ifBlank { null },
                                purchaseInfo = editPurchaseInfo.trim().ifBlank { null }
                            )
                            onSaveChanges(updated)
                            isEditing = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PortOrange,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Зберегти", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                // ================= РЕЖИМ ПЕРЕГЛЯДУ =================
                Text(
                    text = item.name,
                    color = PortTextMain,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = item.subtitle,
                    color = PortTextMuted,
                    fontSize = 14.sp
                )

                if (!item.warningText.isNullOrBlank()) {
                    Surface(
                        color = StatusRed.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = item.warningText,
                            color = StatusRed,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                HorizontalDivider(color = PortDarkBg)

                // --- ШВИДКЕ КЕРУВАННЯ РЕМОНТОМ / ПОЛОМКАМИ ---
                if (item.totalQty == 1) {
                    val isInRepair = item.statusText == "У ремонті" || item.statusColorArgb == StatusRed.toArgb()
                    val isOnEvent = item.statusText.startsWith("На події")

                    if (!isOnEvent) {
                        OutlinedButton(
                            onClick = {
                                val updated = if (isInRepair) {
                                    item.copy(
                                        availableQty = 1,
                                        statusText = "Вільний",
                                        statusColorArgb = StatusGreen.toArgb(),
                                        warningText = null
                                    )
                                } else {
                                    item.copy(
                                        availableQty = 0,
                                        statusText = "У ремонті",
                                        statusColorArgb = StatusRed.toArgb(),
                                        warningText = item.warningText ?: "⚠️ Потребує ремонту"
                                    )
                                }
                                onSaveChanges(updated)
                            },
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (isInRepair) StatusGreen else StatusRed
                            ),
                            border = BorderStroke(1.dp, if (isInRepair) StatusGreen else StatusRed),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isInRepair) "✓ Повернути з ремонту (Вільний)" else "⚠️ Відправити в ремонт",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                } else {
                    // Для групових позицій (кабелі, переноски, Hagibis)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PortDarkBg, RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Справні на складі: ${item.availableQty} із ${item.totalQty}",
                            color = PortTextMain,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val newAvail = (item.availableQty - 1).coerceAtLeast(0)
                                    val brokenCount = item.totalQty - newAvail
                                    val updated = item.copy(
                                        availableQty = newAvail,
                                        statusText = if (newAvail > 0) "Доступно: $newAvail з ${item.totalQty}" else "Немає справних (0 з ${item.totalQty})",
                                        statusColorArgb = if (newAvail > 0) StatusGreen.toArgb() else StatusRed.toArgb(),
                                        warningText = "⚠️ $brokenCount шт. пошкоджено / не в строю"
                                    )
                                    onSaveChanges(updated)
                                },
                                enabled = item.availableQty > 0,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRed),
                                border = BorderStroke(1.dp, if (item.availableQty > 0) StatusRed else PortTextMuted),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("-1 Зламаний", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }

                            OutlinedButton(
                                onClick = {
                                    val newAvail = (item.availableQty + 1).coerceAtMost(item.totalQty)
                                    val brokenCount = item.totalQty - newAvail
                                    val updated = item.copy(
                                        availableQty = newAvail,
                                        statusText = "Доступно: $newAvail з ${item.totalQty}",
                                        statusColorArgb = StatusGreen.toArgb(),
                                        warningText = if (brokenCount == 0) null else "⚠️ $brokenCount шт. пошкоджено / не в строю"
                                    )
                                    onSaveChanges(updated)
                                },
                                enabled = item.availableQty < item.totalQty,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusGreen),
                                border = BorderStroke(1.dp, if (item.availableQty < item.totalQty) StatusGreen else PortTextMuted),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("+1 Справний", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                if (!item.serialNumber.isNullOrBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PortDarkBg, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Column {
                            Text("Серійний номер (S/N)", color = PortTextMuted, fontSize = 11.sp)
                            Text(
                                text = item.serialNumber,
                                color = PortTextMain,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        TextButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(item.serialNumber))
                                copied = true
                            }
                        ) {
                            Text(
                                text = if (copied) "Скопійовано ✓" else "Копіювати",
                                color = if (copied) StatusGreen else PortCyan,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Опис та комплектація", color = PortTextMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = item.description?.takeIf { it.isNotBlank() } ?: "Детальний опис ще не додано.",
                        color = PortTextMain,
                        fontSize = 14.sp
                    )
                }

                if (!item.purchaseInfo.isNullOrBlank()) {
                    Text(
                        text = item.purchaseInfo,
                        color = PortTextMuted,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = PortCyan, contentColor = Color.Black),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Закрити", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // Діалог підтвердження видалення пристрою
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = PortCardBg,
            title = {
                Text("Видалити пристрій?", color = PortTextMain, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    text = "Ви точно хочете видалити «${item.id} • ${item.name}» зі складу?",
                    color = PortTextMuted,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteEquipment(item)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusRed, contentColor = Color.White)
                ) {
                    Text("Видалити", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Скасувати", color = PortTextMuted)
                }
            }
        )
    }
}

// --- 4. ВІКНО ДОДАВАННЯ НОВОЇ ТЕХНІКИ ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEquipmentBottomSheet(
    existingIds: List<String>,
    onDismiss: () -> Unit,
    onAddEquipment: (DemoEquipment) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val categories = remember { InventoryData.categories.filter { it != "Всі" } }

    var selectedCategory by remember { mutableStateOf(categories.first()) }
    var customId by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var qtyText by remember { mutableStateOf("1") }
    var serialNumber by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var purchaseInfo by remember { mutableStateOf("") }

    val suggestedId = remember(selectedCategory, existingIds) {
        val prefix = when (selectedCategory) {
            "Камери" -> "CAM"
            "Дрони" -> "DRN"
            "Радіосистеми" -> "MIC"
            "Звук" -> "AUD"
            "Ноутбуки" -> "LAP"
            "Карти захоплення" -> "CAP"
            "Контролери" -> "CTRL"
            "Кабелі" -> "CBL"
            else -> "EQ"
        }
        val maxNum = existingIds
            .filter { it.startsWith("$prefix-") }
            .mapNotNull { it.substringAfter("$prefix-").toIntOrNull() }
            .maxOrNull() ?: 0
        "$prefix-${(maxNum + 1).toString().padStart(3, '0')}"
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = PortDarkBg,
        unfocusedContainerColor = PortDarkBg,
        focusedBorderColor = PortCyan,
        focusedLabelColor = PortCyan,
        focusedTextColor = PortTextMain,
        unfocusedTextColor = PortTextMain
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PortCardBg,
        contentColor = PortTextMain
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Новий пристрій на склад",
                    color = PortTextMain,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Закрити", tint = PortTextMuted)
                }
            }

            Text("Категорія", color = PortTextMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = PortDarkBg,
                            labelColor = PortTextMuted,
                            selectedContainerColor = PortCyan,
                            selectedLabelColor = Color.Black
                        )
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = customId,
                    onValueChange = { customId = it.uppercase() },
                    label = { Text("Код (ID)") },
                    placeholder = { Text(suggestedId, color = PortTextMuted) },
                    singleLine = true,
                    modifier = Modifier.weight(1.3f),
                    colors = fieldColors
                )
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Кількість") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(0.9f),
                    colors = fieldColors
                )
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Назва пристрою *") },
                placeholder = { Text("Напр. Sony FX3 або Кабель SDI 15m", color = PortTextMuted) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors
            )

            OutlinedTextField(
                value = subtitle,
                onValueChange = { subtitle = it },
                label = { Text("Короткі характеристики") },
                placeholder = { Text("Напр. 4K • E-mount • Full Frame", color = PortTextMuted) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors
            )

            OutlinedTextField(
                value = serialNumber,
                onValueChange = { serialNumber = it },
                label = { Text("Серійний номер (S/N, необов'язково)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Опис / комплектація (необов'язково)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors
            )

            OutlinedTextField(
                value = purchaseInfo,
                onValueChange = { purchaseInfo = it },
                label = { Text("Примітка про покупку / оренду") },
                placeholder = { Text("Напр. Оренда до 28.12 або Куплено 2025", color = PortTextMuted) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors
            )

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = {
                    val finalId = customId.trim().ifBlank { suggestedId }
                    val finalQty = (qtyText.toIntOrNull() ?: 1).coerceAtLeast(1)
                    val initialStatus = if (finalQty > 1) "Доступно: $finalQty з $finalQty" else "Вільний"

                    val newItem = DemoEquipment(
                        id = finalId,
                        name = name.trim(),
                        category = selectedCategory,
                        subtitle = subtitle.trim().ifBlank { selectedCategory },
                        statusText = initialStatus,
                        statusColor = StatusGreen,
                        totalQty = finalQty,
                        availableQty = finalQty,
                        serialNumber = serialNumber.trim().ifBlank { null },
                        description = description.trim().ifBlank { null },
                        purchaseInfo = purchaseInfo.trim().ifBlank { null }
                    )
                    onAddEquipment(newItem)
                },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = PortOrange, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Додати на склад", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}