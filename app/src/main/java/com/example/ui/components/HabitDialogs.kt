package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AchievementRuleEntity
import com.example.data.local.CATEGORY_EXERCISE
import com.example.data.local.CATEGORY_PERSONAL
import com.example.data.local.DateUtils
import com.example.data.local.ExerciseHabitEntity
import com.example.data.local.HabitCategoryEntity
import com.example.data.local.HabitImageStorage
import com.example.data.local.SessionLogEntity
import com.example.data.model.AchievementMetricType
import com.example.data.model.BodyZone
import com.example.data.model.EffortLevel
import com.example.data.repository.GamificationEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.designsystem.InkBadge
import com.example.designsystem.InkCard
import com.example.designsystem.InkDashedDivider
import com.example.designsystem.InkDialog
import com.example.designsystem.InkFilterChip
import com.example.designsystem.InkIconButton
import com.example.designsystem.InkOutlinedButton
import com.example.designsystem.InkPrimaryButton
import com.example.designsystem.InkTheme
import com.example.designsystem.InkToggleSwitch

@Composable
private fun inkTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = InkTheme.colors.ink,
    unfocusedTextColor = InkTheme.colors.ink,
    focusedBorderColor = InkTheme.colors.borderStrong,
    unfocusedBorderColor = InkTheme.colors.border,
    focusedLabelColor = InkTheme.colors.ink,
    unfocusedLabelColor = InkTheme.colors.inkMuted,
    cursorColor = InkTheme.colors.ink,
    focusedContainerColor = InkTheme.colors.paper,
    unfocusedContainerColor = InkTheme.colors.paper,
    errorBorderColor = InkTheme.colors.error,
    errorLabelColor = InkTheme.colors.error
)

