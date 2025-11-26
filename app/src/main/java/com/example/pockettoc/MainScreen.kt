/**
 * MainScreen Composable and related
 *      - displays Emergency Navigation buttons and Event Completion buttons
 *
 * PocketTOC App
 * Alexander Alling
 */

package com.example.pockettoc

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.location.Location
import android.os.Looper
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.delay
import java.time.Instant
import java.util.Locale
import kotlin.math.min

@SuppressLint("MissingPermission")
@Composable
fun MainScreen(modifier: Modifier = Modifier, viewModel: TocViewModel){

    val activity = LocalActivity.current as Activity

    DisposableEffect(Unit) {
        val originalOrientation = activity.requestedOrientation
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE

        onDispose {
            // restore the original orientation
            activity.requestedOrientation = originalOrientation
        }
    }

    LocationUpdater(viewModel)

    Card(
        modifier = Modifier.padding(end = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary)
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
                    TimeCard(Modifier.weight(0.5f).fillMaxWidth().padding(2.dp), viewModel)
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
fun TimeCard(modifier: Modifier = Modifier, viewModel: TocViewModel){

    val tablet = isTablet()

    var currentTime by remember { mutableStateOf(Instant.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = Instant.now()
            delay(1000)
        }
    }

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiary)
    ){
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center){
            Text(viewModel.formatDateAndTime(currentTime), fontSize = if(tablet){21.sp}else{14.sp})
        }
    }
}

@Composable
fun LocationCard(modifier: Modifier = Modifier, viewModel: TocViewModel){

    val tablet = isTablet()
    val location = viewModel.location.collectAsState()

    Card(modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiary)){
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center){
            Text("${String.format(Locale.US, "%.5f", location.value.latitude)} ${String.format(Locale.US, "%.5f", location.value.longitude)}", fontSize = if(tablet){21.sp}else{14.sp})
        }
    }
}

@Composable
fun EmergencyServiceNavigationBlock(modifier: Modifier = Modifier, viewModel: TocViewModel, serviceType: Int){

    val tablet = isTablet()

    val location by viewModel.location.collectAsState()
    val baseLocation by viewModel.baseLocation.collectAsState()
    val serviceLocation = viewModel.emergencyLocations[serviceType]
    val distanceToServiceLocation = floatArrayOf(0f,0f,0f)
    Location.distanceBetween(location.latitude, location.longitude, serviceLocation.location.latitude, serviceLocation.location.longitude, distanceToServiceLocation)
    val distanceInMiles = if(location.latitude != 0.0){
        "%.2f".format(distanceToServiceLocation[0]*0.00062137)
    } else {
        "\n[CALCULATING]"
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

    Card(
        modifier = modifier.fillMaxSize(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiary)
    ){
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ){
            Spacer(modifier = Modifier.weight(1f))

            Button(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp).weight(2f), //.height(70.dp),
                onClick = {context.startActivity(intent)},
                colors = ButtonDefaults.buttonColors(containerColor = buttonColor, contentColor = textColor),
                shape = RoundedCornerShape(10.dp)
            ) {Text(text = serviceText, fontSize = if(tablet){40.sp}else{20.sp})}
            Text("Navigate to:", fontSize = if(tablet){28.sp}else{14.sp})
            Text(serviceLocation.name, fontWeight = FontWeight.Bold, fontSize = if(tablet){28.sp}else{14.sp})
            Text("Distance: $distanceInMiles Miles", fontSize = if(tablet){28.sp}else{14.sp})

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun ScheduledStopCard(modifier: Modifier = Modifier, viewModel: TocViewModel){

    val tablet = isTablet()

    val currentSecurityEvents by viewModel.currentSecurityEvents.collectAsState()
    val location by viewModel.location.collectAsState()
    val firstNonCompletedIndex = currentSecurityEvents.indexOfFirst{ !it.completed }
    val firstNonCompleted: SecurityEvent? = currentSecurityEvents.firstOrNull{!it.completed}

    val markFirstNonCompletedSecurityEvent = {
        val newList: List<SecurityEvent> = if (firstNonCompletedIndex != -1) {
            currentSecurityEvents.mapIndexed { index, event ->
                if (index == firstNonCompletedIndex) {
                    event.copy(completed = true, timeCompleted = Instant.now(), gpsStamp = location)}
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
                Text("Next Scheduled Event:", fontSize = if(tablet){18.sp}else{12.sp}, fontWeight = FontWeight.Normal, lineHeight = 12.sp, color = Color.White)
                Text("${firstNonCompleted?.name?.let{it.substring(0,min(it.length,21))}}", fontSize = if(tablet){27.sp}else{18.sp}, fontWeight = FontWeight.ExtraBold, lineHeight = 12.sp, color = Color.White)
                Text("Mark Event as Completed", fontSize = if(tablet){24.sp}else{16.sp}, color = Color.White)
            }
        } else {
            Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center){
                Text("All Scheduled Events Completed", fontSize = if(tablet){21.sp}else{14.sp}, fontWeight = FontWeight.ExtraBold, color = Color.White)
            }
        }
    }

    Card(
        modifier = modifier.fillMaxSize(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiary)
    ){

        Box(Modifier.fillMaxWidth()){

            Column(){
                Spacer(modifier = Modifier.padding(6.dp))

                Button(
                    modifier = Modifier.fillMaxWidth().height(if(tablet){140.dp}else{70.dp}).padding(horizontal = 4.dp),
                    onClick = markFirstNonCompletedSecurityEvent,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(if(firstNonCompletedIndex != -1){0xff06a600}else{0xff023d00})),
                    shape = RoundedCornerShape(4.dp),
                    contentPadding = PaddingValues(horizontal = 0.dp)
                ) {buttonText()}

                Spacer(Modifier.weight(1f))

                Row(){
                    Button(
                        modifier = Modifier.fillMaxWidth().height(if(tablet){60.dp}else{40.dp}).padding(horizontal = 4.dp).weight(2f),
                        onClick = {viewModel.navSelector.intValue = 2},
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(horizontal = 0.dp)
                    ) {Text("Configure", color = Color.White, fontSize = if(tablet){28.sp}else{14.sp})}

                    Spacer(modifier = Modifier.weight(.5f))

                    Button(
                        modifier = Modifier.fillMaxWidth().height(if(tablet){60.dp}else{40.dp}).padding(horizontal = 4.dp).weight(1.5f),
                        onClick = undo,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(horizontal = 0.dp)
                    ) {Text("↩\uFE0F Undo", color = Color.White, fontSize = if(tablet){28.sp}else{14.sp})}

                }

                Spacer(Modifier.weight(1f))

            }
        }
    }
}

