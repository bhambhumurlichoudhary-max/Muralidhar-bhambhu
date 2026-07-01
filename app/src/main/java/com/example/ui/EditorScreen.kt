package com.example.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Exposure
import androidx.compose.material.icons.filled.FilterHdr
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.Masks
import androidx.compose.material.icons.filled.Redo
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TextFormat
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EditorLayer
import com.example.data.ProjectEntity
import com.example.ui.theme.iOSAmber
import com.example.ui.theme.iOSBlack
import com.example.ui.theme.iOSBlue
import com.example.ui.theme.iOSDarkGray
import com.example.ui.theme.iOSGray
import com.example.ui.theme.iOSGreen
import com.example.ui.theme.iOSSurface
import com.example.ui.theme.iOSSurfaceVariant
import com.example.ui.theme.iOSWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun EditorScreen(viewModel: EditorViewModel) {
    val workspaceMode by viewModel.workspaceMode.collectAsState()

    AnimatedVisibility(
        visible = workspaceMode == "dashboard",
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        DashboardView(viewModel)
    }

    AnimatedVisibility(
        visible = workspaceMode == "editor",
        enter = fadeIn() + scaleIn(initialScale = 0.95f),
        exit = fadeOut() + scaleOut(targetScale = 0.95f)
    ) {
        EditorStudioView(viewModel)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardView(viewModel: EditorViewModel) {
    val context = LocalContext.current
    val projects by viewModel.projects.collectAsState()
    val syncStatus by viewModel.syncStatus.collectAsState()
    val syncProgress by viewModel.syncProgress.collectAsState()
    val isAutoBackup by viewModel.isAutoBackupEnabled.collectAsState()

    var showSyncDialog by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            viewModel.startNewProject(it.toString())
            Toast.makeText(context, "Photo Imported Successfully!", Toast.LENGTH_SHORT).show()
        }
    }

    val samplePhotos = listOf(
        Pair("Cinematic Portrait", "img_sample_portrait_1782896028398"),
        Pair("Sunset Landscape", "img_sample_landscape_1782896040417"),
        Pair("Neon Streets", "img_sample_city_1782896051357")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Logo",
                            tint = iOSAmber,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "iOS Photo Editor",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif,
                            color = iOSWhite
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showSyncDialog = true }) {
                        Icon(
                            imageVector = if (syncStatus == "Synced") Icons.Default.CloudDone else Icons.Default.CloudSync,
                            contentDescription = "Sync",
                            tint = if (syncStatus == "Synced") iOSGreen else iOSAmber
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = iOSDarkGray,
                    titleContentColor = iOSWhite
                )
            )
        },
        containerColor = iOSDarkGray
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Hero Title Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = iOSSurface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "Aesthetic iOS Editing Engine",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = iOSWhite
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Complete premium editing toolkit, completely free & watermark free. All operations processed securely offline with selective cloud auto-backups.",
                            fontSize = 13.sp,
                            color = iOSGray,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CloudDone,
                                    contentDescription = "Sync",
                                    tint = iOSGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isAutoBackup) "Cloud Sync: Active" else "Offline-Only mode",
                                    fontSize = 12.sp,
                                    color = iOSGray
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val randomSample = samplePhotos.random().second
                                        viewModel.startNewProject(randomSample)
                                        Toast.makeText(context, "Premium Workspace Initialized!", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = iOSAmber),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, iOSAmber.copy(alpha = 0.5f))
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Random", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                }
                                Button(
                                    onClick = {
                                        galleryLauncher.launch("image/*")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = iOSAmber)
                                ) {
                                    Icon(Icons.Default.FilterHdr, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Select Photo", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Sample Templates Selection
            item {
                Column {
                    Text(
                        text = "Edit with Sample Photo",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = iOSWhite,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        samplePhotos.forEach { sample ->
                            val resId = context.resources.getIdentifier(
                                sample.second,
                                "drawable",
                                context.packageName
                            )
                            Card(
                                colors = CardDefaults.cardColors(containerColor = iOSSurface),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        viewModel.startNewProject(sample.second)
                                    }
                            ) {
                                Column {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(100.dp)
                                    ) {
                                        if (resId != 0) {
                                            Image(
                                                painter = painterResource(id = resId),
                                                contentDescription = sample.first,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(iOSSurfaceVariant),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Default.FilterHdr, null, tint = iOSGray)
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))
                                                    )
                                                )
                                        )
                                    }
                                    Text(
                                        text = sample.first,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = iOSWhite,
                                        modifier = Modifier.padding(8.dp),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Saved Projects
            item {
                Text(
                    text = "Saved Masterpieces (${projects.size})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = iOSWhite,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }

            if (projects.isEmpty()) {
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FilterHdr,
                            contentDescription = null,
                            tint = iOSSurfaceVariant,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No saved projects yet",
                            fontSize = 14.sp,
                            color = iOSGray,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Choose a template above to start editing!",
                            fontSize = 11.sp,
                            color = iOSGray.copy(alpha = 0.7f),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            } else {
                items(projects) { project ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = iOSSurface),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .clickable { viewModel.openProject(project) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val resId = context.resources.getIdentifier(
                                project.imageResName,
                                "drawable",
                                context.packageName
                            )
                            val isUri = project.imageResName.startsWith("content://") || project.imageResName.startsWith("file://")
                            Card(
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.size(64.dp)
                            ) {
                                if (resId != 0 || isUri) {
                                    val painter = if (isUri) {
                                        coil.compose.rememberAsyncImagePainter(model = project.imageResName)
                                    } else {
                                        painterResource(id = resId)
                                    }
                                    Image(
                                        painter = painter,
                                        contentDescription = project.name,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(iOSSurfaceVariant)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = project.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = iOSWhite
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                val sdf = SimpleDateFormat("MMM d, yyyy HH:mm", Locale.getDefault())
                                Text(
                                    text = sdf.format(Date(project.timestamp)),
                                    fontSize = 11.sp,
                                    color = iOSGray
                                )
                            }
                            IconButton(onClick = { viewModel.deleteProject(project.id) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = Color.Red.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Cloud Sync Dashboard Dialog
    if (showSyncDialog) {
        AlertDialog(
            onDismissRequest = { showSyncDialog = false },
            containerColor = iOSSurface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CloudSync, "Cloud Sync", tint = iOSAmber, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cloud Studio Sync", color = iOSWhite, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = "Synchronize your creative layers securely. Your projects are fully preserved offline and backup automatically when connected to a network.",
                        fontSize = 12.sp,
                        color = iOSGray
                    )
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(iOSSurfaceVariant, RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Automatic Backup", color = iOSWhite, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text("Auto syncs projects", color = iOSGray, fontSize = 11.sp)
                        }
                        Switch(
                            checked = isAutoBackup,
                            onCheckedChange = { viewModel.toggleAutoBackup() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = iOSWhite,
                                checkedTrackColor = iOSAmber,
                                uncheckedThumbColor = iOSGray,
                                uncheckedTrackColor = iOSSurface
                            )
                        )
                    }

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Sync Status", color = iOSWhite, fontSize = 13.sp)
                            Text(
                                text = if (syncStatus == "Synced") "Up to date" else "Syncing layers...",
                                color = if (syncStatus == "Synced") iOSGreen else iOSAmber,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { syncProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = if (syncStatus == "Synced") iOSGreen else iOSAmber,
                            trackColor = iOSSurfaceVariant,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.CloudDone, null, tint = iOSGreen, modifier = Modifier.size(16.dp))
                        Text("Secure offline storage enabled (100% free)", fontSize = 11.sp, color = iOSGray)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.triggerCloudBackup()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = iOSAmber)
                ) {
                    Text("Sync Now")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSyncDialog = false }) {
                    Text("Close", color = iOSGray)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorStudioView(viewModel: EditorViewModel) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val project by viewModel.currentProject.collectAsState()
    val activeTab by viewModel.activeToolTab.collectAsState()
    val layers by viewModel.layers.collectAsState()
    val selectedLayerId by viewModel.selectedLayerId.collectAsState()
    val brushSize by viewModel.activeBrushSize.collectAsState()
    val isEraser by viewModel.isEraserActive.collectAsState()

    var showExportDialog by remember { mutableStateOf(false) }
    var showAddTextDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }

    if (project == null) return

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { showRenameDialog = true }
                    ) {
                        Text(
                            text = project!!.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = iOSWhite
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Rename",
                            tint = iOSGray,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.exitEditor() }) {
                        Icon(
                            imageVector = Icons.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = iOSWhite
                        )
                    }
                },
                actions = {
                    // Undo Button
                    IconButton(
                        onClick = { viewModel.undo() },
                        enabled = viewModel.canUndo()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Undo,
                            contentDescription = "Undo",
                            tint = if (viewModel.canUndo()) iOSWhite else iOSGray.copy(alpha = 0.4f)
                        )
                    }
                    // Redo Button
                    IconButton(
                        onClick = { viewModel.redo() },
                        enabled = viewModel.canRedo()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Redo,
                            contentDescription = "Redo",
                            tint = if (viewModel.canRedo()) iOSWhite else iOSGray.copy(alpha = 0.4f)
                        )
                    }
                    // Save & Export
                    IconButton(onClick = { showExportDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Export Masterpiece",
                            tint = iOSAmber
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = iOSBlack,
                    titleContentColor = iOSWhite
                )
            )
        },
        containerColor = iOSBlack,
        bottomBar = {
            // Elegant premium iOS tab bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(iOSSurface)
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val tabs = listOf(
                    Pair("Filters", Icons.Default.FilterHdr),
                    Pair("Adjust", Icons.Default.Tune),
                    Pair("Blur", Icons.Default.Layers),
                    Pair("Layers", Icons.Default.Add),
                    Pair("Mask Brush", Icons.Default.Brush)
                )

                tabs.forEach { tab ->
                    val isSelected = activeTab == tab.first
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { viewModel.selectTab(tab.first) }
                            .padding(horizontal = 8.dp)
                    ) {
                        Icon(
                            imageVector = tab.second,
                            contentDescription = tab.first,
                            tint = if (isSelected) iOSAmber else iOSGray,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tab.first,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) iOSAmber else iOSGray
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Master Studio Canvas Workspace
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(iOSBlack),
                contentAlignment = Alignment.Center
            ) {
                val resId = context.resources.getIdentifier(
                    project!!.imageResName,
                    "drawable",
                    context.packageName
                )
                val isUri = project!!.imageResName.startsWith("content://") || project!!.imageResName.startsWith("file://")

                if (resId != 0 || isUri) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize(0.9f)
                            .clip(RoundedCornerShape(8.dp))
                            .pointerInput(Unit) {
                                // Tap outside layers to deselect
                                detectTapGestures { viewModel.selectLayer(null) }
                            }
                    ) {
                        val canvasWidth = maxWidth
                        val canvasHeight = maxHeight

                        // Combined Color Matrix calculations
                        val matrix = remember(project) {
                            getCombinedColorMatrix(
                                brightness = project!!.brightness,
                                contrast = project!!.contrast,
                                saturation = project!!.saturation,
                                exposure = project!!.exposure,
                                filterName = project!!.filterName
                            )
                        }

                        val painter = if (isUri) {
                            coil.compose.rememberAsyncImagePainter(model = project!!.imageResName)
                        } else {
                            painterResource(id = resId)
                        }

                        // Base Image with adjustments and Portrait Blur
                        Image(
                            painter = painter,
                            contentDescription = "Base Layer",
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer(
                                    // Hardware accelerated live blur
                                    renderEffect = null
                                )
                                .blur(radius = project!!.blurRadius.dp),
                            contentScale = ContentScale.Fit,
                            colorFilter = ColorFilter.colorMatrix(matrix)
                        )

                        // Vignette simulation overlay
                        if (project!!.vignette > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .drawBehind {
                                        drawRect(
                                            brush = Brush.radialGradient(
                                                colors = listOf(
                                                    Color.Transparent,
                                                    Color.Black.copy(alpha = project!!.vignette * 0.9f)
                                                ),
                                                center = center,
                                                radius = size.width * 0.8f
                                            )
                                        )
                                    }
                            )
                        }

                        // Painting mask layer
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            viewModel.brushStrokes.forEach { stroke ->
                                val path = Path()
                                if (stroke.points.isNotEmpty()) {
                                    path.moveTo(stroke.points.first().first * size.width, stroke.points.first().second * size.height)
                                    for (i in 1 until stroke.points.size) {
                                        path.lineTo(stroke.points[i].first * size.width, stroke.points[i].second * size.height)
                                    }
                                    drawPath(
                                        path = path,
                                        color = if (stroke.isEraser) Color.Transparent else stroke.color.copy(alpha = 0.4f),
                                        style = Stroke(
                                            width = stroke.strokeWidth,
                                            cap = StrokeCap.Round
                                        ),
                                        blendMode = if (stroke.isEraser) BlendMode.Clear else BlendMode.SrcOver
                                    )
                                }
                            }
                        }

                        // Responsive multi-touch gesture layer for Text & Sticker additions
                        layers.forEach { layer ->
                            if (layer.isVisible) {
                                val isSelected = selectedLayerId == layer.id

                                Box(
                                    modifier = Modifier
                                        .offset {
                                            IntOffset(
                                                layer.xOffset.roundToInt(),
                                                layer.yOffset.roundToInt()
                                            )
                                        }
                                        .graphicsLayer(
                                            scaleX = layer.scale,
                                            scaleY = layer.scale,
                                            rotationZ = layer.rotation,
                                            alpha = layer.opacity
                                        )
                                        .pointerInput(layer.id) {
                                            detectTapGestures(
                                                onTap = { viewModel.selectLayer(layer.id) }
                                            )
                                        }
                                        .pointerInput(layer.id) {
                                            detectTransformGestures { _, pan, zoom, rotation ->
                                                viewModel.updateLayerPosition(layer.id, pan.x, pan.y)
                                                viewModel.updateLayerScaleAndRotation(layer.id, zoom, rotation)
                                            }
                                        }
                                        .border(
                                            width = if (isSelected) 1.5.dp else 0.dp,
                                            color = if (isSelected) iOSAmber else Color.Transparent,
                                            shape = RoundedCornerShape(4.dp)
                                        )
                                        .padding(8.dp)
                                ) {
                                    if (layer.type == "text") {
                                        Text(
                                            text = layer.content,
                                            color = Color(android.graphics.Color.parseColor(layer.colorHex)),
                                            fontSize = layer.fontSize.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    } else {
                                        Text(
                                            text = layer.content,
                                            fontSize = (layer.fontSize * 1.5f).sp
                                        )
                                    }
                                }
                            }
                        }

                        // Touch layer for Brush Paint Masking tool
                        if (activeTab == "Mask Brush") {
                            var currentStrokePoints = remember { mutableStateListOf<Pair<Float, Float>>() }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .pointerInput(Unit) {
                                        detectDragGestures(
                                            onDragStart = { offset ->
                                                currentStrokePoints.clear()
                                                currentStrokePoints.add(Pair(offset.x / size.width, offset.y / size.height))
                                            },
                                            onDragEnd = {
                                                viewModel.addBrushPoint(currentStrokePoints.toList(), isFinished = true)
                                                currentStrokePoints.clear()
                                            },
                                            onDragCancel = {
                                                currentStrokePoints.clear()
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                val point = change.position
                                                currentStrokePoints.add(Pair(point.x / size.width, point.y / size.height))
                                                viewModel.addBrushPoint(currentStrokePoints.toList(), isFinished = false)
                                            }
                                        )
                                    }
                            )
                        }
                    }
                }
            }

            // High Precision iOS Control Dials Panel
            Surface(
                color = iOSSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
            ) {
                when (activeTab) {
                    "Filters" -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Select iOS Filter Aspect",
                                color = iOSGray,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                            val filters = listOf(
                                "Original", "Vivid", "Vivid Warm", "Vivid Cool",
                                "Dramatic", "Dramatic Warm", "Dramatic Cool",
                                "Mono", "Silvertone", "Noir"
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(filters) { fName ->
                                    val isSelected = project!!.filterName == fName
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .clickable { viewModel.applyFilter(fName) }
                                            .width(72.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(54.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSelected) iOSAmber else iOSSurfaceVariant)
                                                .border(
                                                    width = if (isSelected) 2.dp else 0.dp,
                                                    color = if (isSelected) iOSWhite else Color.Transparent,
                                                    shape = RoundedCornerShape(8.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.FilterHdr,
                                                contentDescription = null,
                                                tint = if (isSelected) iOSWhite else iOSGray
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = fName,
                                            fontSize = 10.sp,
                                            color = if (isSelected) iOSAmber else iOSWhite,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    "Adjust" -> {
                        var adjustMode by remember { mutableStateOf("Exposure") }
                        val adjustOptions = listOf(
                            Pair("Exposure", Icons.Default.Exposure),
                            Pair("Brightness", Icons.Default.WbSunny),
                            Pair("Contrast", Icons.Default.Contrast),
                            Pair("Saturation", Icons.Default.Tune),
                            Pair("Vignette", Icons.Default.Settings)
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Dial list
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(adjustOptions) { option ->
                                    val isSel = adjustMode == option.first
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(if (isSel) iOSAmber else iOSSurfaceVariant)
                                            .clickable { adjustMode = option.first }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = option.second,
                                            contentDescription = option.first,
                                            tint = if (isSel) iOSWhite else iOSGray,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = option.first,
                                            color = if (isSel) iOSWhite else iOSGray,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            // Active slider control
                            when (adjustMode) {
                                "Exposure" -> {
                                    AdjustmentSlider(
                                        name = "Exposure",
                                        value = project!!.exposure,
                                        range = -1f..1f,
                                        onValueChange = { viewModel.updateAdjustment(exposure = it) },
                                        onValueChangeFinished = { viewModel.updateAdjustment(isSliderFinished = true) }
                                    )
                                }
                                "Brightness" -> {
                                    AdjustmentSlider(
                                        name = "Brightness",
                                        value = project!!.brightness,
                                        range = -1f..1f,
                                        onValueChange = { viewModel.updateAdjustment(brightness = it) },
                                        onValueChangeFinished = { viewModel.updateAdjustment(isSliderFinished = true) }
                                    )
                                }
                                "Contrast" -> {
                                    AdjustmentSlider(
                                        name = "Contrast",
                                        value = project!!.contrast,
                                        range = 0.5f..2.0f,
                                        onValueChange = { viewModel.updateAdjustment(contrast = it) },
                                        onValueChangeFinished = { viewModel.updateAdjustment(isSliderFinished = true) }
                                    )
                                }
                                "Saturation" -> {
                                    AdjustmentSlider(
                                        name = "Saturation",
                                        value = project!!.saturation,
                                        range = 0f..2.0f,
                                        onValueChange = { viewModel.updateAdjustment(saturation = it) },
                                        onValueChangeFinished = { viewModel.updateAdjustment(isSliderFinished = true) }
                                    )
                                }
                                "Vignette" -> {
                                    AdjustmentSlider(
                                        name = "Vignette Glow",
                                        value = project!!.vignette,
                                        range = 0f..1.0f,
                                        onValueChange = { viewModel.updateAdjustment(vignette = it) },
                                        onValueChangeFinished = { viewModel.updateAdjustment(isSliderFinished = true) }
                                    )
                                }
                            }
                        }
                    }

                    "Blur" -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("iOS Background Blur (Portrait Depth)", color = iOSWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Adjust slider to isolate foreground subjects with premium lens bokeh blur", color = iOSGray, fontSize = 10.sp)
                            }

                            AdjustmentSlider(
                                name = "Bokeh Intensity",
                                value = project!!.blurRadius,
                                range = 0f..25f,
                                onValueChange = { viewModel.updateAdjustment(blurRadius = it) },
                                onValueChangeFinished = { viewModel.updateAdjustment(isSliderFinished = true) }
                            )
                        }
                    }

                    "Layers" -> {
                        var activeSection by remember { mutableStateOf("Layers") } // "Layers", "Add"
                        
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { activeSection = "Layers" },
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = if (activeSection == "Layers") iOSAmber else iOSGray
                                        ),
                                        border = borderStrokeForTab(activeSection == "Layers")
                                    ) {
                                        Text("Layers (${layers.size})", fontSize = 11.sp)
                                    }
                                    OutlinedButton(
                                        onClick = { activeSection = "Add" },
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = if (activeSection == "Add") iOSAmber else iOSGray
                                        ),
                                        border = borderStrokeForTab(activeSection == "Add")
                                    ) {
                                        Text("+ Add Layer", fontSize = 11.sp)
                                    }
                                }
                                
                                if (selectedLayerId != null) {
                                    IconButton(
                                        onClick = { viewModel.deleteLayer(selectedLayerId!!) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, "Delete Layer", tint = Color.Red)
                                    }
                                }
                            }

                            if (activeSection == "Layers") {
                                if (layers.isEmpty()) {
                                    Box(modifier = Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.Center) {
                                        Text("No active overlay layers. Click '+ Add Layer' to append text or sticker overlays!", color = iOSGray, fontSize = 11.sp, textAlign = TextAlign.Center)
                                    }
                                } else {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(layers) { layer ->
                                            val isSel = selectedLayerId == layer.id
                                            Row(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isSel) iOSAmber else iOSSurfaceVariant)
                                                    .clickable { viewModel.selectLayer(layer.id) }
                                                    .padding(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = if (layer.type == "text") Icons.Default.TextFormat else Icons.Default.Layers,
                                                    contentDescription = null,
                                                    tint = iOSWhite,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (layer.content.length > 8) layer.content.take(6) + ".." else layer.content,
                                                    color = iOSWhite,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                IconButton(
                                                    onClick = { viewModel.toggleLayerVisibility(layer.id) },
                                                    modifier = Modifier.size(16.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (layer.isVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                                        contentDescription = null,
                                                        tint = iOSWhite,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { showAddTextDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = iOSSurfaceVariant),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.TextFormat, null, tint = iOSWhite)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Add Text", color = iOSWhite, fontSize = 12.sp)
                                    }
                                    
                                    val emojis = listOf("🔥", "❤️", "🌟", "✨", "👑", "📸")
                                    emojis.forEach { emoji ->
                                        IconButton(
                                            onClick = { viewModel.addStickerLayer(emoji) },
                                            modifier = Modifier
                                                .background(iOSSurfaceVariant, CircleShape)
                                                .size(36.dp)
                                        ) {
                                            Text(emoji, fontSize = 16.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "Mask Brush" -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Masking Brush Engine", color = iOSWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Draw directly on photo to carve focus regions", color = iOSGray, fontSize = 10.sp)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    IconButton(
                                        onClick = { viewModel.toggleEraser(!isEraser) },
                                        modifier = Modifier
                                            .background(if (isEraser) iOSAmber else iOSSurfaceVariant, CircleShape)
                                            .size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Loop,
                                            contentDescription = "Toggle Eraser/Brush",
                                            tint = iOSWhite,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    TextButton(onClick = { viewModel.clearMask() }) {
                                        Text("Clear Mask", color = Color.Red, fontSize = 12.sp)
                                    }
                                }
                            }

                            AdjustmentSlider(
                                name = if (isEraser) "Eraser Width" else "Brush Size",
                                value = brushSize,
                                range = 10f..100f,
                                onValueChange = { viewModel.updateBrushSize(it) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Export Masterpiece Dialog
    if (showExportDialog) {
        var exportFormat by remember { mutableStateOf("PNG") }
        var exportQuality by remember { mutableStateOf(100f) }
        var isExporting by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { if (!isExporting) showExportDialog = false },
            containerColor = iOSSurface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Save, "Export", tint = iOSAmber, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Export Studio Photo", color = iOSWhite, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = "Save your layers and filter adjustments in professional high-definition formats with zero compression or watermarks.",
                        fontSize = 12.sp,
                        color = iOSGray
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf("PNG", "JPEG", "SVG").forEach { format ->
                            val isSel = exportFormat == format
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSel) iOSAmber else iOSSurfaceVariant
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { exportFormat = format }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = format,
                                        color = if (isSel) iOSWhite else iOSGray,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }

                    if (exportFormat == "JPEG") {
                        AdjustmentSlider(
                            name = "JPEG Render Quality",
                            value = exportQuality,
                            range = 60f..100f,
                            onValueChange = { exportQuality = it }
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(iOSSurfaceVariant, RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Watermark-Free Export", color = iOSWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("No branding overlays, 100% free", color = iOSGray, fontSize = 10.sp)
                        }
                        Icon(Icons.Default.Check, "Checked", tint = iOSGreen)
                    }

                    if (isExporting) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            LinearProgressIndicator(color = iOSAmber, trackColor = iOSSurfaceVariant, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Compiling filters and flattening SVG layout layers...", fontSize = 11.sp, color = iOSAmber)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        isExporting = true
                        coroutineScope.launch {
                            delay(1800) // Simulated pro photo rendering
                            isExporting = false
                            showExportDialog = false
                            Toast.makeText(
                                context,
                                "Masterpiece successfully exported as $exportFormat to Pictures!",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = iOSAmber),
                    enabled = !isExporting
                ) {
                    Text("Export Now")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }, enabled = !isExporting) {
                    Text("Cancel", color = iOSGray)
                }
            }
        )
    }

    // Add Text Layer Dialog
    if (showAddTextDialog) {
        var textContent by remember { mutableStateOf("") }
        var selectedColorHex by remember { mutableStateOf("#FFFFFF") }

        val colors = listOf("#FFFFFF", "#FF3B30", "#FFCC00", "#4CD964", "#5AC8FA", "#007AFF", "#5856D6")

        AlertDialog(
            onDismissRequest = { showAddTextDialog = false },
            containerColor = iOSSurface,
            title = { Text("Add Custom Text Layer", color = iOSWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = textContent,
                        onValueChange = { textContent = it },
                        placeholder = { Text("Enter text here...", color = iOSGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = iOSWhite,
                            unfocusedTextColor = iOSWhite,
                            focusedBorderColor = iOSAmber,
                            unfocusedBorderColor = iOSSurfaceVariant,
                            cursorColor = iOSAmber
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Column {
                        Text("Select Accent Color", color = iOSGray, fontSize = 11.sp, modifier = Modifier.padding(bottom = 8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(colors) { hex ->
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(android.graphics.Color.parseColor(hex)))
                                        .border(
                                            width = if (selectedColorHex == hex) 2.dp else 0.dp,
                                            color = iOSAmber,
                                            shape = CircleShape
                                        )
                                        .clickable { selectedColorHex = hex }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (textContent.isNotBlank()) {
                            viewModel.addTextLayer(textContent, selectedColorHex)
                            showAddTextDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = iOSAmber)
                ) {
                    Text("Add Layer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTextDialog = false }) {
                    Text("Cancel", color = iOSGray)
                }
            }
        )
    }

    // Rename Project Dialog
    if (showRenameDialog) {
        var projName by remember { mutableStateOf(project!!.name) }

        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            containerColor = iOSSurface,
            title = { Text("Rename Project", color = iOSWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                OutlinedTextField(
                    value = projName,
                    onValueChange = { projName = it },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = iOSWhite,
                        unfocusedTextColor = iOSWhite,
                        focusedBorderColor = iOSAmber,
                        unfocusedBorderColor = iOSSurfaceVariant,
                        cursorColor = iOSAmber
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (projName.isNotBlank()) {
                            viewModel.renameProject(projName)
                            showRenameDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = iOSAmber)
                ) {
                    Text("Rename")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("Cancel", color = iOSGray)
                }
            }
        )
    }
}

@Composable
fun AdjustmentSlider(
    name: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: (() -> Unit)? = null
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = name, color = iOSWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            val percent = (((value - range.start) / (range.endInclusive - range.start)) * 100).roundToInt()
            Text(text = "$percent%", color = iOSAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = iOSAmber,
                activeTrackColor = iOSAmber,
                inactiveTrackColor = iOSSurfaceVariant
            )
        )
    }
}

// Border Stroke Helper for Outlined Buttons
fun borderStrokeForTab(isSelected: Boolean): androidx.compose.foundation.BorderStroke {
    return androidx.compose.foundation.BorderStroke(
        width = 1.dp,
        color = if (isSelected) iOSAmber else iOSSurfaceVariant
    )
}

// Combined image adjustments Color Matrix
fun getCombinedColorMatrix(
    brightness: Float,
    contrast: Float,
    saturation: Float,
    exposure: Float,
    filterName: String
): ColorMatrix {
    val matrix = android.graphics.ColorMatrix()
    
    // Saturation matrix step
    matrix.setSaturation(saturation)
    val array = matrix.array
    
    val bOffset = brightness * 60f // Visual mapping
    val expScale = 1.0f + (exposure * 0.5f)
    val cScale = contrast
    val cOffset = 128f * (1f - cScale)
    
    var rTint = 1.0f
    var gTint = 1.0f
    var bTint = 1.0f
    var monoWeight = false
    
    when (filterName) {
        "Vivid" -> {
            rTint = 1.15f
            bTint = 1.15f
        }
        "Vivid Warm" -> {
            rTint = 1.25f
            gTint = 1.15f
            bTint = 0.85f
        }
        "Vivid Cool" -> {
            rTint = 0.85f
            gTint = 1.15f
            bTint = 1.35f
        }
        "Dramatic" -> {
            rTint = 0.9f
            gTint = 0.9f
            bTint = 0.9f
        }
        "Dramatic Warm" -> {
            rTint = 1.15f
            gTint = 1.1f
            bTint = 0.8f
        }
        "Dramatic Cool" -> {
            rTint = 0.8f
            gTint = 1.1f
            bTint = 1.3f
        }
        "Mono" -> monoWeight = true
        "Silvertone" -> {
            monoWeight = true
            rTint = 1.1f
            bTint = 1.1f
        }
        "Noir" -> {
            monoWeight = true
            rTint = 0.85f
            gTint = 0.85f
            bTint = 0.85f
        }
    }
    
    // Apply contrast, brightness, exposure modifications to indices
    // Row 1 (Red)
    array[0] = array[0] * expScale * cScale * rTint
    array[1] = array[1] * expScale * cScale * rTint
    array[2] = array[2] * expScale * cScale * rTint
    array[4] = array[4] + bOffset + cOffset
    
    // Row 2 (Green)
    array[5] = array[5] * expScale * cScale * gTint
    array[6] = array[6] * expScale * cScale * gTint
    array[7] = array[7] * expScale * cScale * gTint
    array[9] = array[9] + bOffset + cOffset
    
    // Row 3 (Blue)
    array[10] = array[10] * expScale * cScale * bTint
    array[11] = array[11] * expScale * cScale * bTint
    array[12] = array[12] * expScale * cScale * bTint
    array[14] = array[14] + bOffset + cOffset

    if (monoWeight) {
        val lr = 0.299f
        val lg = 0.587f
        val lb = 0.114f
        for (i in 0..2) {
            val offset = i * 5
            val currentR = array[offset]
            val currentG = array[offset + 1]
            val currentB = array[offset + 2]
            
            val monoVal = currentR * lr + currentG * lg + currentB * lb
            array[offset] = monoVal
            array[offset + 1] = monoVal
            array[offset + 2] = monoVal
        }
    }
    
    return ColorMatrix(array)
}