@Composable
fun HabitFormDialog(
    isEdit: Boolean,
    categories: List<HabitCategoryEntity>,
    initialTitle: String = "",
    initialCategory: String = CATEGORY_PERSONAL,
    initialZone: BodyZone = BodyZone.GENERAL,
    initialUrl: String = "",
    initialNotes: String = "",
    initialImagePath: String = "",
    initialDaysMask: Int = 127,
    isSermefImport: Boolean = false,
    hasVideoDetected: Boolean = false,
    onCreateCategory: (name: String, onCreated: (String) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onSave: (title: String, categoryName: String, zone: BodyZone, url: String, notes: String, daysMask: Int, imagePath: String) -> Unit
) {
    val colors = InkTheme.colors
    val shapes = InkTheme.shapes
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isSermefHabit = isSermefImport || initialUrl.contains("sermef.es", ignoreCase = true)
    var title by remember(initialTitle) { mutableStateOf(initialTitle) }
    var selectedCategory by remember(initialCategory, isSermefHabit) {
        mutableStateOf(if (isSermefHabit) CATEGORY_EXERCISE else initialCategory.ifBlank { CATEGORY_PERSONAL })
    }
    var selectedZone by remember(initialZone) { mutableStateOf(initialZone) }
    var url by remember(initialUrl) { mutableStateOf(initialUrl) }
    var notes by remember(initialNotes) { mutableStateOf(initialNotes) }
    var imagePath by remember(initialImagePath) { mutableStateOf(initialImagePath) }
    var daysMask by remember(initialDaysMask) { mutableIntStateOf(if (initialDaysMask == 0) 127 else initialDaysMask) }
    var showTitleError by remember { mutableStateOf(false) }

    var showInlineNewCategory by remember { mutableStateOf(false) }
    var newCategoryInput by remember { mutableStateOf("") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                scope.launch {
                    val savedPath = withContext(Dispatchers.IO) {
                        HabitImageStorage.copyPickedImageToInternal(context, uri)
                    }
                    if (!savedPath.isNullOrBlank()) {
                        if (imagePath.isNotBlank() && imagePath != initialImagePath) {
                            HabitImageStorage.deleteImageFile(context, imagePath)
                        }
                        imagePath = savedPath
                    }
                }
            }
        }
    )

    val isExerciseCategory = selectedCategory.equals(CATEGORY_EXERCISE, ignoreCase = true)
    val dialogTitle = when {
        isEdit -> stringResource(R.string.habit_form_edit_title)
        isSermefImport -> stringResource(R.string.habit_form_sermef_title)
        else -> stringResource(R.string.habit_form_new_title)
    }

    InkDialog(
        title = dialogTitle,
        onDismissRequest = onDismiss,
        confirmText = stringResource(R.string.action_save),
        confirmTestTag = "habit_save_button",
        onConfirm = {
            if (title.isBlank()) {
                showTitleError = true
            } else {
                val finalCategory = if (isSermefHabit) CATEGORY_EXERCISE else selectedCategory
                val finalUrl = if (finalCategory.equals(CATEGORY_EXERCISE, ignoreCase = true)) url.trim() else ""
                val finalZone = if (finalCategory.equals(CATEGORY_EXERCISE, ignoreCase = true)) selectedZone else BodyZone.GENERAL
                onSave(title.trim(), finalCategory, finalZone, finalUrl, notes.trim(), daysMask, imagePath)
            }
        },
        dismissText = stringResource(R.string.action_cancel)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 460.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isSermefHabit) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(InkTheme.spacing.strokeDefault, colors.borderStrong, shapes.control())
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayCircle,
                        contentDescription = null,
                        tint = colors.ink,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (hasVideoDetected) {
                            "SERMEF · Categoría Ejercicio (vídeo detectado)"
                        } else {
                            "SERMEF · Categoría Ejercicio"
                        },
                        style = InkTheme.typography.subtitle.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.ink
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    if (showTitleError && it.isNotBlank()) showTitleError = false
                },
                label = { Text(stringResource(R.string.habit_form_name_label)) },
                placeholder = {
                    Text(
                        if (isExerciseCategory) "Ej: Estiramiento cervical lateral"
                        else "Ej: Estudiar 45 min, Leer, Revisar correo..."
                    )
                },
                singleLine = true,
                isError = showTitleError,
                supportingText = if (showTitleError) {
                    { Text("Escribe un nombre para el hábito", color = colors.error) }
                } else null,
                colors = inkTextFieldColors(),
                shape = shapes.control(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("habit_title_input")
            )

            Text(
                text = stringResource(R.string.habit_form_category_label).uppercase(),
                style = InkTheme.typography.sectionHeader,
                color = colors.inkSecondary
            )

            if (isSermefHabit) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(InkTheme.spacing.strokeDefault, colors.border, shapes.control())
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = colors.ink,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "$CATEGORY_EXERCISE (asignada automáticamente a SERMEF)",
                        style = InkTheme.typography.subtitle,
                        color = colors.ink
                    )
                }
            } else {
                val categoryNames = remember(categories, selectedCategory) {
                    val list = categories.map { it.name }.toMutableList()
                    if (list.none { it.equals(selectedCategory, ignoreCase = true) }) {
                        list.add(selectedCategory)
                    }
                    list
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    categoryNames.forEach { catName ->
                        val selected = selectedCategory.equals(catName, ignoreCase = true)
                        InkFilterChip(
                            label = catName,
                            selected = selected,
                            onClick = { selectedCategory = catName },
                            modifier = Modifier.testTag("habit_cat_chip_$catName")
                        )
                    }
                    InkFilterChip(
                        label = "+ Nueva",
                        selected = showInlineNewCategory,
                        onClick = { showInlineNewCategory = !showInlineNewCategory },
                        modifier = Modifier.testTag("habit_inline_add_cat")
                    )
                }

                if (showInlineNewCategory) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newCategoryInput,
                            onValueChange = { newCategoryInput = it },
                            placeholder = { Text("Ej: Idiomas, Lectura...") },
                            singleLine = true,
                            colors = inkTextFieldColors(),
                            shape = shapes.control(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("inline_category_input")
                        )
                        InkPrimaryButton(
                            text = "Crear",
                            onClick = {
                                val candidate = newCategoryInput.trim()
                                if (candidate.isNotBlank()) {
                                    onCreateCategory(candidate) { created ->
                                        selectedCategory = created
                                        newCategoryInput = ""
                                        showInlineNewCategory = false
                                    }
                                }
                            },
                            modifier = Modifier.testTag("inline_category_save")
                        )
                    }
                }
            }

            if (isExerciseCategory) {
                Text(
                    text = stringResource(R.string.habit_form_zone_label).uppercase(),
                    style = InkTheme.typography.sectionHeader,
                    color = colors.inkSecondary
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BodyZone.entries.forEach { zone ->
                        InkFilterChip(
                            label = zone.shortLabel,
                            selected = selectedZone == zone,
                            onClick = { selectedZone = zone }
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.habit_form_days_label).uppercase(),
                style = InkTheme.typography.sectionHeader,
                color = colors.inkSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DateUtils.dayLabelsShort.forEachIndexed { idx, dayLabel ->
                    val bit = 1 shl idx
                    val active = (daysMask and bit) != 0
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (active) colors.ink else colors.paper)
                            .border(
                                width = if (active) InkTheme.spacing.strokeStrong else InkTheme.spacing.strokeDefault,
                                color = if (active) colors.ink else colors.border,
                                shape = CircleShape
                            )
                            .clickable {
                                val toggled = daysMask xor bit
                                if (toggled != 0) daysMask = toggled
                            }
                            .testTag("day_toggle_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = dayLabel,
                            style = InkTheme.typography.button,
                            color = if (active) colors.paper else colors.ink
                        )
                    }
                }
            }

            // Spacious step-by-step explanation editor with quick bullet & numbered step helpers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "EXPLICACIÓN Y PASOS",
                    style = InkTheme.typography.sectionHeader,
                    color = colors.inkSecondary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InkFilterChip(
                    label = "+ Guion (- )",
                    selected = false,
                    onClick = {
                        val prefix = if (notes.isBlank() || notes.endsWith("\n")) "- " else "\n- "
                        notes += prefix
                    },
                    modifier = Modifier.testTag("habit_add_bullet_step")
                )
                InkFilterChip(
                    label = "+ Paso (1.)",
                    selected = false,
                    onClick = {
                        val nextNum = notes.lines().count { it.trim().matches(Regex("^\\d+[.)].*")) } + 1
                        val prefix = if (notes.isBlank() || notes.endsWith("\n")) "$nextNum. " else "\n$nextNum. "
                        notes += prefix
                    },
                    modifier = Modifier.testTag("habit_add_numbered_step")
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(stringResource(R.string.habit_form_notes_label)) },
                placeholder = {
                    Text(
                        if (isExerciseCategory) {
                            "- Calentar 3 min\n- 3 series x 10 repeticiones\n- Descanso de 45 segundos"
                        } else {
                            "1. Preparar el material\n2. Bloque de 45 min sin móvil\n3. Repasar notas al terminar"
                        }
                    )
                },
                minLines = 4,
                maxLines = 8,
                colors = inkTextFieldColors(),
                shape = shapes.control(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("habit_notes_input")
            )

            // Explanatory Image Picker (zero-permission Android Photo Picker)
            Text(
                text = "IMAGEN EXPLICATIVA (OPCIONAL)",
                style = InkTheme.typography.sectionHeader,
                color = colors.inkSecondary
            )

            if (imagePath.isNotBlank()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(shapes.control())
                            .border(InkTheme.spacing.strokeStrong, colors.borderStrong, shapes.control())
                            .testTag("habit_form_image_preview")
                    ) {
                        HabitImageView(
                            imagePath = imagePath,
                            contentDescription = "Vista previa de la imagen explicativa",
                            maxDimension = 720,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(150.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        InkOutlinedButton(
                            text = "Cambiar imagen",
                            icon = Icons.Rounded.AddPhotoAlternate,
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("habit_change_image_button")
                        )
                        InkOutlinedButton(
                            text = "Quitar",
                            icon = Icons.Rounded.DeleteOutline,
                            onClick = {
                                if (imagePath != initialImagePath) {
                                    HabitImageStorage.deleteImageFile(context, imagePath)
                                }
                                imagePath = ""
                            },
                            modifier = Modifier.testTag("habit_remove_image_button")
                        )
                    }
                }
            } else {
                InkOutlinedButton(
                    text = "Adjuntar imagen explicativa",
                    icon = Icons.Rounded.AddPhotoAlternate,
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("habit_pick_image_button")
                )
            }

            if (isExerciseCategory) {
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text(stringResource(R.string.habit_form_url_label)) },
                    placeholder = { Text("https://ejercicios.sermef.es/#/") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Link,
                            contentDescription = null,
                            tint = colors.inkSecondary
                        )
                    },
                    singleLine = true,
                    colors = inkTextFieldColors(),
                    shape = shapes.control(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("habit_url_input")
                )
            }
        }
    }
}

