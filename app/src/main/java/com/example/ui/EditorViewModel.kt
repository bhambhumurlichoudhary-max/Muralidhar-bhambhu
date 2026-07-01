package com.example.ui

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.EditorLayer
import com.example.data.ProjectEntity
import com.example.data.ProjectRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

// Representation of a user-painted brush stroke for masking
data class BrushStroke(
    val points: List<Pair<Float, Float>>,
    val color: Color = Color.Red,
    val strokeWidth: Float = 30f,
    val isEraser: Boolean = false
)

class EditorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ProjectRepository
    val projects: StateFlow<List<ProjectEntity>>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ProjectRepository(database.projectDao())
        projects = repository.allProjects.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    // Active project state
    private val _currentProject = MutableStateFlow<ProjectEntity?>(null)
    val currentProject: StateFlow<ProjectEntity?> = _currentProject.asStateFlow()

    // Screen navigation / Workspace mode
    // "dashboard" -> Main home screen with project manager & samples
    // "editor" -> High-end iOS workspace
    private val _workspaceMode = MutableStateFlow("dashboard")
    val workspaceMode: StateFlow<String> = _workspaceMode.asStateFlow()

    // Undo & Redo stacks
    private val undoStack = mutableListOf<ProjectEntity>()
    private val redoStack = mutableListOf<ProjectEntity>()

    // Current selected sub-tool tab: "Filters", "Adjust", "Blur", "Layers", "Mask", "Export"
    private val _activeToolTab = MutableStateFlow("Filters")
    val activeToolTab: StateFlow<String> = _activeToolTab.asStateFlow()

    // Active layer list (parsed dynamically)
    private val _layers = MutableStateFlow<List<EditorLayer>>(emptyList())
    val layers: StateFlow<List<EditorLayer>> = _layers.asStateFlow()

    private val _selectedLayerId = MutableStateFlow<String?>(null)
    val selectedLayerId: StateFlow<String?> = _selectedLayerId.asStateFlow()

    // Painting / Masking layer strokes
    val brushStrokes = mutableStateListOf<BrushStroke>()
    private val _activeBrushSize = MutableStateFlow(30f)
    val activeBrushSize: StateFlow<Float> = _activeBrushSize.asStateFlow()
    
    private val _isEraserActive = MutableStateFlow(false)
    val isEraserActive: StateFlow<Boolean> = _isEraserActive.asStateFlow()

    // Cloud backup / sync state simulator
    private val _syncStatus = MutableStateFlow("Synced") // "Synced", "Syncing", "Pending"
    val syncStatus: StateFlow<String> = _syncStatus.asStateFlow()

    private val _syncProgress = MutableStateFlow(1f)
    val syncProgress: StateFlow<Float> = _syncProgress.asStateFlow()

    // Auto-backup toggle
    private val _isAutoBackupEnabled = MutableStateFlow(true)
    val isAutoBackupEnabled: StateFlow<Boolean> = _isAutoBackupEnabled.asStateFlow()

    // Load project or create from template
    fun openProject(project: ProjectEntity) {
        _currentProject.value = project
        _layers.value = deserializeLayers(project.layersJson)
        _selectedLayerId.value = null
        brushStrokes.clear()
        undoStack.clear()
        redoStack.clear()
        _workspaceMode.value = "editor"
        _activeToolTab.value = "Filters"
    }

    fun startNewProject(imageResName: String) {
        val newProj = ProjectEntity(
            name = "Project " + (System.currentTimeMillis() % 1000),
            imageResName = imageResName
        )
        viewModelScope.launch {
            val id = repository.insertProject(newProj)
            val savedProj = newProj.copy(id = id.toInt())
            openProject(savedProj)
        }
    }

    fun deleteProject(id: Int) {
        viewModelScope.launch {
            repository.deleteProjectById(id)
            if (_currentProject.value?.id == id) {
                _workspaceMode.value = "dashboard"
                _currentProject.value = null
            }
        }
    }

    fun exitEditor() {
        _workspaceMode.value = "dashboard"
        _currentProject.value = null
        brushStrokes.clear()
    }

    // Save project state to local database & push to history
    private fun commitStateChange(newState: ProjectEntity, isUserAction: Boolean = true) {
        val current = _currentProject.value ?: return
        
        if (isUserAction) {
            // Save past state to undo stack
            undoStack.add(current.copy())
            redoStack.clear()
        }

        _currentProject.value = newState
        _layers.value = deserializeLayers(newState.layersJson)

        // Save to Database
        viewModelScope.launch {
            repository.insertProject(newState)
        }

        // Trigger simulated Cloud Sync if auto-backup is on
        if (_isAutoBackupEnabled.value) {
            triggerCloudBackup()
        } else {
            _syncStatus.value = "Pending"
        }
    }

    // Cloud backup simulation
    fun triggerCloudBackup() {
        viewModelScope.launch {
            _syncStatus.value = "Syncing"
            _syncProgress.value = 0f
            while (_syncProgress.value < 1f) {
                delay(150)
                _syncProgress.value += 0.1f
            }
            _syncStatus.value = "Synced"
            _syncProgress.value = 1f
        }
    }

    fun toggleAutoBackup() {
        _isAutoBackupEnabled.value = !_isAutoBackupEnabled.value
        if (_isAutoBackupEnabled.value) {
            triggerCloudBackup()
        }
    }

    // Undo & Redo implementations
    fun undo() {
        if (undoStack.isNotEmpty()) {
            val current = _currentProject.value ?: return
            redoStack.add(current)
            
            val previousState = undoStack.removeAt(undoStack.lastIndex)
            _currentProject.value = previousState
            _layers.value = deserializeLayers(previousState.layersJson)
            
            viewModelScope.launch {
                repository.insertProject(previousState)
            }
        }
    }

    fun redo() {
        if (redoStack.isNotEmpty()) {
            val current = _currentProject.value ?: return
            undoStack.add(current)
            
            val nextState = redoStack.removeAt(redoStack.lastIndex)
            _currentProject.value = nextState
            _layers.value = deserializeLayers(nextState.layersJson)
            
            viewModelScope.launch {
                repository.insertProject(nextState)
            }
        }
    }

    fun canUndo(): Boolean = undoStack.isNotEmpty()
    fun canRedo(): Boolean = redoStack.isNotEmpty()

    // Adjustment sliders modifiers (real-time sliders)
    fun updateAdjustment(
        brightness: Float? = null,
        contrast: Float? = null,
        saturation: Float? = null,
        exposure: Float? = null,
        highlights: Float? = null,
        shadows: Float? = null,
        vignette: Float? = null,
        blurRadius: Float? = null,
        sharpness: Float? = null,
        isSliderFinished: Boolean = false // Only push undo history when user releases slider
    ) {
        val current = _currentProject.value ?: return
        val updated = current.copy(
            brightness = brightness ?: current.brightness,
            contrast = contrast ?: current.contrast,
            saturation = saturation ?: current.saturation,
            exposure = exposure ?: current.exposure,
            highlights = highlights ?: current.highlights,
            shadows = shadows ?: current.shadows,
            vignette = vignette ?: current.vignette,
            blurRadius = blurRadius ?: current.blurRadius,
            sharpness = sharpness ?: current.sharpness,
            timestamp = System.currentTimeMillis()
        )
        if (isSliderFinished) {
            commitStateChange(updated)
        } else {
            // Live-update only current UI state without saving to DB/undo stack
            _currentProject.value = updated
        }
    }

    // Update Filter Choice
    fun applyFilter(filterName: String) {
        val current = _currentProject.value ?: return
        val updated = current.copy(
            filterName = filterName,
            timestamp = System.currentTimeMillis()
        )
        commitStateChange(updated)
    }

    // TAB Navigation
    fun selectTab(tab: String) {
        _activeToolTab.value = tab
    }

    // Layers & Masking tools
    fun addTextLayer(text: String, colorHex: String = "#FFFFFF") {
        val current = _currentProject.value ?: return
        val currentLayers = _layers.value.toMutableList()
        val newLayer = EditorLayer(
            id = UUID.randomUUID().toString(),
            type = "text",
            content = text,
            colorHex = colorHex,
            xOffset = 0f,
            yOffset = -150f, // Center offset
            scale = 1.2f
        )
        currentLayers.add(newLayer)
        val updated = current.copy(
            layersJson = serializeLayers(currentLayers),
            timestamp = System.currentTimeMillis()
        )
        commitStateChange(updated)
        _selectedLayerId.value = newLayer.id
    }

    fun addStickerLayer(sticker: String) {
        val current = _currentProject.value ?: return
        val currentLayers = _layers.value.toMutableList()
        val newLayer = EditorLayer(
            id = UUID.randomUUID().toString(),
            type = "sticker",
            content = sticker,
            xOffset = 0f,
            yOffset = -50f,
            scale = 1.5f
        )
        currentLayers.add(newLayer)
        val updated = current.copy(
            layersJson = serializeLayers(currentLayers),
            timestamp = System.currentTimeMillis()
        )
        commitStateChange(updated)
        _selectedLayerId.value = newLayer.id
    }

    fun updateLayerPosition(layerId: String, x: Float, y: Float) {
        val current = _currentProject.value ?: return
        val currentLayers = _layers.value.map {
            if (it.id == layerId) {
                it.copy(xOffset = it.xOffset + x, yOffset = it.yOffset + y)
            } else it
        }
        _layers.value = currentLayers
        // Live update project string
        _currentProject.value = current.copy(layersJson = serializeLayers(currentLayers))
    }

    fun updateLayerScaleAndRotation(layerId: String, deltaScale: Float, deltaRotation: Float) {
        val current = _currentProject.value ?: return
        val currentLayers = _layers.value.map {
            if (it.id == layerId) {
                it.copy(
                    scale = (it.scale * deltaScale).coerceIn(0.2f, 5f),
                    rotation = (it.rotation + deltaRotation) % 360f
                )
            } else it
        }
        _layers.value = currentLayers
        _currentProject.value = current.copy(layersJson = serializeLayers(currentLayers))
    }

    fun finishLayerGesture() {
        val current = _currentProject.value ?: return
        // Commit gesture to history when gesture completes
        commitStateChange(current, isUserAction = true)
    }

    fun selectLayer(layerId: String?) {
        _selectedLayerId.value = layerId
    }

    fun deleteLayer(layerId: String) {
        val current = _currentProject.value ?: return
        val currentLayers = _layers.value.filter { it.id != layerId }
        val updated = current.copy(
            layersJson = serializeLayers(currentLayers),
            timestamp = System.currentTimeMillis()
        )
        commitStateChange(updated)
        if (_selectedLayerId.value == layerId) {
            _selectedLayerId.value = null
        }
    }

    fun toggleLayerVisibility(layerId: String) {
        val current = _currentProject.value ?: return
        val currentLayers = _layers.value.map {
            if (it.id == layerId) it.copy(isVisible = !it.isVisible) else it
        }
        val updated = current.copy(
            layersJson = serializeLayers(currentLayers),
            timestamp = System.currentTimeMillis()
        )
        commitStateChange(updated)
    }

    // Masking strokes management
    fun addBrushPoint(points: List<Pair<Float, Float>>, isFinished: Boolean = false) {
        if (points.isEmpty()) return
        val stroke = BrushStroke(
            points = points,
            strokeWidth = _activeBrushSize.value,
            color = if (_isEraserActive.value) Color.Black else Color.Red,
            isEraser = _isEraserActive.value
        )
        if (isFinished) {
            brushStrokes.add(stroke)
        }
    }

    fun clearMask() {
        brushStrokes.clear()
    }

    fun updateBrushSize(size: Float) {
        _activeBrushSize.value = size
    }

    fun toggleEraser(active: Boolean) {
        _isEraserActive.value = active
    }

    // Project Name Editing
    fun renameProject(newName: String) {
        val current = _currentProject.value ?: return
        if (newName.isNotBlank()) {
            val updated = current.copy(name = newName)
            commitStateChange(updated, isUserAction = false)
        }
    }

    // Serializers (Manual helper functions inside file)
    private fun serializeLayers(layers: List<EditorLayer>): String {
        val builder = StringBuilder()
        builder.append("[")
        layers.forEachIndexed { index, layer ->
            builder.append("{")
            builder.append("\"id\":\"${layer.id}\",")
            builder.append("\"type\":\"${layer.type}\",")
            builder.append("\"content\":\"${layer.content.replace("\"", "\\\"")}\",")
            builder.append("\"colorHex\":\"${layer.colorHex}\",")
            builder.append("\"fontSize\":${layer.fontSize},")
            builder.append("\"xOffset\":${layer.xOffset},")
            builder.append("\"yOffset\":${layer.yOffset},")
            builder.append("\"scale\":${layer.scale},")
            builder.append("\"rotation\":${layer.rotation},")
            builder.append("\"opacity\":${layer.opacity},")
            builder.append("\"isVisible\":${layer.isVisible}")
            builder.append("}")
            if (index < layers.lastIndex) {
                builder.append(",")
            }
        }
        builder.append("]")
        return builder.toString()
    }

    private fun deserializeLayers(json: String): List<EditorLayer> {
        val list = mutableListOf<EditorLayer>()
        try {
            if (json == "[]" || json.isBlank()) return emptyList()
            // Clean outer brackets
            val contentOnly = json.trim().removePrefix("[").removeSuffix("]")
            if (contentOnly.isBlank()) return emptyList()
            
            // Split entries correctly by matching "}," followed by "{"
            val items = contentOnly.split("},{")
            for (item in items) {
                var cleaned = item
                if (!cleaned.startsWith("{")) cleaned = "{$cleaned"
                if (!cleaned.endsWith("}")) cleaned = "$cleaned}"
                
                // Extremely simple robust key extractor
                val id = extractKey(cleaned, "id")
                val type = extractKey(cleaned, "type")
                val content = extractKey(cleaned, "content")
                val colorHex = extractKey(cleaned, "colorHex")
                val fontSize = extractFloatKey(cleaned, "fontSize") ?: 24f
                val xOffset = extractFloatKey(cleaned, "xOffset") ?: 0f
                val yOffset = extractFloatKey(cleaned, "yOffset") ?: 0f
                val scale = extractFloatKey(cleaned, "scale") ?: 1f
                val rotation = extractFloatKey(cleaned, "rotation") ?: 0f
                val opacity = extractFloatKey(cleaned, "opacity") ?: 1f
                val isVisible = extractBoolKey(cleaned, "isVisible") ?: true

                list.add(
                    EditorLayer(
                        id = id,
                        type = type,
                        content = content,
                        colorHex = colorHex,
                        fontSize = fontSize,
                        xOffset = xOffset,
                        yOffset = yOffset,
                        scale = scale,
                        rotation = rotation,
                        opacity = opacity,
                        isVisible = isVisible
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    private fun extractKey(json: String, key: String): String {
        val keyToken = "\"$key\":\""
        val idx = json.indexOf(keyToken)
        if (idx == -1) return ""
        val start = idx + keyToken.length
        val end = json.indexOf("\"", start)
        if (end == -1) return ""
        return json.substring(start, end).replace("\\\"", "\"")
    }

    private fun extractFloatKey(json: String, key: String): Float? {
        val keyToken = "\"$key\":"
        val idx = json.indexOf(keyToken)
        if (idx == -1) return null
        val start = idx + keyToken.length
        var end = json.indexOf(",", start)
        if (end == -1 || end < start) {
            end = json.indexOf("}", start)
        }
        if (end == -1 || end < start) return null
        return json.substring(start, end).trim().toFloatOrNull()
    }

    private fun extractBoolKey(json: String, key: String): Boolean? {
        val keyToken = "\"$key\":"
        val idx = json.indexOf(keyToken)
        if (idx == -1) return null
        val start = idx + keyToken.length
        var end = json.indexOf(",", start)
        if (end == -1 || end < start) {
            end = json.indexOf("}", start)
        }
        if (end == -1 || end < start) return null
        return json.substring(start, end).trim().toBoolean()
    }
}
