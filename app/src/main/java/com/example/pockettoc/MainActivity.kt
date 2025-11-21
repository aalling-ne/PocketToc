package com.example.pockettoc

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.location.Location
import android.os.Bundle
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowColumn
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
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
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pockettoc.ui.theme.PocketTOCTheme
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import dev.jianastrero.compose_permissions.composePermission
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import my.nanihadesuka.compose.LazyColumnScrollbar
import my.nanihadesuka.compose.ScrollbarSettings
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import java.time.Instant
import kotlin.math.max

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BaseScreen(viewModel = viewModel())
        }
    }
}

//TODO: Offline Navigation? Offline routing engine like Valhalla or GraphHopper?

@Composable
fun BaseScreen(modifier: Modifier = Modifier, viewModel: TocViewModel){

    var navSelector by remember{viewModel.navSelector}

    val gpsCoursePermission = composePermission(Manifest.permission.ACCESS_COARSE_LOCATION)
    val gpsFinePermission = composePermission(Manifest.permission.ACCESS_FINE_LOCATION)

    val focusManager = LocalFocusManager.current

    val appSettings by viewModel.appSettings.collectAsState()

    PocketTOCTheme(/*darkTheme = appSettings.theme == "dark"*/) {
        Scaffold(
            modifier = modifier
                .fillMaxSize()
                .pointerInput(Unit){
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
                            3 -> EmailTest()
                            4 -> SettingsScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }


}

@Composable
fun EmailTest(){

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_EMAIL, arrayOf("a.squared.alling@gmail.com"))
        putExtra(Intent.EXTRA_SUBJECT, "Event Lists Export")
        putExtra(Intent.EXTRA_TEXT, "Please find attached...")
        //putExtra(Intent.EXTRA_STREAM, fileUri)
    }

    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()){
        Button(onClick = {context.startActivity(Intent.createChooser(intent, "Send Email"))}){
            Text("Send Email")
        }
    }
}