@Composable
fun ManageCategoriesDialog(
    categories: List<HabitCategoryEntity>,
    onAddCategory: (String) -> Unit,
    onDeleteCategory: (HabitCategoryEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = InkTheme.colors
    val shapes = InkTheme.shapes
    var newName by remember { mutableStateOf("") }

    InkDialog(
        title = stringResource(R.string.category_manage_title),
        onDismissRequest = onDismiss,
        confirmText = "Listo",
        onConfirm = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 420.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text(stringResource(R.string.category_add_title)) },
                    placeholder = { Text("Ej: Lectura, Idiomas...") },
                    singleLine = true,
                    colors = inkTextFieldColors(),
                    shape = shapes.control(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("manage_category_input")
                )
                InkIconButton(
                    icon = Icons.Rounded.Add,
                    contentDescription = "Crear categoría",
                    inverted = true,
                    onClick = {
                        val clean = newName.trim()
                        if (clean.isNotBlank()) {
                            onAddCategory(clean)
                            newName = ""
                        }
                    },
                    modifier = Modifier.testTag("manage_category_add_button")
                )
            }

            InkDashedDivider()

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.forEach { cat ->
                    InkCard(contentPadding = 10.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = cat.name,
                                    style = InkTheme.typography.title,
                                    color = colors.ink
                                )
                                if (cat.isSystemExercise) {
                                    Text(
                                        text = "Categoría vinculada a SERMEF",
                                        style = InkTheme.typography.caption,
                                        color = colors.inkMuted
                                    )
                                }
                            }
                            if (cat.isSystemExercise) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Categoría protegida",
                                    tint = colors.inkMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                InkIconButton(
                                    icon = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Eliminar categoría ${cat.name}",
                                    bordered = false,
                                    onClick = { onDeleteCategory(cat) },
                                    modifier = Modifier.testTag("delete_category_${cat.name}")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SessionCheckDialog(
    habit: ExerciseHabitEntity,
    existingTodayLog: SessionLogEntity?,
    recentLogs: List<SessionLogEntity>,
    xpUnit: String,
    baseSessionXp: Int = GamificationEngine.BASE_SESSION_XP,
    isTimeMode: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (comment: String, effortLevel: Int, isDoubleEffort: Boolean) -> Unit,
    onUnmark: () -> Unit
) {
    val colors = InkTheme.colors
    val shapes = InkTheme.shapes
    var comment by remember(existingTodayLog) { mutableStateOf(existingTodayLog?.comment ?: "") }
    var effortLevel by remember(existingTodayLog) { mutableIntStateOf(existingTodayLog?.effortLevel ?: 2) }
    var isDoubleEffort by remember(existingTodayLog) { mutableStateOf(existingTodayLog?.isDoubleEffort ?: false) }

    val previewXp = GamificationEngine.calculateSessionXp(
        comment = comment,
        effortLevel = effortLevel,
        isDoubleEffort = isDoubleEffort,
        baseSessionXp = baseSessionXp,
        isTimeMode = isTimeMode
    )

    InkDialog(
        title = habit.title,
        onDismissRequest = onDismiss,
        confirmText = stringResource(R.string.session_save),
        confirmTestTag = "session_save_button",
        onConfirm = { onSave(comment, effortLevel, isDoubleEffort) },
        dismissText = stringResource(R.string.action_cancel)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 460.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InkBadge(text = habit.categoryName, inverted = false)
                InkBadge(
                    text = if (isDoubleEffort) "+$previewXp $xpUnit (×2)" else "+$previewXp $xpUnit",
                    inverted = true
                )
            }

            // Prominent Double Effort (×2 Boost) Toggle Card
            InkCard(
                emphasized = isDoubleEffort,
                onClick = { isDoubleEffort = !isDoubleEffort },
                contentPadding = 12.dp,
                modifier = Modifier.testTag("session_double_effort_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = colors.ink,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Doble esfuerzo (Boost ×2 $xpUnit)",
                            style = InkTheme.typography.title.copy(fontWeight = FontWeight.Bold),
                            color = colors.ink
                        )
                        Text(
                            text = "Ej: doble tiempo o dos sesiones hoy",
                            style = InkTheme.typography.caption,
                            color = colors.inkMuted
                        )
                    }
                    InkToggleSwitch(
                        checked = isDoubleEffort,
                        onCheckedChange = { isDoubleEffort = it },
                        modifier = Modifier.testTag("session_double_effort_switch")
                    )
                }
            }

            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                label = { Text(stringResource(R.string.session_comment_label)) },
                placeholder = { Text(stringResource(R.string.session_comment_placeholder)) },
                minLines = 2,
                maxLines = 4,
                colors = inkTextFieldColors(),
                shape = shapes.control(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("session_comment_input")
            )

            Text(
                text = stringResource(R.string.session_effort_label).uppercase(),
                style = InkTheme.typography.sectionHeader,
                color = colors.inkSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EffortLevel.entries.forEach { level ->
                    InkFilterChip(
                        label = level.label,
                        selected = effortLevel == level.value,
                        onClick = { effortLevel = level.value },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("effort_chip_${level.value}")
                    )
                }
            }

            val previousWithComments = recentLogs.filter { it.comment.isNotBlank() }.take(3)
            if (previousWithComments.isNotEmpty()) {
                InkDashedDivider()
                Text(
                    text = stringResource(R.string.session_recent_notes).uppercase(),
                    style = InkTheme.typography.sectionHeader,
                    color = colors.inkSecondary
                )
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    previousWithComments.forEach { log ->
                        InkCard(contentPadding = 10.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${DateUtils.formatDisplayShort(log.dateKey)} · ${EffortLevel.fromValue(log.effortLevel).label}",
                                    style = InkTheme.typography.caption.copy(fontWeight = FontWeight.Bold),
                                    color = colors.inkSecondary
                                )
                                if (log.isDoubleEffort) {
                                    InkBadge(text = "×2", inverted = true)
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = log.comment,
                                style = InkTheme.typography.subtitle,
                                color = colors.ink
                            )
                        }
                    }
                }
            }

            if (existingTodayLog != null) {
                InkOutlinedButton(
                    text = stringResource(R.string.session_unmark),
                    icon = Icons.Rounded.DeleteOutline,
                    onClick = onUnmark,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("session_unmark_button")
                )
            }
        }
    }
}

