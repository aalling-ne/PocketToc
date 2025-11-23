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
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pockettoc.ui.theme.PocketTOCTheme
import dev.jianastrero.compose_permissions.composePermission
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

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

    //val appSettings by viewModel.appSettings.collectAsState()

    PocketTOCTheme(/*darkTheme = appSettings.theme == "dark"*/) {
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

    var exportSelector by viewModel.exportSelector

    Column(){
        Text("Create Report")
        Row(modifier = Modifier.width(400.dp)){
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

        when(exportSelector){
            0 -> {EmailTest(viewModel)}
            1 -> {}
            else -> {} //error
        }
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

@Composable
fun EmailTest(viewModel: TocViewModel){

    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()
    val historicalEvents by viewModel.historicalEvents.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()){
        Row(){
            Button(
                onClick = {
                    val reportText = generateTxtReport(historicalEvents, viewModel)

                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_EMAIL, arrayOf(appSettings.defaultEmail))
                        putExtra(Intent.EXTRA_SUBJECT, "Security Report ${viewModel.formatDateAndTime(Instant.now())}")
                        putExtra(Intent.EXTRA_TEXT, reportText)
                    }

                    context.startActivity(Intent.createChooser(intent, "Send Plaintext"))
                }
            ){
                Text("Send Plaintext")
            }

            Button(
                onClick = {
                    val reportText = generateTxtReport(historicalEvents, viewModel)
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
                }
            ){
                Text("Send Rich Text Document")
            }
        }

        Card(Modifier.fillMaxSize()){
            Text("Report Preview:")

            Text(generateTxtReport(historicalEvents, viewModel))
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

    //convert Text
    val lines = plainText.split("\n")

    lines.forEachIndexed { index, line ->
        val escapedLine = line
            .replace("\\", "\\\\")
            .replace("{", "\\{")
            .replace("}", "\\}")

        when {
            index == 0 -> {
                //handle first line
                rtfReportBuilder.append("""\qc\b\fs26 ${lines[0]}\b0\fs24\par """)
                rtfReportBuilder.append("""\ql\par """)
                rtfReportBuilder.append("""\par """)
            }

            // Check for section headers (lines ending with :)
            line.trim().endsWith(":") && line.isNotBlank() -> {
                // Make headers bold and slightly larger
                rtfReportBuilder.append("""\b\fs26 $escapedLine\b0\fs24\par """)
            }

            // Empty lines
            line.isBlank() -> {
                rtfReportBuilder.append("""\par """)
            }

            // Regular content
            else -> {
                rtfReportBuilder.append("""$escapedLine\par """)
            }
        }
    }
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