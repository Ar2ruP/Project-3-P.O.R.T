package ua.premierstudio.port

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// --- КАРТКА ПОДІЇ ---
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

// --- ВІКНО СТВОРЕННЯ ТА РЕДАГУВАННЯ ПОДІЇ (БЕЗ СТРОБІВ + ЛІЧИЛЬНИКИ - / +) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventFormBottomSheet(
    editingEvent: StudioEvent? = null,
    selectableEquipment: List<DemoEquipment>,
    onDismiss: () -> Unit,
    onSaveEvent: (String, String, String, String, Map<String, Int>) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf(editingEvent?.title ?: "") }
    var dateTime by remember { mutableStateOf(editingEvent?.dateTime ?: "20.11.2026 • 10:00 – 18:00") }
    var location by remember { mutableStateOf(editingEvent?.location ?: "") }
    var price by remember {
        mutableStateOf(editingEvent?.price?.replace(" грн", "")?.trim() ?: "")
    }
    var eqSearch by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Всі") }

    // Карта обраної техніки: ID -> кількість взятих штук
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

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        sheetGesturesEnabled = false, // Прибирає конфлікт свайпу вікна зі скролом списку (строби)
        containerColor = PortCardBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (editingEvent == null) "Нова подія / трансляція" else "Редагувати подію",
                    color = PortTextMain,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Закрити", tint = PortTextMuted)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Назва події") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PortCyan,
                    focusedLabelColor = PortCyan,
                    focusedTextColor = PortTextMain,
                    unfocusedTextColor = PortTextMain
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = dateTime,
                    onValueChange = { dateTime = it },
                    label = { Text("Дата і час") },
                    singleLine = true,
                    modifier = Modifier.weight(1.4f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PortCyan,
                        focusedLabelColor = PortCyan,
                        focusedTextColor = PortTextMain,
                        unfocusedTextColor = PortTextMain
                    )
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Ціна (грн)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PortCyan,
                        focusedLabelColor = PortCyan,
                        focusedTextColor = PortTextMain,
                        unfocusedTextColor = PortTextMain
                    )
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Локація (місто / зал)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PortCyan,
                    focusedLabelColor = PortCyan,
                    focusedTextColor = PortTextMain,
                    unfocusedTextColor = PortTextMain
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Підбір техніки (обрано: ${selectedMap.size} поз.)",
                    color = PortCyan,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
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

            Spacer(modifier = Modifier.height(6.dp))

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
                                .padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Нічого не знайдено", color = PortTextMuted, fontSize = 13.sp)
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
                                .padding(vertical = 6.dp, horizontal = 8.dp)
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
                                    .padding(start = if (eq.totalQty > 1) 8.dp else 0.dp)
                            ) {
                                Text(
                                    text = "${eq.id} • ${eq.name}",
                                    color = PortTextMain,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = eq.subtitle,
                                    color = PortTextMuted,
                                    fontSize = 11.sp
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
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Text(
                                            text = "-",
                                            color = if (pickedQty > 0) PortCyan else PortTextMuted,
                                            fontSize = 18.sp,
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
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Text(
                                            text = "+",
                                            color = if (pickedQty < maxAllowed) PortCyan else PortTextMuted,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    onSaveEvent(title, dateTime, location, price, selectedMap.toMap())
                },
                colors = ButtonDefaults.buttonColors(containerColor = PortOrange, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = if (editingEvent == null) "Створити подію (${selectedMap.size} поз.)" else "Зберегти зміни (${selectedMap.size} поз.)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquipmentDetailSheet(
    item: DemoEquipment,
    onDismiss: () -> Unit
) {
    val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = PortCardBg,
        contentColor = PortTextMain
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Шапка: Код + Статус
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

            // Назва та короткий опис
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

            // Попередження (якщо є поломка чи база в дорозі)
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

            // Серійний номер з кнопкою копіювання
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
                            clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(item.serialNumber))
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

            // Детальний опис / комплектація
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Опис та комплектація", color = PortTextMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    text = item.description?.takeIf { it.isNotBlank() } ?: "Детальний опис ще не додано.",
                    color = PortTextMain,
                    fontSize = 14.sp
                )
            }

            // Кількість (для групових позицій)
            if (item.totalQty > 1) {
                Text(
                    text = "Кількість на складі: ${item.availableQty} вільних із ${item.totalQty} всього",
                    color = PortTextMuted,
                    fontSize = 13.sp
                )
            }

            // Інформація про покупку / походження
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