@Composable
fun AchievementRuleDialog(
    editingRule: AchievementRuleEntity?,
    onDismiss: () -> Unit,
    onSave: (title: String, description: String, metric: AchievementMetricType, target: Int) -> Unit
) {
    val colors = InkTheme.colors
    val shapes = InkTheme.shapes
    var title by remember(editingRule) { mutableStateOf(editingRule?.title ?: "") }
    var description by remember(editingRule) { mutableStateOf(editingRule?.description ?: "") }
    var metric by remember(editingRule) {
        mutableStateOf(
            if (editingRule != null) AchievementMetricType.fromKey(editingRule.metricType)
            else AchievementMetricType.STREAK_DAYS
        )
    }
    var targetText by remember(editingRule) {
        mutableStateOf((editingRule?.targetValue ?: 5).toString())
    }
    var showTitleError by remember { mutableStateOf(false) }

    val parsedTarget = targetText.toIntOrNull()?.coerceIn(1, 365) ?: 1

    InkDialog(
        title = if (editingRule != null) "Editar logro" else "Nuevo logro",
        onDismissRequest = onDismiss,
        confirmText = stringResource(R.string.action_save),
        confirmTestTag = "achievement_rule_save_button",
        onConfirm = {
            if (title.isBlank()) {
                showTitleError = true
            } else {
                onSave(title.trim(), description.trim(), metric, parsedTarget)
            }
        },
        dismissText = stringResource(R.string.action_cancel)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 460.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    if (showTitleError && it.isNotBlank()) showTitleError = false
                },
                label = { Text("Nombre del logro") },
                placeholder = { Text("Ej: Racha de 14 días, 10 dobles esfuerzos...") },
                singleLine = true,
                isError = showTitleError,
                supportingText = if (showTitleError) {
                    { Text("Escribe un nombre para el logro", color = colors.error) }
                } else null,
                colors = inkTextFieldColors(),
                shape = shapes.control(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("achievement_title_input")
            )

            Text(
                text = "TIPO DE OBJETIVO",
                style = InkTheme.typography.sectionHeader,
                color = colors.inkSecondary
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AchievementMetricType.entries.forEach { option ->
                    val selected = metric == option
                    InkCard(
                        inverted = selected,
                        emphasized = selected,
                        onClick = { metric = option },
                        contentPadding = 10.dp,
                        modifier = Modifier.testTag("achievement_metric_${option.name}")
                    ) {
                        Text(
                            text = option.label,
                            style = InkTheme.typography.subtitle.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) colors.paper else colors.ink
                        )
                    }
                }
            }

            Text(
                text = "META (${metric.unitLabel.uppercase()})",
                style = InkTheme.typography.sectionHeader,
                color = colors.inkSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InkIconButton(
                    icon = Icons.Rounded.Remove,
                    contentDescription = "Reducir meta",
                    onClick = {
                        val next = (parsedTarget - 1).coerceAtLeast(1)
                        targetText = next.toString()
                    },
                    modifier = Modifier.testTag("achievement_target_minus")
                )
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(3)
                        targetText = digits
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = inkTextFieldColors(),
                    shape = shapes.control(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("achievement_target_input")
                )
                InkIconButton(
                    icon = Icons.Rounded.Add,
                    contentDescription = "Aumentar meta",
                    onClick = {
                        val next = (parsedTarget + 1).coerceAtMost(365)
                        targetText = next.toString()
                    },
                    modifier = Modifier.testTag("achievement_target_plus")
                )
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción (opcional)") },
                placeholder = { Text(metric.defaultRequirementText(parsedTarget)) },
                maxLines = 2,
                colors = inkTextFieldColors(),
                shape = shapes.control(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("achievement_desc_input")
            )
        }
    }
}

