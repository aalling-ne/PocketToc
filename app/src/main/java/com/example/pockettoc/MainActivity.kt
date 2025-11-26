/**
 * MainActivity with BaseScreen Composable
 *      Displays 4 selectable screens:
 *      1 - MainScreen w/ Emergency Navigation buttons and Event Completion buttons
 *      2 - Schedule Config screen
 *      3 - Report export screen
 *      4 - Settings page
 *
 * PocketTOC App
 * Alexander Alling
 */

package com.example.pockettoc

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pockettoc.ui.theme.PocketTOCTheme
import dev.jianastrero.compose_permissions.composePermission
import my.nanihadesuka.compose.LazyColumnScrollbar
import my.nanihadesuka.compose.ScrollbarSettings
import sh.calvin.reorderable.ReorderableItem
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.time.Duration.Companion.hours

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BaseScreen(viewModel = viewModel())
        }
    }
}

@Composable
fun BaseScreen(modifier: Modifier = Modifier, viewModel: TocViewModel){

    var navSelector by remember{viewModel.navSelector}

    val gpsCoursePermission = composePermission(Manifest.permission.ACCESS_COARSE_LOCATION)
    val gpsFinePermission = composePermission(Manifest.permission.ACCESS_FINE_LOCATION)

    val focusManager = LocalFocusManager.current

    val appSettings by viewModel.appSettings.collectAsState()

    PocketTOCTheme(darkTheme = appSettings.theme == "dark") {
        Scaffold(
            modifier = modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { focusManager.clearFocus(); viewModel.deselectEvent() })
                },
            containerColor = Color.DarkGray) { innerPadding ->
            Row(modifier = Modifier.padding(innerPadding)){

                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(60.dp)
                        .background(Color.DarkGray)
                        .padding(horizontal = 0.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    IconButton(onClick = {navSelector = 1}) {
                        Icon(
                            Icons.Default.Home,
                            contentDescription = "icon",
                            tint = Color.White
                        )
                    }

                    Spacer(Modifier.padding(6.dp))

                    IconButton(onClick = {navSelector = 2}) {
                        Icon(
                            Icons.Default.DateRange,
                            contentDescription = "icon",
                            tint = Color.White
                        )
                    }

                    Spacer(Modifier.padding(6.dp))

                    IconButton(onClick = {navSelector = 3}) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = "icon",
                            tint = Color.White
                        )
                    }

                    Spacer(Modifier.padding(6.dp))

                    IconButton(onClick = {navSelector = 4}) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "icon",
                            tint = Color.White
                        )
                    }

                    Spacer(Modifier.weight(1f))

                    Column(horizontalAlignment = Alignment.CenterHorizontally){
                        Text("Pocket", fontSize = 16.sp, style = TextStyle(lineHeight = 1.em, color = Color.White))
                        Text("TOC", fontSize = 25.5.sp, style = TextStyle(lineHeight = 1.em, color = Color.White))
                    }

                }

                if (!gpsCoursePermission.isGranted){
                    gpsCoursePermission.request()
                    Text("Please enable Location permissions in your device settings.")
                } else {
                    if (!gpsFinePermission.isGranted) {
                        gpsFinePermission.request()
                        Text("Please enable Location permissions in your device settings.")
                    } else {
                        when (navSelector) {
                            1 -> MainScreen(modifier = Modifier, viewModel = viewModel)
                            2 -> ScheduleScreen(modifier = Modifier, viewModel = viewModel)
                            3 -> ExportScreen(viewModel)
                            4 -> SettingsScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExportScreen(viewModel: TocViewModel){

    val portrait = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT
    var exportSelector by viewModel.exportSelector

    val exportHeaderText: @Composable ()->Unit = {
        Text(
            "Create Report",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }

    Column(){
        if (portrait){
            exportHeaderText()
        }
        Row(
            Modifier.padding(end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
            ){
            Row(
                modifier = Modifier.width(500.dp),
                verticalAlignment = Alignment.CenterVertically
            ){
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = {exportSelector = 0},
                    colors = ButtonDefaults.buttonColors(containerColor = Color(if(exportSelector == 0){0xff005ed1}else{0xff4f6178})),
                    border = BorderStroke(2.dp, if(exportSelector == 0){Color.LightGray}else{Color.DarkGray}),
                    shape = RoundedCornerShape(4.dp),
                    contentPadding = PaddingValues(horizontal = 0.dp)
                ){
                    Text("Last 24 Hours")
                }
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = {exportSelector = 1},
                    colors = ButtonDefaults.buttonColors(containerColor = Color(if(exportSelector == 1){0xff005ed1}else{0xff4f6178})),
                    border = BorderStroke(2.dp, if(exportSelector == 1){Color.LightGray}else{Color.DarkGray}),
                    shape = RoundedCornerShape(4.dp),
                    contentPadding = PaddingValues(horizontal = 0.dp)
                ){
                    Text("Select Date Range")
                }

            }

            if (!portrait){
                Spacer(Modifier.weight(1f))
                exportHeaderText()
                Spacer(Modifier.padding(horizontal = 10.dp))
            }
        }


        when(exportSelector){
            0 -> {Export24HoursPage(viewModel)}
            1 -> {}
            else -> {} //error
        }
    }
}

@Composable
fun Export24HoursPage(viewModel: TocViewModel){

    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()
    val allHistoricalEvents by viewModel.historicalEvents.collectAsStateWithLifecycle()
    val currentSecurityEvents by viewModel.currentSecurityEvents.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lazyListState = rememberLazyListState()
    var showConfigureReportDialog by remember{mutableStateOf(false)}

    val now = Instant.now()
    val twentyFourHoursAgo = now.minus(24, ChronoUnit.HOURS)
    val exportEvents = allHistoricalEvents.filter{ it.timeCompleted?.let{time -> time >= twentyFourHoursAgo} == true }
    val reportText = generateTxtReport(exportEvents, viewModel)

    if(showConfigureReportDialog){
        ConfigureReportDialog(onDismissRequest = {showConfigureReportDialog = false}, viewModel = viewModel)
    }

    Column(modifier = Modifier.fillMaxSize().padding(end = 6.dp)){
        Row(){
            Button(
                modifier = Modifier.weight(1f).padding(end = 4.dp),
                onClick = {
                    val reportText = generateTxtReport(exportEvents, viewModel)

                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_EMAIL, arrayOf(appSettings.defaultEmail))
                        putExtra(Intent.EXTRA_SUBJECT, "Security Report ${viewModel.formatDateAndTime(Instant.now())}")
                        putExtra(Intent.EXTRA_TEXT, reportText)
                    }

                    context.startActivity(Intent.createChooser(intent, "Send Plaintext"))
                },
                shape = RoundedCornerShape(4.dp),
                contentPadding = PaddingValues(horizontal = 0.dp)
            ){
                Text("Send Plaintext")
            }

            Button(
                modifier = Modifier.weight(1.5f),
                onClick = {
                    val reportText = generateTxtReport(exportEvents, viewModel)
                    val rtfText = generateRtfReport(reportText)
                    val fileUri = saveRtfToFile(context, rtfText, "Security Report ${viewModel.formatDateAndTime(Instant.now())}")

                    fileUri?.let{
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/rtf"
                            putExtra(Intent.EXTRA_EMAIL, arrayOf(appSettings.defaultEmail))
                            putExtra(Intent.EXTRA_SUBJECT, "Security Report ${viewModel.formatDateAndTime(Instant.now())}")
                            putExtra(Intent.EXTRA_TEXT, reportText)
                            putExtra(Intent.EXTRA_STREAM, fileUri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }

                        context.startActivity(Intent.createChooser(intent, "Send Rich Text Document"))
                    }
                },
                shape = RoundedCornerShape(4.dp),
                contentPadding = PaddingValues(horizontal = 0.dp)
            ){
                Text("Send Rich Text Document")
            }
        }

        if(currentSecurityEvents.isNotEmpty()){
            Card(Modifier.padding(bottom = 6.dp)){
                Column(){
                    Column(Modifier.fillMaxWidth().padding(6.dp)){
                        Text("Warning: You have events in Today's Events and have not marked the day as \"Completed\". " +
                                "These events will not be included in your report.")
                    }

                    Button(
                        modifier = Modifier.fillMaxWidth().padding(6.dp),
                        onClick = {
                            viewModel.insertHistoricalEvents(currentSecurityEvents)
                            viewModel.updateCurrentSecurityEvents(emptyList())
                        },
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(horizontal = 0.dp)
                    )
                    {Text("Complete Pending Day")}
                }
            }
        }

        Card(Modifier.weight(1f)){
            LazyColumnScrollbar(
                state = lazyListState,
                settings = ScrollbarSettings(
                    enabled = lazyListState.canScrollForward || lazyListState.canScrollBackward,
                    alwaysShowScrollbar = true,
                    thumbUnselectedColor = Color(0xff9e9e9e),
                    thumbSelectedColor = Color.LightGray,
                    thumbThickness = 8.dp
                )
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    state = lazyListState,
                    contentPadding = PaddingValues(top = 8.dp, bottom = 8.dp, start = 8.dp, end = 24.dp ),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        Text("Report Preview:", color = Color(0xff4159b5))
                        Text(reportText)
                    }
                }
            }
        }

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {showConfigureReportDialog = true},
            shape = RoundedCornerShape(4.dp),
            contentPadding = PaddingValues(horizontal = 0.dp)
        ){Text("Configure Report Options")}

    }
}

