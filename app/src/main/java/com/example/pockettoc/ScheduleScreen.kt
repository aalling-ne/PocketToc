/**
 * Schedule Config Composable and related
 *      - displays current and future Security Events
 *
 * PocketTOC App
 * Alexander Alling
 */

package com.example.pockettoc

import android.content.res.Configuration
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import my.nanihadesuka.compose.LazyColumnScrollbar
import my.nanihadesuka.compose.ScrollbarSettings
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import kotlin.collections.plus
import kotlin.math.max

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
    val context = LocalContext.current
    var showDeleteAllDialog by remember{mutableStateOf(false)}

    val add:()->Unit = {
        val newEventName = if (newEventText == "") {
            "New Event"
        } else {
            newEventText
        }

        if(viewModel.scheduleNavSelector.intValue == 0){
            viewModel.updateCurrentSecurityEvents(currentSecurityEvents + SecurityEvent(name = newEventName))
        } else {
            viewModel.updateScheduledSecurityEvents(scheduledEvents + ScheduledEvent(name = newEventName, dayOfWeek = dayOfWeek))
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

    if (showDeleteAllDialog){
        DeleteAllDialog(viewModel){showDeleteAllDialog = false}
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
                onClick = { showDeleteAllDialog = !showDeleteAllDialog },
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
                        reportExporterIntent(currentSecurityEvents, viewModel, context)
                        copyEventsTrigger++
                        viewModel.insertHistoricalEvents(currentSecurityEvents)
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
    val context = LocalContext.current

    Dialog(onDismissRequest = onDismissRequestNotCopied){
        Card(modifier = Modifier
            .fillMaxWidth()
            .heightIn(200.dp)
            .padding(20.dp)){
            Column(modifier = Modifier
                .fillMaxWidth()
                .heightIn(200.dp), verticalArrangement = Arrangement.Center){
                Row(){
                    Spacer(Modifier.weight(1f))
                    Button(
                        modifier = Modifier
                            .weight(1f)
                            .padding(8.dp),
                        onClick =  onDismissRequestNotCopied,
                        shape = RoundedCornerShape(4.dp)
                    ) {Text("Cancel")}
                }

                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    onClick =  {
                        reportExporterIntent(currentSecurityEvents, viewModel, context)
                        viewModel.insertHistoricalEvents(currentSecurityEvents)
                        viewModel.updateCurrentSecurityEvents(scheduledEvents.filter{it.dayOfWeek == dayOfWeek}.map {item -> item.toSecurityEvent()})
                        onDismissRequestCopied()
                    },
                    shape = RoundedCornerShape(4.dp)
                ) {Text("Complete Current Day\nand Copy Events")}

                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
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
fun DeleteAllDialog(viewModel: TocViewModel, onDismissRequest: ()-> Unit){

    val scheduledEvents by viewModel.scheduledEvents.collectAsState()
    val dayOfWeek by viewModel.scheduleNavSelector
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()

    val deleteAllText =
        if(dayOfWeek == 0) {
            "Yes, Delete all of Today's Events"
        } else {
            "Yes, Delete all events for " + when (dayOfWeek) {
                1 -> appSettings.label1
                2 -> appSettings.label2
                3 -> appSettings.label3
                4 -> appSettings.label4
                5 -> appSettings.label5
                6 -> appSettings.label6
                7 -> appSettings.label7
                else -> "error"
            }
        }

    Dialog(onDismissRequest = onDismissRequest){
        Card(modifier = Modifier
            .fillMaxWidth()
            .heightIn(200.dp)
            .padding(20.dp)){
            Column(modifier = Modifier
                .fillMaxWidth()
                .heightIn(200.dp), verticalArrangement = Arrangement.Center){
                Row(verticalAlignment = Alignment.CenterVertically){
                    Text("Delete All?", modifier = Modifier.padding(start = 10.dp))
                    Spacer(Modifier.weight(1f))
                    Button(
                        modifier = Modifier
                            .weight(1f)
                            .padding(8.dp),
                        onClick =  onDismissRequest,
                        shape = RoundedCornerShape(4.dp)
                    ) {Text("Cancel")}
                }

                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    onClick =  {
                        if(viewModel.scheduleNavSelector.intValue == 0){
                            viewModel.updateCurrentSecurityEvents(emptyList())
                        } else {
                            viewModel.updateScheduledSecurityEvents(scheduledEvents.filter{it.dayOfWeek != dayOfWeek})
                        }
                        onDismissRequest()
                    },
                    shape = RoundedCornerShape(4.dp)
                ) {Text(deleteAllText)}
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
                        modifier = Modifier
                            .draggableHandle(
                                onDragStarted = { viewModel.startDragging() },
                                onDragStopped = { viewModel.stopDragging() },
                            )
                            .fillMaxWidth()
                            .combinedClickable(
                                onClick = { selectedEvent = it.id },
                                onLongClick = {
                                    eventUpdaterSecurityEvent = it
                                    showEventUpdaterDialog = !showEventUpdaterDialog
                                }
                            ),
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
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .size(16.dp),
                                    imageVector = ImageVector.vectorResource(id = R.drawable.drag_handle_vertical),
                                    contentDescription = "Reorder"
                                )
                                Text(it.name, Modifier.padding(horizontal = 8.dp))
                                if(it.timeCompleted != null){
                                    Text(viewModel.formatTime(it.timeCompleted))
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
        Card(modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)){
            Column(){
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    value = eventName,
                    onValueChange = {
                        eventName = it
                        viewModel.updateSecurityEvent(event.copy(name = eventName, notes = eventNotes))
                    },
                    label = {Text("Event Name")}
                )
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .weight(1f),
                    value = eventNotes,
                    onValueChange = {
                        eventNotes = it
                        viewModel.updateSecurityEvent(event.copy(name = eventName, notes = eventNotes))
                    },
                    label = {Text("Event Notes")}
                )
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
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
    var showScheduledEventUpdaterDialog by remember{mutableStateOf(false)}
    var eventUpdaterScheduledEvent by remember{mutableStateOf(ScheduledEvent(name = "PLACEHOLDER", dayOfWeek = 8))}

    if(showScheduledEventUpdaterDialog){
        ScheduledEventUpdaterDialog(event = eventUpdaterScheduledEvent, onDismissRequest = {showScheduledEventUpdaterDialog = false}, viewModel = viewModel)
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
            modifier = modifier.fillMaxHeight(),
            state = lazyListState,
            contentPadding = PaddingValues(top = 8.dp, bottom = 8.dp, start = 8.dp, end = 24.dp ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(dayOfScheduledEvents, key = { it.id }) {
                ReorderableItem(reorderableLazyListState, key = it.id) { isDragging ->
                    val elevation by animateDpAsState(if (isDragging) 12.dp else 0.dp)

                    Surface(
                        modifier = Modifier
                            .draggableHandle(
                                onDragStarted = { viewModel.startDragging() },
                                onDragStopped = { viewModel.stopDraggingScheduled() },
                            )
                            .fillMaxWidth()
                            .clickable(onClick = { selectedEvent = it.id })
                            .combinedClickable(
                                onClick = { selectedEvent = it.id },
                                onLongClick = {
                                    eventUpdaterScheduledEvent = it
                                    showScheduledEventUpdaterDialog = !showScheduledEventUpdaterDialog
                                }
                            ),
                        shadowElevation = elevation,
                        color = Color.White,
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(if(it.id == selectedEvent){3.dp}else{0.dp}, Color(0xff005ed1))
                    ) {
                        Row(modifier = Modifier,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(16.dp),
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
fun ScheduledEventUpdaterDialog(event: ScheduledEvent, onDismissRequest: ()-> Unit, viewModel: TocViewModel){

    var eventName by remember{mutableStateOf(event.name)}

    Dialog(onDismissRequest = onDismissRequest){
        Card(modifier = Modifier
            .padding(20.dp)){
            Column(){
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    value = eventName,
                    onValueChange = {
                        eventName = it
                        viewModel.updateScheduledEvent(event.copy(name = eventName))
                    },
                    label = {Text("Event Name")}
                )
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    onClick =  onDismissRequest,
                    shape = RoundedCornerShape(4.dp)
                ) {Text("Return")}
            }
        }
    }
}

@Composable
fun ScheduleDaySelector(viewModel: TocViewModel){

    val isPortrait = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT

    var showDayRenameDialog by remember{mutableStateOf(false)}

    var scheduleNavSelector by remember{viewModel.scheduleNavSelector}
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()

    val labels = listOf(
        "Today's Events",
        appSettings.label1,
        appSettings.label2,
        appSettings.label3,
        appSettings.label4,
        appSettings.label5,
        appSettings.label6,
        appSettings.label7,
    )

    if(showDayRenameDialog){
        DayRenameDialog(viewModel){showDayRenameDialog = false}
    }

    FlowRow(
        modifier = Modifier.padding(end = 10.dp),
        maxItemsInEachRow = if(isPortrait){4}else{10},
        verticalArrangement = Arrangement.spacedBy((-8).dp)
    ){
        //creates a button for current day + each day of the week, and gives them a scheduleNavSelector value 0 though 7
        labels.forEachIndexed{ index, label ->
            OutlinedButton(
                modifier = Modifier.weight(if(index == 0){1.5f}else{1f})
                    ,
                onClick = {scheduleNavSelector = index},
                colors = ButtonDefaults.buttonColors(containerColor = Color(if(scheduleNavSelector == index){0xff005ed1}else{0xff4f6178})),
                border = BorderStroke(2.dp, if(scheduleNavSelector == index){Color.LightGray}else{Color.DarkGray}),
                shape = RoundedCornerShape(4.dp),
                contentPadding = PaddingValues(horizontal = 0.dp)
            ){
                Text(label, modifier = Modifier.pointerInput(Unit){
                    detectTapGestures(
                        onLongPress = {
                            scheduleNavSelector = index
                            showDayRenameDialog = !showDayRenameDialog
                        },
                        onTap = {scheduleNavSelector = index }
                    )})
            }
        }
    }
}

@Composable
fun DayRenameDialog(viewModel: TocViewModel, onDismissRequest: ()-> Unit){

    val maxCharacters = 10

    val day by remember{viewModel.scheduleNavSelector}
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()

    var dayName by remember{mutableStateOf(
        when(day){
            1 -> appSettings.label1
            2 -> appSettings.label2
            3 -> appSettings.label3
            4 -> appSettings.label4
            5 -> appSettings.label5
            6 -> appSettings.label6
            7 -> appSettings.label7
            else -> "error"
        }
    )}

    Dialog(onDismissRequest = onDismissRequest){
        Card(modifier = Modifier
            .padding(20.dp)){
            Column(){
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    value = dayName,
                    onValueChange = {
                        if (it.length <= maxCharacters){dayName = it}
                        when(day){
                            1 -> viewModel.updateAppSettings(appSettings.copy(label1 = dayName))
                            2 -> viewModel.updateAppSettings(appSettings.copy(label2 = dayName))
                            3 -> viewModel.updateAppSettings(appSettings.copy(label3 = dayName))
                            4 -> viewModel.updateAppSettings(appSettings.copy(label4 = dayName))
                            5 -> viewModel.updateAppSettings(appSettings.copy(label5 = dayName))
                            6 -> viewModel.updateAppSettings(appSettings.copy(label6 = dayName))
                            7 -> viewModel.updateAppSettings(appSettings.copy(label7 = dayName))
                            else -> "error"
                        }
                    },
                    label = {Text("Day Label")}
                )
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    onClick =  onDismissRequest,
                    shape = RoundedCornerShape(4.dp)
                ) {Text("Return")}
            }
        }
    }
}