@SuppressLint("MissingPermission")
@Composable
fun MainScreen(modifier: Modifier = Modifier, viewModel: TocViewModel){

    val activity = LocalActivity.current as Activity

    DisposableEffect(Unit) {
        val originalOrientation = activity.requestedOrientation
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE

        onDispose {
            // Restore the original orientation when the Composable leaves the composition
            activity.requestedOrientation = originalOrientation
        }
    }

    LocationUpdater(viewModel)

    Card(
        modifier = Modifier.padding(end = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xffb3b3b3))
    ){
        Column(
            modifier = modifier.fillMaxSize().padding(2.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            Row(
                modifier = Modifier.weight(1.5f),
                horizontalArrangement = Arrangement.SpaceAround){
                EmergencyServiceNavigationBlock(modifier = Modifier.weight(1f).padding(2.dp), viewModel = viewModel, serviceType = 0)
                EmergencyServiceNavigationBlock(modifier = Modifier.weight(1f).padding(2.dp), viewModel = viewModel, serviceType = 1)
                EmergencyServiceNavigationBlock(modifier = Modifier.weight(1f).padding(2.dp), viewModel = viewModel, serviceType = 2)
            }
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceAround){

                ScheduledStopCard(viewModel = viewModel, modifier = Modifier.weight(1f).padding(2.dp))
                Column(Modifier.weight(1f)){
                    AnomalyCard(viewModel = viewModel, modifier = Modifier.weight(1f).padding(2.dp))
                    TimeCard(Modifier.weight(0.5f).fillMaxWidth().padding(2.dp))
                }
                Column(Modifier.weight(1f)){
                    IncidentCard(viewModel = viewModel, modifier = Modifier.weight(1f).padding(2.dp))
                    LocationCard(modifier = Modifier.weight(0.5f).fillMaxWidth().padding(2.dp), viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun TimeCard(modifier: Modifier = Modifier){

    var currentTime by remember { mutableStateOf(Instant.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = Instant.now()
            delay(1000)
        }
    }

    Card(modifier){
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center){
            Text(TimeFormatters.military24HourWithDateAndTimezone.format(currentTime))
        }
    }
}

@Composable
fun LocationCard(modifier: Modifier = Modifier, viewModel: TocViewModel){

    val location = viewModel.location.collectAsState()

    Card(modifier){
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center){
            Text("${location.value.latitude} ${location.value.longitude}")
        }
    }
}

@Composable
fun EmergencyServiceNavigationBlock(modifier: Modifier = Modifier, viewModel: TocViewModel, serviceType: Int){

    val location by viewModel.location.collectAsState()
    val baseLocation by viewModel.baseLocation.collectAsState()
    val serviceLocation = viewModel.emergencyLocations[serviceType]
    val distanceToServiceLocation = floatArrayOf(0f,0f,0f)
    Location.distanceBetween(location.latitude, location.longitude, serviceLocation.location.latitude, serviceLocation.location.longitude, distanceToServiceLocation)
    val distanceInMiles = if(location.latitude != 0.0){
        "%.2f".format(distanceToServiceLocation[0]*0.00062137)
    } else {
        "[CALCULATING]"
    }

    val buttonColor = when (serviceType) {
        0 -> Color.Blue
        1 -> Color.Red
        2 -> Color.White
        else ->Color.Black //error
    }

    val textColor = when (serviceType) {
        0 -> Color.White
        1 -> Color.White
        2 -> Color.Red
        else ->Color.DarkGray //error
    }

    val serviceText = when (serviceType) {
        0 -> "POLICE"
        1 -> "FIRE"
        2 -> "HOSPITAL"
        else -> "ERROR"
    }

    //ToDO: navigate based on URI from Google Places API
    val googleMapsUri = "google.navigation:q=${serviceLocation.location.latitude},${serviceLocation.location.longitude}&mode=d".toUri()
    val intent = Intent(Intent.ACTION_VIEW, googleMapsUri)
    intent.setPackage("com.google.android.apps.maps")
    val context = LocalContext.current

    Card(modifier = modifier.fillMaxSize()){

        Spacer(modifier = Modifier.padding(6.dp))

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ){
            Button(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp).height(70.dp),
                onClick = {context.startActivity(intent)},
                colors = ButtonDefaults.buttonColors(containerColor = buttonColor, contentColor = textColor),
                shape = RoundedCornerShape(10.dp)
            ) {Text(text = serviceText, fontSize = 20.sp)}
            Text("Navigate to:")
            Text(serviceLocation.name, fontWeight = FontWeight.Bold)
            Text("Distance: $distanceInMiles Miles")
            //Text(location.latitude.toString() + " " + location.longitude.toString())
            //Text(baseLocation.latitude.toString() + " " + baseLocation.longitude.toString())
        }
    }
}

@Composable
fun ScheduledStopCard(modifier: Modifier = Modifier, viewModel: TocViewModel){

    val currentSecurityEvents by viewModel.currentSecurityEvents.collectAsState()
    val firstNonCompletedIndex = currentSecurityEvents.indexOfFirst{ !it.completed }
    val firstNonCompleted: SecurityEvent? = currentSecurityEvents.firstOrNull{!it.completed}

    //ToDo: add GPS to completed event
    val markFirstNonCompletedSecurityEvent = {
        val newList: List<SecurityEvent> = if (firstNonCompletedIndex != -1) {
            currentSecurityEvents.mapIndexed { index, event ->
                if (index == firstNonCompletedIndex) {
                    event.copy(completed = true, timeCompleted = Instant.now())}
                else {
                    event}
            }
        } else {
            currentSecurityEvents
        }
        viewModel.updateCurrentSecurityEvents(newList)
    }

    val undo = {
        val reversedList = currentSecurityEvents.reversed()
        val reversedCompletedIndex = reversedList.indexOfFirst { it.completed }

        val newReversedList: List<SecurityEvent> = if (reversedCompletedIndex != -1) {
            reversedList.mapIndexed { index, event ->
                if (index == reversedCompletedIndex) event.copy(completed = false, timeCompleted = null, gpsStamp = null) else event
            }
        } else {
            reversedList
        }

        viewModel.updateCurrentSecurityEvents(newReversedList.reversed())
    }

    val buttonText: @Composable ()-> Unit = {
        if (firstNonCompletedIndex != -1){
            Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center){
                Text("Next Scheduled Event:", fontSize = 12.sp, fontWeight = FontWeight.Normal, lineHeight = 12.sp)
                Text("${firstNonCompleted?.name}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 12.sp)
                Text("Mark Event as Completed", fontSize = 16.sp)
            }
        } else {
            Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center){
                Text("All Scheduled Events Completed", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }

    Card(modifier = modifier.fillMaxSize()){

        Box(Modifier.fillMaxWidth()){

            Column(){
                Spacer(modifier = Modifier.padding(6.dp))

                Button(
                    modifier = Modifier.fillMaxWidth().height(70.dp).padding(horizontal = 4.dp),
                    onClick = markFirstNonCompletedSecurityEvent,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(if(firstNonCompletedIndex != -1){0xff06a600}else{0xff023d00})),
                    shape = RoundedCornerShape(4.dp),
                    contentPadding = PaddingValues(horizontal = 0.dp)
                ) {buttonText()}

                Row(){
                    Button(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp).weight(2f),
                        onClick = {viewModel.navSelector.intValue = 2},
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(horizontal = 0.dp)
                    ) {Text("Configure")}

                    Spacer(modifier = Modifier.weight(.5f))

                    Button(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp).weight(1.5f),
                        onClick = undo,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(horizontal = 0.dp)
                    ) {Text("↩\uFE0F Undo")}

                }
            }
        }
    }
}