@Composable
fun DeleteHabitConfirmDialog(
    habitTitle: String,
    onDismiss: () -> Unit,
    onArchive: (() -> Unit)? = null,
    onConfirmDelete: () -> Unit
) {
    val colors = InkTheme.colors
    val shapes = InkTheme.shapes

    if (onArchive != null) {
        InkDialog(
            title = "Retirar hábito",
            onDismissRequest = onDismiss
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Puedes archivar «$habitTitle» para quitarlo de Hoy conservando todos tus puntos XP, nivel, rachas y comentarios en el historial.",
                    style = InkTheme.typography.body,
                    color = colors.ink
                )
                Text(
                    text = "Si lo eliminas definitivamente, se borrará también su historial de sesiones.",
                    style = InkTheme.typography.caption,
                    color = colors.inkMuted
                )

                Spacer(modifier = Modifier.height(4.dp))

                InkPrimaryButton(
                    text = "Archivar (conserva XP y racha)",
                    icon = Icons.Rounded.Archive,
                    onClick = onArchive,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("confirm_archive_habit_button")
                )

                InkOutlinedButton(
                    text = "Eliminar y borrar historial",
                    icon = Icons.Rounded.DeleteOutline,
                    onClick = onConfirmDelete,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("confirm_delete_habit_button")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    InkOutlinedButton(
                        text = stringResource(R.string.action_cancel),
                        onClick = onDismiss,
                        modifier = Modifier.testTag("cancel_retire_habit_button")
                    )
                }
            }
        }
    } else {
        InkDialog(
            title = "¿Eliminar definitivamente?",
            onDismissRequest = onDismiss
        ) {
            Text(
                text = "Se eliminará «$habitTitle» junto con su historial de sesiones, XP acumulado y comentarios locales.",
                style = InkTheme.typography.body,
                color = colors.inkSecondary
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                InkOutlinedButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = onDismiss
                )
                Spacer(modifier = Modifier.width(10.dp))
                Row(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(shapes.control())
                        .background(colors.error, shapes.control())
                        .clickable(onClick = onConfirmDelete)
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                        .testTag("confirm_delete_habit_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(R.string.action_delete),
                        style = InkTheme.typography.button,
                        color = colors.paper,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun ArchivedHabitsDialog(
    archivedHabits: List<ExerciseHabitEntity>,
    onRestore: (ExerciseHabitEntity) -> Unit,
    onDeletePermanently: (ExerciseHabitEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = InkTheme.colors

    InkDialog(
        title = stringResource(R.string.archived_habits_title),
        onDismissRequest = onDismiss,
        confirmText = stringResource(R.string.action_close),
        confirmTestTag = "archived_habits_close_button",
        onConfirm = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 400.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Conservan su XP, nivel, rachas y comentarios en tu progreso. Restáuralos cuando quieras volver a entrenarlos.",
                style = InkTheme.typography.caption,
                color = colors.inkMuted
            )

            if (archivedHabits.isEmpty()) {
                InkCard(contentPadding = 14.dp) {
                    Text(
                        text = "No tienes hábitos archivados.",
                        style = InkTheme.typography.subtitle,
                        color = colors.inkMuted
                    )
                }
            } else {
                archivedHabits.forEach { habit ->
                    InkCard(
                        contentPadding = 12.dp,
                        modifier = Modifier.testTag("archived_habit_row_${habit.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    InkBadge(text = habit.categoryName, inverted = false)
                                    habit.archivedAtMillis?.let { ts ->
                                        Text(
                                            text = "Arch. ${DateUtils.formatDisplayShort(DateUtils.formatDateKey(ts))}",
                                            style = InkTheme.typography.caption,
                                            color = colors.inkMuted
                                        )
                                    }
                                }
                                Text(
                                    text = habit.title,
                                    style = InkTheme.typography.subtitle.copy(fontWeight = FontWeight.Bold),
                                    color = colors.ink,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            InkIconButton(
                                icon = Icons.Rounded.Unarchive,
                                contentDescription = stringResource(R.string.action_restore),
                                bordered = true,
                                onClick = { onRestore(habit) },
                                modifier = Modifier.testTag("restore_archived_habit_${habit.id}")
                            )
                            InkIconButton(
                                icon = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.action_delete),
                                bordered = false,
                                onClick = { onDeletePermanently(habit) },
                                modifier = Modifier.testTag("delete_archived_habit_${habit.id}")
                            )
                        }
                    }
                }
            }
        }
    }
}