@Composable
fun AnomalyCard(modifier: Modifier = Modifier, viewModel: TocViewModel){

    val tablet = isTablet()

    val currentSecurityEvents by viewModel.currentSecurityEvents.collectAsState()
    val location by viewModel.location.collectAsState()
    val firstNonCompletedIndex = currentSecurityEvents.indexOfFirst{ !it.completed }

    val insertAnomalyEvent = {
        val newList = mutableListOf(*currentSecurityEvents.toTypedArray())
        val insertionIndex = if(firstNonCompletedIndex == -1 && currentSecurityEvents.isEmpty()){
            0
        } else if(firstNonCompletedIndex == -1){
            currentSecurityEvents.size
        } else {
            firstNonCompletedIndex
        }
        newList.add(index = insertionIndex, element = SecurityEvent(name = "UNEXPECTED ARRIVAL", eventPriority = EventPriority.ANOMALY, completed = true, timeCompleted = Instant.now(), gpsStamp = location))
        newList.add(index = insertionIndex + 1, element = SecurityEvent(name = "UNEXPECTED DEPARTURE"))

        viewModel.updateCurrentSecurityEvents(newList)
    }

    Card(
        modifier = modifier.fillMaxSize(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiary)
    ){

        Spacer(Modifier.padding(6.dp))

        Button(
            modifier = Modifier.fillMaxWidth().height(if(tablet){140.dp}else{70.dp}).padding(horizontal = 4.dp),
            onClick = insertAnomalyEvent,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xfffcba03)),
            shape = RoundedCornerShape(4.dp)
        ) {Text("Timestamp Anomaly", fontSize = if(tablet){36.sp}else{18.sp}, fontWeight = FontWeight.ExtraBold, color = Color.White)}
    }
}

@Composable
fun IncidentCard(modifier: Modifier = Modifier, viewModel: TocViewModel){

    val tablet = isTablet()

    val currentSecurityEvents by viewModel.currentSecurityEvents.collectAsState()
    val location by viewModel.location.collectAsState()
    val firstNonCompletedIndex = currentSecurityEvents.indexOfFirst{ !it.completed }

    val insertIncidentEvent = {
        val newList = mutableListOf(*currentSecurityEvents.toTypedArray())
        val insertionIndex = if(firstNonCompletedIndex == -1 && currentSecurityEvents.isEmpty()){
            0
        } else if(firstNonCompletedIndex == -1){
            currentSecurityEvents.size
        } else {
            firstNonCompletedIndex
        }
        newList.add(index = insertionIndex, element = SecurityEvent(name = "INCIDENT", eventPriority = EventPriority.INCIDENT, completed = true, timeCompleted = Instant.now(), gpsStamp = location))

        viewModel.updateCurrentSecurityEvents(newList)
    }

    Card(
        modifier = modifier.fillMaxSize(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiary)
    ){

        Spacer(Modifier.padding(6.dp))

        Button(
            modifier = Modifier.fillMaxWidth().height(if(tablet){140.dp}else{70.dp}).padding(horizontal = 4.dp),
            onClick = insertIncidentEvent,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
            shape = RoundedCornerShape(4.dp)
        ) {Text("Timestamp Incident", fontSize = if(tablet){36.sp}else{18.sp}, fontWeight = FontWeight.ExtraBold, color = Color.White)}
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
fun isTablet(): Boolean {
    val configuration = LocalConfiguration.current
    return if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
        configuration.screenWidthDp > 840
    } else {
        configuration.screenWidthDp > 600
    }
}