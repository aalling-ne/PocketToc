/**
 * SettingsScreen Composable and related
 *      - displays app level settings
 *
 * PocketTOC App
 * Alexander Alling
 */

package com.example.pockettoc

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowColumn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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

        Button(
            modifier = Modifier.width(250.dp),
            onClick = {changeTheme(appSettings.theme)},
            shape = RoundedCornerShape(4.dp),
        ){Text(if(appSettings.theme == "dark"){"Change to Light Theme"}else{"Change to Dark Theme"})}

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