/**
 * Export Report Composable and related
 *      - displays preview of report file and exports Rich Text Document
 *
 * PocketTOC App
 * Alexander Alling
 */

package com.example.pockettoc

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import my.nanihadesuka.compose.LazyColumnScrollbar
import my.nanihadesuka.compose.ScrollbarSettings
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

@Composable
fun ExportScreen(viewModel: TocViewModel){

    val portrait = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT
    var exportSelector by viewModel.exportSelector
    val exportStartDate by viewModel.exportStartDate
    val exportEndDate by viewModel.exportEndDate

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
            0 -> {
                ExportDetails(viewModel){ allHistoricalEvents ->
                    val now = Instant.now()
                    val twentyFourHoursAgo = now.minus(24, ChronoUnit.HOURS)
                    allHistoricalEvents.filter{ it.timeCompleted?.let{time -> time >= twentyFourHoursAgo} == true }
                }
            }
            1 -> {
                DateSelectors(viewModel)
                ExportDetails(viewModel){ allHistoricalEvents ->
                    allHistoricalEvents.filter{ it.timeCompleted?.let{time -> (exportStartDate <= time && time <= exportEndDate)} == true}
                }
            }
            else -> {} //error
        }
    }
}

@Composable
fun DateSelectors(viewModel: TocViewModel){

    var showStartDatePicker by remember{mutableStateOf(false)}
    var showEndDatePicker by remember{mutableStateOf(false)}

    val exportStartDate by viewModel.exportStartDate
    val exportEndDate by viewModel.exportEndDate

    if(showStartDatePicker){
        StartDatePicker(viewModel){showStartDatePicker = false}
    }
    if(showEndDatePicker){
        EndDatePicker(viewModel){showEndDatePicker = false}
    }

    Row(
        verticalAlignment = Alignment.CenterVertically
    ){
        OutlinedButton(
            onClick = { showStartDatePicker = true },
            modifier = Modifier.weight(1f)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Start Date", color = Color.White, fontWeight = FontWeight.Bold)
                Text(text = viewModel.formatDate(exportStartDate), color = Color.White)
            }
        }

        Text(text = " to ", color = Color.White)

        OutlinedButton(
            onClick = { showEndDatePicker = true },
            modifier = Modifier.weight(1f)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("End Date", color = Color.White, fontWeight = FontWeight.Bold)
                Text(text = viewModel.formatDate(exportEndDate), color = Color.White)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StartDatePicker(viewModel: TocViewModel, onDismissRequest: () -> Unit){
    var exportStartDate by viewModel.exportStartDate

    val state = rememberDatePickerState(
        initialSelectedDateMillis = LocalDate.now()
            .atStartOfDay()
            .atZone(ZoneId.of("UTC"))
            .toInstant()
            .toEpochMilli()
    )

    DatePickerDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            Button(onClick = {
                state.selectedDateMillis?.let{ exportStartDate = convertSelectedDateToLocalDay(it).first }
                onDismissRequest()
            }) {
                Text("OK")
            }
        },
        dismissButton = {
            Button(onClick = onDismissRequest) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(state = state)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EndDatePicker(viewModel: TocViewModel, onDismissRequest: () -> Unit){
    var exportEndDate by viewModel.exportEndDate

    val state = rememberDatePickerState(
        initialSelectedDateMillis = LocalDate.now()
            .atStartOfDay()
            .atZone(ZoneId.of("UTC"))
            .toInstant()
            .toEpochMilli()
    )

    DatePickerDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            Button(onClick = {
                state.selectedDateMillis?.let{ exportEndDate = convertSelectedDateToLocalDay(it).second }
                onDismissRequest()
            }) {
                Text("OK")
            }
        },
        dismissButton = {
            Button(onClick = onDismissRequest) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(state = state)
    }
}

fun convertSelectedDateToLocalDay(selectedDateMillis: Long): Pair<Instant, Instant> {

    val selectedInstant = Instant.ofEpochMilli(selectedDateMillis)
    val selectedDate = selectedInstant.atZone(ZoneId.of("UTC")).toLocalDate()

    val startOfDay = selectedDate.atStartOfDay(ZoneId.systemDefault()).toInstant()
    val endOfDay = selectedDate.atTime(LocalTime.MAX).atZone(ZoneId.systemDefault()).toInstant()

    return Pair(startOfDay, endOfDay)
}

@Composable
fun ExportDetails(viewModel: TocViewModel, exportEventsFunction: (List<SecurityEvent>)->List<SecurityEvent>){

    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()
    val allHistoricalEvents by viewModel.historicalEvents.collectAsStateWithLifecycle()
    val currentSecurityEvents by viewModel.currentSecurityEvents.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lazyListState = rememberLazyListState()
    var showConfigureReportDialog by remember{mutableStateOf(false)}

    //val now = Instant.now()
    //val twentyFourHoursAgo = now.minus(24, ChronoUnit.HOURS)
    //val exportEvents = allHistoricalEvents.filter{ it.timeCompleted?.let{time -> time >= twentyFourHoursAgo} == true }
    val exportEvents = exportEventsFunction(allHistoricalEvents)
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