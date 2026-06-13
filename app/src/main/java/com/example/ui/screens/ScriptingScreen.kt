package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusable
import androidx.compose.ui.input.key.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import android.content.Context
import kotlinx.coroutines.launch
import com.example.data.Converters
import com.example.data.PythonScriptBlock
import com.example.ui.NexusViewModel
import java.util.UUID
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScriptingScreen(
    viewModel: NexusViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val activeProfile by viewModel.activeProfile.collectAsState()
    
    var nodes by remember { mutableStateOf(listOf<PythonNodeState>()) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var drawingLineFrom by remember { mutableStateOf<String?>(null) }
    var drawingLineCurrent by remember { mutableStateOf<Offset?>(null) }
    
    var showGeneratedCode by remember { mutableStateOf(false) }
    var generatedCode by remember { mutableStateOf("") }
    var executionOutput by remember { mutableStateOf("") }
    
    val saveScriptLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/x-python")
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.openOutputStream(it)?.use { out ->
                    out.write(generatedCode.toByteArray())
                }
                coroutineScope.launch { snackbarHostState.showSnackbar("Script downloaded successfully") }
            } catch (e: Exception) {
                coroutineScope.launch { snackbarHostState.showSnackbar("Failed to download script") }
            }
        }
    }
    
    var history by remember { mutableStateOf(listOf<List<PythonNodeState>>()) }
    var historyIndex by remember { mutableStateOf(-1) }
    
    var executionEnv by remember { mutableStateOf("Mock Sandbox") }
    var envDropdownExpanded by remember { mutableStateOf(false) }
    
    fun pushHistory(newState: List<PythonNodeState>) {
        val newHistory = history.take(historyIndex + 1) + listOf(newState)
        history = newHistory
        historyIndex = newHistory.size - 1
    }
    
    LaunchedEffect(activeProfile?.customScripts) {
        val scriptsStr = activeProfile?.customScripts ?: "[]"
        try {
            val decoded = Converters.scriptAdapter.fromJson(scriptsStr) ?: emptyList()
            val initialNodes = decoded.mapIndexed { index, blk -> 
                PythonNodeState(
                    id = blk.id,
                    name = blk.name,
                    code = blk.code,
                    offset = if (blk.x != 0f || blk.y != 0f) Offset(blk.x, blk.y) else Offset(50f + (index * 150f), 100f + (index * 100f)),
                    connectedTo = blk.connectedTo
                )
            }
            nodes = initialNodes
            history = listOf(initialNodes)
            historyIndex = 0
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    fun performUndo() {
        if (historyIndex > 0) {
            historyIndex--
            nodes = history[historyIndex]
        }
    }

    fun performRedo() {
        if (historyIndex < history.size - 1) {
            historyIndex++
            nodes = history[historyIndex]
        }
    }

    fun saveToJson() {
        try {
            val saved = nodes.map { PythonScriptBlock(it.id, it.name, it.code, it.connectedTo, it.offset.x, it.offset.y) }
            val json = Converters.scriptAdapter.toJson(saved)
            context.openFileOutput("workflow.json", Context.MODE_PRIVATE).use {
                it.write(json.toByteArray())
            }
            coroutineScope.launch { snackbarHostState.showSnackbar("Workflow saved to local JSON") }
        } catch (e: Exception) {
            coroutineScope.launch { snackbarHostState.showSnackbar("Failed to save workflow") }
        }
    }

    Scaffold(
        modifier = Modifier
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown) {
                    if (keyEvent.isCtrlPressed && keyEvent.key == Key.S) {
                        saveToJson()
                        return@onKeyEvent true
                    }
                    if (keyEvent.isCtrlPressed && keyEvent.key == Key.Z) {
                        if (keyEvent.isShiftPressed) {
                            performRedo()
                        } else {
                            performUndo()
                        }
                        return@onKeyEvent true
                    }
                    if (keyEvent.isCtrlPressed && keyEvent.key == Key.Y) {
                        performRedo()
                        return@onKeyEvent true
                    }
                }
                false
            },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Python Logical Matrices") },
                navigationIcon = {
                    IconButton(onClick = {
                        val saved = nodes.map { PythonScriptBlock(it.id, it.name, it.code, it.connectedTo, it.offset.x, it.offset.y) }
                        viewModel.updateScripts(saved)
                        onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { performUndo() }, enabled = historyIndex > 0) {
                        Icon(Icons.Default.ArrowBack, "Undo")
                    }
                    IconButton(onClick = { performRedo() }, enabled = historyIndex < history.size - 1) {
                        Icon(Icons.Default.ArrowForward, "Redo")
                    }
                    TextButton(onClick = { saveToJson() }) {
                        Text("SAVE JSON", color = MaterialTheme.colorScheme.tertiary)
                    }
                    TextButton(onClick = {
                        try {
                            val json = context.openFileInput("workflow.json").bufferedReader().use { it.readText() }
                            val decoded = Converters.scriptAdapter.fromJson(json) ?: emptyList()
                            val loadedNodes = decoded.map { blk -> 
                                PythonNodeState(
                                    id = blk.id,
                                    name = blk.name,
                                    code = blk.code,
                                    offset = Offset(blk.x, blk.y),
                                    connectedTo = blk.connectedTo
                                )
                            }
                            nodes = loadedNodes
                            pushHistory(loadedNodes)
                            panOffset = Offset.Zero
                            coroutineScope.launch { snackbarHostState.showSnackbar("Workflow loaded from JSON") }
                        } catch (e: Exception) {
                            coroutineScope.launch { snackbarHostState.showSnackbar("No saved JSON workflow found") }
                        }
                    }) {
                        Text("LOAD JSON", color = MaterialTheme.colorScheme.tertiary)
                    }
                    IconButton(onClick = {
                        generatedCode = generatePython(nodes)
                        executionOutput = simulateExecution(generatedCode, executionEnv)
                        showGeneratedCode = true
                    }) {
                        Icon(Icons.Default.PlayArrow, "Run Python")
                    }
                    IconButton(onClick = {
                        val newNode = PythonNodeState(
                            id = UUID.randomUUID().toString(),
                            name = "Def Proc_${nodes.size}",
                            code = "print('Omega Protocol Initiated')",
                            offset = Offset(100f - panOffset.x, 100f - panOffset.y)
                        )
                        val newNodes = nodes + newNode
                        nodes = newNodes
                        pushHistory(newNodes)
                    }) {
                        Icon(Icons.Default.Add, "Add Node")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                    navigationIconContentColor = MaterialTheme.colorScheme.secondary,
                    actionIconContentColor = MaterialTheme.colorScheme.secondary
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Row(modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .imePadding()
            .background(MaterialTheme.colorScheme.background)
        ) {
            Box(modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        panOffset += dragAmount
                    }
                }
            ) {
                // Draw connections
                val tertiaryColor = MaterialTheme.colorScheme.tertiary
                Canvas(modifier = Modifier.fillMaxSize()) {
                // Determine bounding centers implicitly for simplicity (150 width, 75 height)
                val nodeWidth = 300f
                val nodeHeight = 150f

                nodes.forEach { node ->
                    node.connectedTo.forEach { connectedId ->
                        val targetNode = nodes.find { it.id == connectedId }
                        if (targetNode != null) {
                            val path = Path()
                            val startX = (node.offset.x + panOffset.x) + nodeWidth
                            val startY = (node.offset.y + panOffset.y) + (nodeHeight / 2)
                            val endX = (targetNode.offset.x + panOffset.x)
                            val endY = (targetNode.offset.y + panOffset.y) + (nodeHeight / 2)
                            
                            path.moveTo(startX, startY)
                            // Cubic bezier for smooth routing
                            path.cubicTo(
                                startX + 100f, startY,
                                endX - 100f, endY,
                                endX, endY
                            )
                            drawPath(path, color = tertiaryColor, style = Stroke(width = 4f))
                        }
                    }
                }
                
                // Draw current dragging line
                val currentStartId = drawingLineFrom
                val currentEndPos = drawingLineCurrent
                if (currentStartId != null && currentEndPos != null) {
                    val startNode = nodes.find { it.id == currentStartId }
                    if (startNode != null) {
                        val path = Path()
                        val startX = (startNode.offset.x + panOffset.x) + nodeWidth
                        val startY = (startNode.offset.y + panOffset.y) + (nodeHeight / 2)
                        path.moveTo(startX, startY)
                        path.cubicTo(
                            startX + 100f, startY,
                            currentEndPos.x - 100f, currentEndPos.y,
                            currentEndPos.x, currentEndPos.y
                        )
                        drawPath(path, color = tertiaryColor.copy(alpha = 0.5f), style = Stroke(width = 4f))
                    }
                }
            }

            nodes.forEach { node ->
                ScriptNode(
                    node = node,
                    panOffset = panOffset,
                    onPositionChange = { newOffset ->
                        nodes = nodes.map { if (it.id == node.id) it.copy(offset = newOffset) else it }
                    },
                    onPositionChangeEnd = { pushHistory(nodes) },
                    onCodeChange = { newCode ->
                        nodes = nodes.map { if (it.id == node.id) it.copy(code = newCode) else it }
                    },
                    onOutputDragStart = { drawingLineFrom = node.id },
                    onOutputDrag = { offset -> drawingLineCurrent = offset },
                    onOutputDragEnd = { offset -> 
                        drawingLineFrom = null
                        drawingLineCurrent = null
                        val hitNode = findNodeAtPosition(offset, nodes, panOffset)
                        if (hitNode != null && hitNode.id != node.id) {
                            if (!node.connectedTo.contains(hitNode.id)) {
                                val newNodes = nodes.map {
                                    if (it.id == node.id) it.copy(connectedTo = it.connectedTo + hitNode.id)
                                    else it
                                }
                                nodes = newNodes
                                pushHistory(newNodes)
                            }
                        }
                    }
                )
            }
        }
        
        if (showGeneratedCode) {
            Column(modifier = Modifier
                .width(300.dp)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.primary)
            ) {
                Column(modifier = Modifier.weight(1f).padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("GENERATED CODE", color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { saveScriptLauncher.launch("seraphim_nexus.py") }, contentPadding = PaddingValues(0.dp)) {
                                Text("SAVE", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                            }
                            IconButton(onClick = { showGeneratedCode = false }) {
                                Icon(Icons.Default.Close, "Close", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    val scrollState = rememberScrollState()
                    Text(
                        text = generatedCode,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        modifier = Modifier.fillMaxSize().verticalScroll(scrollState)
                    )
                }
                
                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)))
                
                Column(modifier = Modifier.weight(1f).padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("TERMINAL OUTPUT", color = MaterialTheme.colorScheme.tertiary, fontSize = 14.sp)
                        
                        Box {
                            TextButton(onClick = { envDropdownExpanded = true }) {
                                Text(executionEnv, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                            }
                            DropdownMenu(
                                expanded = envDropdownExpanded,
                                onDismissRequest = { envDropdownExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Mock Sandbox") },
                                    onClick = { executionEnv = "Mock Sandbox"; envDropdownExpanded = false }
                                )
                                DropdownMenuItem(
                                    text = { Text("Local Runtime") },
                                    onClick = { executionEnv = "Local Runtime"; envDropdownExpanded = false }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    val termScrollState = rememberScrollState()
                    Text(
                        text = executionOutput,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        modifier = Modifier.fillMaxSize().verticalScroll(termScrollState)
                    )
                }
            }
        }
    }
}
}

private fun findNodeAtPosition(pos: Offset, nodes: List<PythonNodeState>, pan: Offset): PythonNodeState? {
    // Basic hit-testing: assume each node footprint
    val nodeWidth = 300f
    val nodeHeight = 150f
    for (node in nodes.reversed()) {
        val screenX = node.offset.x + pan.x
        val screenY = node.offset.y + pan.y
        if (pos.x >= screenX && pos.x <= screenX + nodeWidth && pos.y >= screenY && pos.y <= screenY + nodeHeight) {
            return node
        }
    }
    return null
}

data class PythonNodeState(
    val id: String,
    val name: String,
    val code: String,
    val offset: Offset,
    val connectedTo: List<String> = emptyList()
)

@Composable
fun ScriptNode(
    node: PythonNodeState,
    panOffset: Offset,
    onPositionChange: (Offset) -> Unit,
    onPositionChangeEnd: () -> Unit,
    onCodeChange: (String) -> Unit,
    onOutputDragStart: () -> Unit,
    onOutputDrag: (Offset) -> Unit,
    onOutputDragEnd: (Offset) -> Unit
) {
    var isDragging by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .offset { IntOffset((node.offset.x + panOffset.x).roundToInt(), (node.offset.y + panOffset.y).roundToInt()) }
            .width(300.dp)
            .height(150.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(1f)
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { isDragging = true },
                        onDragEnd = { 
                            isDragging = false 
                            onPositionChangeEnd()
                        },
                        onDragCancel = { 
                            isDragging = false 
                            onPositionChangeEnd()
                        }
                    ) { change, dragAmount ->
                        change.consume()
                        onPositionChange(node.offset + dragAmount)
                    }
                }
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    1.dp, 
                    if (isDragging) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary, 
                    RoundedCornerShape(8.dp)
                )
                .padding(12.dp)
        ) {
            Column {
                Text(node.name, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = node.code,
                    onValueChange = onCodeChange,
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                    textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace, fontSize = 12.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.Transparent
                    )
                )
            }
        }
        
        // Output terminal (Right side)
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 10.dp)
                .size(20.dp)
                .zIndex(2f)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.tertiary)
                .border(2.dp, MaterialTheme.colorScheme.background, CircleShape)
                .pointerInput(Unit) {
                    var currentDragPos = Offset.Zero
                    detectDragGestures(
                        onDragStart = { pos -> 
                            currentDragPos = Offset(node.offset.x + panOffset.x + 300f, node.offset.y + panOffset.y + 75f)
                            onOutputDragStart() 
                        },
                        onDragEnd = { onOutputDragEnd(currentDragPos) },
                        onDragCancel = { onOutputDragEnd(currentDragPos) }
                    ) { change, dragAmount ->
                        change.consume()
                        currentDragPos += dragAmount
                        onOutputDrag(currentDragPos)
                    }
                }
        )
    }
}