@Composable
fun AnomalyCard(modifier: Modifier = Modifier, viewModel: TocViewModel){

    val currentSecurityEvents by viewModel.currentSecurityEvents.collectAsState()
    val firstNonCompletedIndex = currentSecurityEvents.indexOfFirst{ !it.completed }

    //TODO: Add GPS Coordinates to Anomalous Event
    val insertAnomalyEvent = {
        val newList = mutableListOf(*currentSecurityEvents.toTypedArray())
        newList.add(index = firstNonCompletedIndex, element = SecurityEvent(name = "UNEXPECTED ARRIVAL", eventPriority = EventPriority.ANOMALY, completed = true, timeCompleted = Instant.now()))
        newList.add(index = firstNonCompletedIndex + 1, element = SecurityEvent(name = "UNEXPECTED DEPARTURE"))

        viewModel.updateCurrentSecurityEvents(newList)
    }

    Card(modifier = modifier.fillMaxSize()){

        Spacer(Modifier.padding(6.dp))

        Button(
            modifier = Modifier.fillMaxWidth().height(70.dp).padding(horizontal = 4.dp),
            onClick = insertAnomalyEvent,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xfffcba03)),
            shape = RoundedCornerShape(4.dp)
        ) {Text("Timestamp Anomaly", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)}
    }

}

@Composable
fun IncidentCard(modifier: Modifier = Modifier, viewModel: TocViewModel){

    val currentSecurityEvents by viewModel.currentSecurityEvents.collectAsState()
    val firstNonCompletedIndex = currentSecurityEvents.indexOfFirst{ !it.completed }

    //TODO: Add GPS Coordinates to Incident Event
    val insertIncidentEvent = {
        val newList = mutableListOf(*currentSecurityEvents.toTypedArray())
        newList.add(index = firstNonCompletedIndex, element = SecurityEvent(name = "INCIDENT", eventPriority = EventPriority.INCIDENT, completed = true, timeCompleted = Instant.now()))

        viewModel.updateCurrentSecurityEvents(newList)
    }

    Card(modifier = modifier.fillMaxSize()){

        Spacer(Modifier.padding(6.dp))

        Button(
            modifier = Modifier.fillMaxWidth().height(70.dp).padding(horizontal = 4.dp),
            onClick = insertIncidentEvent,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
            shape = RoundedCornerShape(4.dp)
        ) {Text("Timestamp Incident", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)}
    }

}

@Composable
fun ScheduleScreen(modifier: Modifier = Modifier, viewModel: TocViewModel){

    val isPortrait = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT

    val scheduleNavSelector = viewModel.scheduleNavSelector.intValue
    val lazyListState = rememberLazyListState()

    Column(modifier){
        ScheduleDaySelector(viewModel)

        Spacer(Modifier.padding(8.dp))

        Row(modifier = Modifier.weight(1.8f)){
            Column(modifier = Modifier.weight(1f)){

                when (scheduleNavSelector){
                    0 -> {
                        Text("Event List", modifier = Modifier.padding(start = 8.dp), color = Color.White, fontWeight = FontWeight.ExtraBold)
                        CurrentSecurityEventsDisplay(viewModel = viewModel)}
                    //1..7
                    else -> {
                        Text("Scheduled Events", modifier = Modifier.padding(start = 8.dp), color = Color.White, fontWeight = FontWeight.ExtraBold)
                        FutureSecurityEventsDisplay(viewModel = viewModel, lazyListState = lazyListState)
                    }
                }
            }
            if(!isPortrait){
                NewEventButtons(modifier = Modifier.weight(1f), viewModel = viewModel, lazyListState = lazyListState)
            }
        }
        if(isPortrait){
            NewEventButtons(modifier = Modifier.weight(1f), viewModel = viewModel, lazyListState = lazyListState)
        }
    }
}