@Composable
fun ConfigureReportDialog(onDismissRequest: ()-> Unit, viewModel: TocViewModel){

    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()

    var reportHeader by remember{mutableStateOf(appSettings.reportHeader)}
    var reportFooter by remember{mutableStateOf(appSettings.reportFooter)}

    Dialog(onDismissRequest = onDismissRequest){
        Card(modifier = Modifier.fillMaxSize().padding(20.dp)){
            Column(){
                OutlinedTextField(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(8.dp),
                    value = reportHeader,
                    onValueChange = {
                        reportHeader = it
                        viewModel.updateAppSettings(appSettings.copy(reportHeader = reportHeader))
                    },
                    label = {Text("Report Header")}
                )
                OutlinedTextField(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(8.dp),
                    value = reportFooter,
                    onValueChange = {
                        reportFooter = it
                        viewModel.updateAppSettings(appSettings.copy(reportFooter = reportFooter))
                    },
                    label = {Text("Report Footer")}
                )
                Button(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    onClick =  onDismissRequest,
                    shape = RoundedCornerShape(4.dp)
                ) {Text("Return")}
            }
        }
    }
}

fun generateTxtReport(historicalEvents: List<SecurityEvent>, viewModel: TocViewModel): String {
    val reportBuilder = StringBuilder()

    val titleDateFormatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy")
        .withZone(ZoneId.systemDefault())
    val periodDateFormatter = DateTimeFormatter.ofPattern("MMM/dd/yyyy")
        .withZone(ZoneId.systemDefault())

    val currentDate = Instant.now()
    reportBuilder.appendLine("Field Detail Report\nCreated: ${titleDateFormatter.format(currentDate)}")

    val completedWithTime = historicalEvents.filter { it.completed && it.timeCompleted != null }
    if (completedWithTime.isNotEmpty()) {
        val sortedTimes = completedWithTime.mapNotNull { it.timeCompleted }.sorted()
        val earliestTime = sortedTimes.first()
        val latestTime = sortedTimes.last()
        val earliestTimeText = periodDateFormatter.format(earliestTime)
        val latestTimeText = periodDateFormatter.format(latestTime)
        if (earliestTimeText != latestTimeText){
            reportBuilder.appendLine("Report Period: $earliestTimeText - $latestTimeText")
        } else {
            reportBuilder.appendLine("Report Period: $earliestTimeText")
        }
    } else {
        reportBuilder.appendLine("Report Period: No completed events with timestamps")
    }

    reportBuilder.appendLine()
    reportBuilder.appendLine(viewModel.appSettings.value.reportHeader)

    reportBuilder.appendLine()
    reportBuilder.appendLine("ACTIVITY:")

    for (event in historicalEvents) {

        val timeStr = if (event.timeCompleted != null) {
            viewModel.formatTime(event.timeCompleted)
        } else {
            "Not Completed"
        }

        val locationStr = event.gpsStamp?.let { location ->
            val lat = String.format(Locale.US, "%.4f", location.latitude)
            val lon = String.format(Locale.US, "%.4f", location.longitude)
            "$lat, $lon"
        } ?: "No location"

        reportBuilder.appendLine("$timeStr ($locationStr): ${event.name}" + if(event.notes != "") {" - ${event.notes}"} else {""})
        reportBuilder.appendLine()
    }

    reportBuilder.appendLine(viewModel.appSettings.value.reportFooter)

    return reportBuilder.toString()
}