fun generatePython(nodes: List<PythonNodeState>): String {
    val incomingCount = mutableMapOf<String, Int>()
    nodes.forEach { incomingCount[it.id] = 0 }
    nodes.forEach { node ->
        node.connectedTo.forEach { connectedId ->
            incomingCount[connectedId] = (incomingCount[connectedId] ?: 0) + 1
        }
    }

    val roots = nodes.filter { (incomingCount[it.id] ?: 0) == 0 }

    val sb = java.lang.StringBuilder()
    sb.append("# Auto-generated Seraphim Nexus Protocol\n\n")

    nodes.forEach { node ->
        val safeId = node.id.replace("-", "_")
        sb.append("def node_$safeId():\n")
        sb.append("    # ${node.name}\n")
        if (node.code.isNotBlank()) {
            val lines = node.code.split("\n")
            lines.forEach { sb.append("    $it\n") }
        } else {
            sb.append("    pass\n")
        }
        sb.append("\n")
        if (node.connectedTo.isNotEmpty()) {
            node.connectedTo.forEach { connectedId ->
                val safeConnectedId = connectedId.replace("-", "_")
                sb.append("    node_$safeConnectedId()\n")
            }
            sb.append("\n")
        }
    }

    sb.append("if __name__ == '__main__':\n")
    if (roots.isEmpty()) {
        sb.append("    pass # No root nodes found\n")
    } else {
        roots.forEach { root ->
            val safeId = root.id.replace("-", "_")
            sb.append("    node_$safeId()\n")
        }
    }

    return sb.toString()
}

fun simulateExecution(code: String, env: String): String {
    val sb = java.lang.StringBuilder()
    sb.append("$ python seraphim_nexus.py --env=\"$env\"\n")
    if (env == "Local Runtime") {
        sb.append("[INIT] Warning: Local Runtime connection not established.\n")
        sb.append("[INFO] Fallback to quantum simulation...\n")
    } else {
        sb.append("[INIT] Quantum matrix allocated (Mock Sandbox)...\n")
    }
    
    val printRegex = Regex("""print\(['"](.*?)['"]\)""")
    val matches = printRegex.findAll(code)
    
    if (matches.none()) {
        sb.append("[WARN] Silent execution (no print statements)\n")
    } else {
        matches.forEach { match ->
            sb.append("> ${match.groupValues[1]}\n")
        }
    }
    
    sb.append("\n[SUCCESS] Node graph traversed. Exit code 0.\n")
    return sb.toString()
}