@Composable
fun NewEventButtons(modifier: Modifier = Modifier, viewModel: TocViewModel, lazyListState: LazyListState){
    val currentSecurityEvents by viewModel.currentSecurityEvents.collectAsState()
    val scheduledEvents by viewModel.scheduledEvents.collectAsState()
    val dayOfWeek by viewModel.scheduleNavSelector
    var newEventText by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    val add:()->Unit = {
        if(viewModel.scheduleNavSelector.intValue == 0){
            viewModel.updateCurrentSecurityEvents(currentSecurityEvents + SecurityEvent(name = newEventText))
        } else {
            viewModel.updateScheduledSecurityEvents(scheduledEvents + ScheduledEvent(name = newEventText, dayOfWeek = dayOfWeek))
            coroutineScope.launch{
                delay(50)
                lazyListState.animateScrollToItem(max(lazyListState.layoutInfo.totalItemsCount - 1, 0))
            }
        }
        newEventText = ""
    }

    val delete: ()->Unit = {
        if (viewModel.scheduleNavSelector.intValue == 0) {
            viewModel.deleteSelectedEvent()
        } else {
            viewModel.deleteSelectedScheduledEvent()
        }
    }

    val deleteAll: ()->Unit = {
        if(viewModel.scheduleNavSelector.intValue == 0){
            viewModel.updateCurrentSecurityEvents(emptyList())
        } else {
            viewModel.updateScheduledSecurityEvents(scheduledEvents.filter{it.dayOfWeek != dayOfWeek})
        }
    }

    var showCompleteDayOrOverwriteDialog by remember{mutableStateOf(false)}
    var copyToTodaysEventsText by remember{mutableStateOf("Copy to Today's Events")}
    var completeDayText by remember{mutableStateOf("Complete Day")}
    var copyEventsTrigger by remember{mutableIntStateOf(0)}
    LaunchedEffect(copyEventsTrigger) {
        if(copyEventsTrigger > 0){
            copyToTodaysEventsText = "Events Copied ✔\uFE0F"
            completeDayText = "Completed - Events Saved ✔\uFE0F"
            delay(2000)
            copyToTodaysEventsText = "Copy to Today's Events"
            completeDayText = "Complete Day"
        }
    }
    val onDismissRequestCopied: () -> Unit = {
        showCompleteDayOrOverwriteDialog = false
        copyEventsTrigger++
    }
    val onDismissRequestNotCopied: () -> Unit = {
        showCompleteDayOrOverwriteDialog = false
    }

    val copyToTodaysEvents: () -> Unit = {
        if (currentSecurityEvents.isEmpty()){
            viewModel.updateCurrentSecurityEvents(scheduledEvents.filter{it.dayOfWeek == dayOfWeek}.map {item -> item.toSecurityEvent()})
            copyEventsTrigger++
        } else {
            showCompleteDayOrOverwriteDialog = true
        }
    }

    if (showCompleteDayOrOverwriteDialog){
        CompleteDayOrOverwriteDialog(onDismissRequestCopied, onDismissRequestNotCopied, viewModel)
    }

    Column(modifier = modifier.padding(end = 30.dp)){

        Text("Add New Event", color = Color.White, fontWeight = FontWeight.ExtraBold)

        Row(){
            //add button
            Button(
                modifier = Modifier.weight(1.2f),
                onClick = add,
                shape = RoundedCornerShape(4.dp),
                contentPadding = PaddingValues(horizontal = 0.dp)
                )
            {Text("Add")}

            Spacer(Modifier.weight(1f))

            //delete All
            Button(
                modifier = Modifier.weight(1.2f),
                onClick = deleteAll,
                shape = RoundedCornerShape(4.dp),
                contentPadding = PaddingValues(horizontal = 0.dp)
                )
            {Text("Delete All")}
        }

        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = newEventText,
            label = { Text("New Event Name") },
            onValueChange = {newEventText = it},
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.LightGray,
                focusedBorderColor = Color.White,
                focusedLabelColor = Color.White,
                unfocusedLabelColor = Color.LightGray
            )
        )

        Spacer(Modifier.padding(4.dp))

        Row(){
            if (viewModel.selectedEvent.value != ""){
                //delete button
                Button(
                    modifier = Modifier.weight(1.2f),
                    onClick = delete,
                    shape = RoundedCornerShape(4.dp),
                    contentPadding = PaddingValues(horizontal = 0.dp)
                )
                {Text("Delete Selected")}
            } else {
                Spacer(Modifier.weight(1.2f))
            }
            Spacer(Modifier.weight(2.2f))
        }

        Spacer(Modifier.weight(1f))

        Row(){
            if (dayOfWeek == 0 && (currentSecurityEvents.isNotEmpty() || completeDayText != "Complete Day")){
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        copyEventsTrigger++
                        viewModel.insertHistoricalEvents(currentSecurityEvents)
                        //ToDo: Prompt export
                        viewModel.updateCurrentSecurityEvents(emptyList())
                    },
                    shape = RoundedCornerShape(4.dp),
                    contentPadding = PaddingValues(horizontal = 0.dp)
                )
                {Text(completeDayText)}
            }
            if (dayOfWeek != 0) {
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = copyToTodaysEvents,
                    shape = RoundedCornerShape(4.dp),
                    contentPadding = PaddingValues(horizontal = 0.dp)
                )
                {Text(copyToTodaysEventsText)}
            }
        }
    }
}