fun generateRtfReport(plainText: String): String {
    val rtfReportBuilder = StringBuilder()

    //header for Rich Text Format
    rtfReportBuilder.appendLine("""{\rtf1\ansi\deff0 {\fonttbl {\f0 Ariel;}}""")
    rtfReportBuilder.appendLine("""\f0\fs24""") // Font 0, size 24 (12pt)

    val lines = plainText.split("\n")

    lines.forEachIndexed { index, line ->
        val escapedLine = line
            .replace("\\", "\\\\")
            .replace("{", "\\{")
            .replace("}", "\\}")

        when {
            index == 0 -> {
                rtfReportBuilder.append("""\qc\b\fs26 ${lines[0]}\b0\fs24\par """)
                rtfReportBuilder.append("""\ql\par """)
                rtfReportBuilder.append("""\par """)
            }

            //check for section headers (lines ending with :)
            line.trim().endsWith(":") && line.isNotBlank() -> {
                rtfReportBuilder.append("""\b\fs26 $escapedLine\b0\fs24\par """)
            }

            line.isBlank() -> {
                rtfReportBuilder.append("""\par """)
            }

            else -> {
                rtfReportBuilder.append("""$escapedLine\par """)
            }
        }
    }
    //footer for Rich Text Format
    rtfReportBuilder.append("}")

    return rtfReportBuilder.toString()
}

