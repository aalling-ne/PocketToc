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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@Composable
fun SettingsScreen(viewModel: TocViewModel){
    val isPortrait = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isPortrait) {
            Column() {
                LabelSettings(Modifier, viewModel)
                Spacer(Modifier.padding(10.dp))
                UserSettings(Modifier, viewModel)
            }
        } else {
            Row() {
                LabelSettings(Modifier.weight(1f), viewModel)
                UserSettings(Modifier.weight(1.7f), viewModel)
            }
        }
        Spacer(Modifier.weight(1f))
    }
}

@Composable
fun LabelSettings(modifier: Modifier = Modifier, viewModel: TocViewModel){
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

    Column(modifier.padding(end = 10.dp)){
        Text(
            "App Settings",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {editLabels = !editLabels},
            shape = RoundedCornerShape(4.dp),
        ){Text(if(!editLabels){"Edit Day Labels"}else{"Stop Editing Labels"})}

        Row(Modifier.fillMaxWidth()){

            val textMod = Modifier.fillMaxWidth().padding(2.dp)
            Column(Modifier.weight(1f)){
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
            }

            Column(Modifier.weight(1f)){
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
}

@Composable
fun UserSettings(modifier: Modifier = Modifier, viewModel: TocViewModel){
    val appSettings by viewModel.appSettings.collectAsState()
    var editEmail by remember{mutableStateOf(false)}
    var email by remember{mutableStateOf(appSettings.defaultEmail)}
    val portrait = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT
    var showDeleteAllHistoricalEventsDialog by remember{mutableStateOf(false)}

    val changeTheme: (String)->Unit = { currentTheme ->
        if(currentTheme == "dark"){
            viewModel.updateAppSettings(appSettings.copy(theme = "light"))
        } else {
            viewModel.updateAppSettings(appSettings.copy(theme = "dark"))
        }
    }

    if (showDeleteAllHistoricalEventsDialog){
        DeleteAllHistoricalDataDialog(onDismissRequest = {showDeleteAllHistoricalEventsDialog = false}, viewModel = viewModel)
    }

    Column(modifier = modifier.fillMaxHeight().padding(end = 10.dp), verticalArrangement = Arrangement.spacedBy(0.dp)){

        val emailContent = @Composable {
            Button(
                modifier = if(!portrait){Modifier.weight(1f).height(56.dp)}else{Modifier.fillMaxWidth()},
                onClick = {editEmail = !editEmail},
                shape = RoundedCornerShape(4.dp),
                contentPadding = PaddingValues(horizontal = 0.dp)
            ){Text(if(!editEmail){"Edit Default Email"}else{"Set Default Email"})}

            TextField(
                modifier = if(!portrait){Modifier.weight(2f)}else{Modifier.fillMaxWidth()},
                enabled = editEmail,
                value = email,
                onValueChange = {
                    email = it
                    viewModel.updateAppSettings(appSettings.copy(defaultEmail = email))
                },
            )
        }

        if(portrait){
            Column(){
                emailContent()
            }
        } else {
            Row(){
                emailContent()
            }
        }

        Spacer(Modifier.padding(1.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {changeTheme(appSettings.theme)},
            shape = RoundedCornerShape(4.dp),
            contentPadding = PaddingValues(horizontal = 0.dp)
        ){Text(if(appSettings.theme == "dark"){"Change to Light Theme"}else{"Change to Dark Theme"})}

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {viewModel.updateAppSettings(appSettings.copy(displayNotes = !appSettings.displayNotes))},
            shape = RoundedCornerShape(4.dp),
            contentPadding = PaddingValues(horizontal = 0.dp)
        ){Text(if(appSettings.displayNotes == false){"Display Notes on Schedule Screen"}else{"Hide Notes on Schedule Screen"})}

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {viewModel.updateAppSettings(appSettings.copy(exportWithAttachment = !appSettings.exportWithAttachment))},
            shape = RoundedCornerShape(4.dp),
            contentPadding = PaddingValues(horizontal = 0.dp)
        ){Text(if(appSettings.exportWithAttachment == false){"Export Reports with Attachment"}else{"Don't Export Reports with Attachment"})}

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {viewModel.updateAppSettings(appSettings.copy(exportOnCompleteDay = !appSettings.exportOnCompleteDay))},
            shape = RoundedCornerShape(4.dp),
            contentPadding = PaddingValues(horizontal = 0.dp)
        ){Text(if(appSettings.exportOnCompleteDay == false){"Export On Completing Day"}else{"Don't Export on Completing Day"})}

        Spacer(Modifier.weight(1f))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {showDeleteAllHistoricalEventsDialog = true},
            shape = RoundedCornerShape(4.dp),
            contentPadding = PaddingValues(horizontal = 0.dp)
        ){Text("Delete All Historical Data ⚠\uFE0FPERMANENTLY⚠\uFE0F")}

        Spacer(Modifier.weight(0.2f))
    }
}

@Composable
fun DeleteAllHistoricalDataDialog(onDismissRequest: ()-> Unit, viewModel: TocViewModel){

    Dialog(onDismissRequest = onDismissRequest){
        Card(modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp)){

            Text(modifier = Modifier.padding(10.dp), text = "Are you sure you would like to delete all historical event data? This action cannot be undone.")

            Button(
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                onClick = {viewModel.deleteAllHistoricalEvents(); onDismissRequest()},
                shape = RoundedCornerShape(4.dp),
                contentPadding = PaddingValues(horizontal = 0.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xff4d0000))
            ){Text(textAlign = TextAlign.Center, text = "Yes, Delete All Historical Data ⚠\uFE0FPERMANENTLY⚠\uFE0F")}

            Button(
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                onClick = {onDismissRequest()},
                shape = RoundedCornerShape(4.dp),
                contentPadding = PaddingValues(horizontal = 0.dp)
            ){Text("No, Return without Deleting")}

        }
    }
}