@Composable
fun CompleteDayOrOverwriteDialog(onDismissRequestCopied: ()-> Unit, onDismissRequestNotCopied: ()->Unit, viewModel: TocViewModel){

    val currentSecurityEvents by viewModel.currentSecurityEvents.collectAsState()
    val scheduledEvents by viewModel.scheduledEvents.collectAsState()
    val dayOfWeek by viewModel.scheduleNavSelector

    Dialog(onDismissRequest = onDismissRequestNotCopied){
        Card(modifier = Modifier.fillMaxWidth().heightIn(200.dp).padding(20.dp)){
            Column(modifier = Modifier.fillMaxWidth().heightIn(200.dp), verticalArrangement = Arrangement.Center){
                Row(){
                    Spacer(Modifier.weight(1f))
                    Button(
                        modifier = Modifier.weight(1f).padding(8.dp),
                        onClick =  onDismissRequestNotCopied,
                        shape = RoundedCornerShape(4.dp)
                    ) {Text("Cancel")}
                }

                //Spacer(Modifier.weight(1f))

                Button(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    onClick =  {
                        viewModel.insertHistoricalEvents(currentSecurityEvents)
                        viewModel.updateCurrentSecurityEvents(scheduledEvents.filter{it.dayOfWeek == dayOfWeek}.map {item -> item.toSecurityEvent()})
                        onDismissRequestCopied()
                               },
                    shape = RoundedCornerShape(4.dp)
                ) {Text("Complete Current Day\nand Copy Events")}

                Button(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    onClick =  {
                        viewModel.updateCurrentSecurityEvents(scheduledEvents.filter{it.dayOfWeek == dayOfWeek}.map {item -> item.toSecurityEvent()})
                        onDismissRequestCopied()
                               },
                    shape = RoundedCornerShape(4.dp)
                ) {Text("Do Not Complete Current Day\n⚠\uFE0FOverwrite Existing Events⚠\uFE0F")}


            }
        }
    }
}

