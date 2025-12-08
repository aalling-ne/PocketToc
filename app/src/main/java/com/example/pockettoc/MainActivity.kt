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
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pockettoc.ui.theme.PocketTOCTheme
import dev.jianastrero.compose_permissions.composePermission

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

    val tablet = isTablet()
    val spacerModifier = if(tablet){ Modifier.padding(20.dp) } else {Modifier.padding(6.dp)}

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
                        .width(if(tablet){80.dp}else{60.dp})
                        .background(Color.DarkGray)
                        .padding(horizontal = 0.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    IconButton(onClick = {navSelector = 1}, modifier = Modifier.fillMaxWidth(0.8f)) {
                        Icon(
                            Icons.Default.Home,
                            contentDescription = "icon",
                            tint = Color.White,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(spacerModifier)

                    IconButton(onClick = {navSelector = 2}, modifier = Modifier.fillMaxWidth(0.8f)) {
                        Icon(
                            Icons.Default.DateRange,
                            contentDescription = "icon",
                            tint = Color.White,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(spacerModifier)

                    IconButton(onClick = {navSelector = 3}, modifier = Modifier.fillMaxWidth(0.8f)) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = "icon",
                            tint = Color.White,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(spacerModifier)

                    IconButton(onClick = {navSelector = 4}, modifier = Modifier.fillMaxWidth(0.8f)) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "icon",
                            tint = Color.White,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(Modifier.weight(1f))

                    Column(horizontalAlignment = Alignment.CenterHorizontally){
                        Text("Pocket", fontSize = if(tablet){24.sp}else{16.sp}, style = TextStyle(lineHeight = 1.em, color = Color.White))
                        Text("TOC", fontSize = if(tablet){38.sp}else{25.5.sp}, style = TextStyle(lineHeight = 1.em, color = Color.White))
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
fun isTablet(): Boolean {
    val configuration = LocalConfiguration.current
    return if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
        configuration.screenWidthDp > 840
    } else {
        configuration.screenWidthDp > 600
    }
}