fun saveRtfToFile(context: Context, content: String, filename: String): Uri? {
    try {
        val file = File(context.cacheDir, "$filename.rtf")
        file.writeText(content)
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    } catch (e: Exception) {
        Log.e("RTF", "Error creating RTF file", e)
        return null
    }
}

fun reportExporterIntent(events: List<SecurityEvent>, viewModel: TocViewModel, context: Context){
    val reportText = generateTxtReport(events, viewModel)
    val rtfText = generateRtfReport(reportText)
    val fileUri = saveRtfToFile(context, rtfText, "Security Report ${viewModel.formatDateAndTime(Instant.now())}")

    if(viewModel.appSettings.value.exportWithAttachment){
        fileUri?.let{
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/rtf"
                putExtra(Intent.EXTRA_EMAIL, arrayOf(viewModel.appSettings.value.defaultEmail))
                putExtra(Intent.EXTRA_SUBJECT, "Security Report ${viewModel.formatDateAndTime(Instant.now())}")
                putExtra(Intent.EXTRA_TEXT, reportText)
                putExtra(Intent.EXTRA_STREAM, fileUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(Intent.createChooser(intent, "Send Rich Text Document"))
        }
    } else {
        val reportText = generateTxtReport(events, viewModel)

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_EMAIL, arrayOf(viewModel.appSettings.value.defaultEmail))
            putExtra(Intent.EXTRA_SUBJECT, "Security Report ${viewModel.formatDateAndTime(Instant.now())}")
            putExtra(Intent.EXTRA_TEXT, reportText)
        }

        context.startActivity(Intent.createChooser(intent, "Send Plaintext"))
    }
}