@Composable
fun CurrentSecurityEventsDisplay(modifier: Modifier = Modifier, viewModel: TocViewModel){
    val currentSecurityEvents by viewModel.currentSecurityEvents.collectAsState()
    val appSettings by viewModel.appSettings.collectAsState()
    var selectedEvent by remember{viewModel.selectedEvent}
    val lazyListState = rememberLazyListState()
    val reorderableLazyListState = rememberReorderableLazyListState(lazyListState) { from, to ->
        viewModel.reorderSecurityEvents(from.index, to.index)
    }
    var lazyListItemSize by remember{mutableIntStateOf(0)}
    var showEventUpdaterDialog by remember{mutableStateOf(false)}
    var eventUpdaterSecurityEvent by remember{mutableStateOf(SecurityEvent(name = "PLACEHOLDER"))}

    val eventColor: (SecurityEvent) -> Color = {
        if (it.eventPriority == EventPriority.INCIDENT) {
            Color.Red
        } else if (it.eventPriority == EventPriority.ANOMALY){
            Color.Yellow
        } else if (it.completed) {
            Color.Green
        } else {
            Color.White
        }
    }

    LaunchedEffect(currentSecurityEvents) {
        if (currentSecurityEvents.size > lazyListItemSize) {
            delay(100)
            lazyListState.animateScrollToItem(max(lazyListState.layoutInfo.totalItemsCount - 1, 0))
        }
        lazyListItemSize = currentSecurityEvents.size
    }

    if(showEventUpdaterDialog){
        SecurityEventUpdaterDialog(event = eventUpdaterSecurityEvent, onDismissRequest = {showEventUpdaterDialog = false}, viewModel = viewModel)
    }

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
            modifier = modifier,
            state = lazyListState,
            contentPadding = PaddingValues(top = 8.dp, bottom = 8.dp, start = 8.dp, end = 24.dp ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(currentSecurityEvents, key = { it.id }) {
                ReorderableItem(reorderableLazyListState, key = it.id) { isDragging ->
                    val elevation by animateDpAsState(if (isDragging) 12.dp else 0.dp)

                    Surface(
                        modifier = Modifier.draggableHandle(
                            onDragStarted = {viewModel.startDragging()},
                            onDragStopped = {viewModel.stopDragging()},
                        )
                            .fillMaxWidth()
                            .combinedClickable(
                                onClick = {selectedEvent = it.id},
                                onLongClick = {
                                    eventUpdaterSecurityEvent = it
                                    showEventUpdaterDialog = !showEventUpdaterDialog
                                }
                            )
                    ,
                        shadowElevation = elevation,
                        color = eventColor(it),
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(if(it.id == selectedEvent){3.dp}else{0.dp}, Color(0xff005ed1))
                    ) {
                        Column(verticalArrangement = Arrangement.Top, horizontalAlignment = Alignment.Start){
                            Row(modifier = Modifier,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    modifier = Modifier.padding(8.dp).size(16.dp),
                                    imageVector = ImageVector.vectorResource(id = R.drawable.drag_handle_vertical),
                                    contentDescription = "Reorder"
                                )
                                Text(it.name, Modifier.padding(horizontal = 8.dp))
                                if(it.completed){
                                    Text(TimeFormatters.military24HourTimeOnly.format(it.timeCompleted))
                                }
                            }
                            if(appSettings.displayNotes && it.notes != ""){
                                Text(modifier = Modifier.padding(start = 8.dp), text = "Notes: ${it.notes}")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SecurityEventUpdaterDialog(event: SecurityEvent, onDismissRequest: ()-> Unit, viewModel: TocViewModel){

    var eventName by remember{mutableStateOf(event.name)}
    var eventNotes by remember{mutableStateOf(event.notes)}

    Dialog(onDismissRequest = onDismissRequest){
        Card(modifier = Modifier.fillMaxSize().padding(20.dp)){
            Column(){
                OutlinedTextField(
                    modifier = Modifier.padding(8.dp),
                    value = eventName,
                    onValueChange = {
                        eventName = it
                        viewModel.updateSecurityEvent(event.copy(name = eventName, notes = eventNotes))
                    },
                    label = {Text("Event Name")}
                )
                OutlinedTextField(
                    modifier = Modifier.padding(8.dp).weight(1f),
                    value = eventNotes,
                    onValueChange = {
                        eventNotes = it
                        viewModel.updateSecurityEvent(event.copy(name = eventName, notes = eventNotes))
                    },
                    label = {Text("Event Notes")}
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

@Composable
fun FutureSecurityEventsDisplay(modifier: Modifier = Modifier, viewModel: TocViewModel, lazyListState: LazyListState){
    var selectedEvent by remember{viewModel.selectedEvent}
    val dayOfScheduledEvents by viewModel.scheduledDayOfEvents.collectAsState()
    val reorderableLazyListState = rememberReorderableLazyListState(lazyListState) { from, to ->
        viewModel.reorderDayOfScheduledEvents(from.index, to.index)
    }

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
            modifier = modifier,
            state = lazyListState,
            contentPadding = PaddingValues(top = 8.dp, bottom = 8.dp, start = 8.dp, end = 24.dp ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(dayOfScheduledEvents, key = { it.id }) {
                ReorderableItem(reorderableLazyListState, key = it.id) { isDragging ->
                    val elevation by animateDpAsState(if (isDragging) 12.dp else 0.dp)

                    Surface(
                        modifier = Modifier.draggableHandle(
                            onDragStarted = {viewModel.startDragging()},
                            onDragStopped = {viewModel.stopDraggingScheduled()},
                        ).fillMaxWidth()
                            .clickable(onClick = {selectedEvent = it.id}),
                        shadowElevation = elevation,
                        color = Color.White,
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(if(it.id == selectedEvent){3.dp}else{0.dp}, Color(0xff005ed1))
                    ) {
                        Row(modifier = Modifier,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                modifier = Modifier.padding(8.dp).size(16.dp),
                                imageVector = ImageVector.vectorResource(id = R.drawable.drag_handle_vertical),
                                contentDescription = "Reorder"
                            )
                            Text(it.name, Modifier.padding(horizontal = 8.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ScheduleDaySelector(viewModel: TocViewModel){

    val isPortrait = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT

    var scheduleNavSelector by remember{viewModel.scheduleNavSelector}
    val labels = remember{listOf(
        "Today's Events",
        viewModel.appSettings.value.label1,
        viewModel.appSettings.value.label2,
        viewModel.appSettings.value.label3,
        viewModel.appSettings.value.label4,
        viewModel.appSettings.value.label5,
        viewModel.appSettings.value.label6,
        viewModel.appSettings.value.label7,
    )}

    FlowRow(
        modifier = Modifier.padding(end = 10.dp),
        maxItemsInEachRow = if(isPortrait){4}else{10},
        verticalArrangement = Arrangement.spacedBy((-8).dp)
    ){
        //creates a button for current day + each day of the week, and gives them a scheduleNavSelector value 0 though 7
        labels.forEachIndexed{ index, label ->
            OutlinedButton(
                modifier = Modifier.weight(if(index == 0){1.5f}else{1f}),
                onClick = {scheduleNavSelector = index},
                colors = ButtonDefaults.buttonColors(containerColor = Color(if(scheduleNavSelector == index){0xff005ed1}else{0xff4f6178})),
                border = BorderStroke(2.dp, if(scheduleNavSelector == index){Color.LightGray}else{Color.DarkGray}),
                shape = RoundedCornerShape(4.dp),
                contentPadding = PaddingValues(horizontal = 0.dp)
            ){
                Text(label)
            }
        }
    }
}

@SuppressLint("MissingPermission")
@Composable
fun LocationUpdater(viewModel: TocViewModel){
    val interval: Long = 10000
    val fastestInterval: Long = 5000
    val priority = Priority.PRIORITY_HIGH_ACCURACY

    val lifecycleOwner = LocalLifecycleOwner.current

    val locationProvider = LocationServices.getFusedLocationProviderClient(LocalContext.current)

    val locationCallback: LocationCallback = object : LocationCallback(){
        override fun onLocationResult(result: LocationResult) {
            result.lastLocation?.let { location ->
                viewModel.updateLocation(location.latitude, location.longitude)
            }
        }
    }

    val locationRequest =
        LocationRequest.Builder(priority, interval).apply {
            setMinUpdateIntervalMillis(fastestInterval)
            setMaxUpdates(Int.MAX_VALUE)
            setWaitForAccurateLocation(false)
        }.build()

    DisposableEffect(lifecycleOwner, interval) {
        val observer = LifecycleEventObserver { owner, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    // Start location updates
                    locationProvider.requestLocationUpdates(
                        locationRequest,
                        locationCallback,
                        Looper.getMainLooper()
                    )
                }
                Lifecycle.Event.ON_STOP -> {
                    // Stop location updates
                    locationProvider.removeLocationUpdates(locationCallback)
                }
                else -> {}
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            locationProvider.removeLocationUpdates(locationCallback)
        }
    }
}

@Composable
fun SettingsScreen(viewModel: TocViewModel){
    val isPortrait = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "App Settings",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.weight(1f))
        if (isPortrait) {
            Column() {
                LabelSettings(viewModel)
                Spacer(Modifier.padding(10.dp))
                UserSettings(viewModel)
            }
        } else {
            Row() {
                LabelSettings(viewModel)
                Spacer(Modifier.padding(10.dp))
                UserSettings(viewModel)
            }
        }
        Spacer(Modifier.weight(1f))
    }
}

@Composable
fun UserSettings(viewModel: TocViewModel){
    val appSettings by viewModel.appSettings.collectAsState()
    var editEmail by remember{mutableStateOf(false)}
    var email by remember{mutableStateOf(appSettings.defaultEmail)}
    var theme by remember{mutableStateOf(appSettings.theme)}

    val changeTheme: (String)->Unit = { currentTheme ->
        if(currentTheme == "dark"){
            viewModel.updateAppSettings(appSettings.copy(theme = "light"))
        } else {
            viewModel.updateAppSettings(appSettings.copy(theme = "dark"))
        }
    }

    Column(modifier = Modifier.fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(6.dp)){

        Column{
            Button(
                modifier = Modifier.width(200.dp),
                onClick = {editEmail = !editEmail},
                shape = RoundedCornerShape(4.dp),
            ){Text(if(!editEmail){"Edit Default Email"}else{"Set Default Email"})}

            TextField(
                modifier = Modifier.width(250.dp),
                enabled = editEmail,
                value = email,
                onValueChange = {
                    email = it
                    viewModel.updateAppSettings(appSettings.copy(defaultEmail = email))
                },
            )
        }

        //Spacer(Modifier.padding(10.dp))

        Button(
            modifier = Modifier.width(250.dp),
            onClick = {changeTheme(appSettings.theme)},
            shape = RoundedCornerShape(4.dp),
        ){Text(if(appSettings.theme == "dark"){"Change to Light Theme"}else{"Change to Dark Theme"})}

        //Spacer(Modifier.padding(10.dp))

        Button(
            modifier = Modifier.width(250.dp),
            onClick = {viewModel.updateAppSettings(appSettings.copy(displayNotes = !appSettings.displayNotes))},
            shape = RoundedCornerShape(4.dp),
        ){Text(if(appSettings.displayNotes == false){"Display Notes on\nSchedule Screen"}else{"Hide Notes on\nSchedule Screen"})}

        Spacer(Modifier.weight(1f))

        Button(
            modifier = Modifier.width(250.dp).padding(bottom = 10.dp),
            onClick = {viewModel.deleteAllHistoricalEvents()},
            shape = RoundedCornerShape(4.dp),
        ){Text("Delete All Historical Data\nPERMANENTLY")}
    }
}

@Composable
fun LabelSettings(viewModel: TocViewModel){
    val appSettings by viewModel.appSettings.collectAsState()
    val maxCharacters = 10
    var editLabels by remember{mutableStateOf(false)}

    var day1 by remember{mutableStateOf(appSettings.label1)}
    var day2 by remember{mutableStateOf(appSettings.label2)}
    var day3 by remember{mutableStateOf(appSettings.label3)}
    var day4 by remember{mutableStateOf(appSettings.label4)}
    var day5 by remember{mutableStateOf(appSettings.label5)}
    var day6 by remember{mutableStateOf(appSettings.label6)}
    var day7 by remember{mutableStateOf(appSettings.label7)}

    Column(){
        Button(
            modifier = Modifier.width(250.dp),
            onClick = {editLabels = !editLabels},
            shape = RoundedCornerShape(4.dp),
        ){Text(if(!editLabels){"Edit Day Labels"}else{"Stop Editing Labels"})}
        FlowColumn(maxItemsInEachColumn = 4){

            val textMod = Modifier.width(125.dp).padding(2.dp)

            TextField(
                modifier = textMod,
                enabled = editLabels,
                value = day1,
                onValueChange = {
                    if (it.length <= maxCharacters){day1 = it}
                    viewModel.updateAppSettings(appSettings.copy(label1 = day1))
                },
            )

            TextField(
                modifier = textMod,
                enabled = editLabels,
                value = day2,
                onValueChange = {
                    if (it.length <= maxCharacters){day2 = it}
                    viewModel.updateAppSettings(appSettings.copy(label2 = day2))
                },
            )

            TextField(
                modifier = textMod,
                enabled = editLabels,
                value = day3,
                onValueChange = {
                    if (it.length <= maxCharacters){day3 = it}
                    viewModel.updateAppSettings(appSettings.copy(label3 = day3))
                },
            )

            TextField(
                modifier = textMod,
                enabled = editLabels,
                value = day4,
                onValueChange = {
                    if (it.length <= maxCharacters){day4 = it}
                    viewModel.updateAppSettings(appSettings.copy(label4 = day4))
                },
            )

            TextField(
                modifier = textMod,
                enabled = editLabels,
                value = day5,
                onValueChange = {
                    if (it.length <= maxCharacters){day5 = it}
                    viewModel.updateAppSettings(appSettings.copy(label5 = day5))
                },
            )

            TextField(
                modifier = textMod,
                enabled = editLabels,
                value = day6,
                onValueChange = {
                    if (it.length <= maxCharacters){day6 = it}
                    viewModel.updateAppSettings(appSettings.copy(label6 = day6))
                },
            )

            TextField(
                modifier = textMod,
                enabled = editLabels,
                value = day7,
                onValueChange = {
                    if (it.length <= maxCharacters){day7 = it}
                    viewModel.updateAppSettings(appSettings.copy(label7 = day7))
                },
            )
        }
    }
}