package com.example.composepractice

import android.os.Bundle
import android.service.autofill.UserData
import android.widget.TabHost
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration.Indefinite
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.composepractice.settings.SettingsScreen
import com.example.composepractice.ui.theme.ComposePracticeTheme
import com.example.core.networkmonitor.NetworkMonitor
import com.example.core.timezonemonitor.TimezoneMonitor
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.datetime.TimeZone
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var networkMonitor: NetworkMonitor

    @Inject
    lateinit var timezoneMonitor: TimezoneMonitor

    val mainViewModel = viewModels<MainViewModel>()
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val userData = mainViewModel.value.userData.collectAsStateWithLifecycle()
            val isNetworkAvailable = networkMonitor.isOnline.collectAsStateWithLifecycle(false)
            val timezone =
                timezoneMonitor.currentTimezone.collectAsStateWithLifecycle(TimeZone.currentSystemDefault())
            val isSystemInDarkTheme = isSystemInDarkTheme()
            val isDarkModeEnabled = remember { mutableStateOf(isSystemInDarkTheme) }
            val navController = rememberNavController()
            ComposePracticeTheme(darkTheme = isDarkModeEnabled.value) {
                val snackbarHostState = remember { SnackbarHostState() }
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = { SnackbarHost(snackbarHostState) }, floatingActionButton = {
                        FloatingActionButton(
                            onClick = {},
                            containerColor = MaterialTheme.colorScheme.primary,
                            shape = CircleShape
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add",
                                tint = Color.White,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }, bottomBar = { MyNavigationBar(navController) }) { innerPadding ->


                    LaunchedEffect(isNetworkAvailable.value) {
                        if (!isNetworkAvailable.value) {
                            snackbarHostState.showSnackbar(
                                "Network available: ${isNetworkAvailable.value}",
                                duration = Indefinite
                            )
                        }
                    }
                    MainScreen(
                        innerPadding = innerPadding,
                        userData = userData.value,
                        mainViewModel = mainViewModel.value,
                        isNetworkAvailable = isNetworkAvailable.value,
                        timezone = timezone.value,
                        isDarkModeEnabled = isDarkModeEnabled,
                        onDarkThemeChange = {
                            isDarkModeEnabled.value = !isDarkModeEnabled.value
                        },
                        navController
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(
    name: String,
    modifier: Modifier = Modifier,
    mainViewModel: MainViewModel,
    isNetworkAvailable: Boolean,
    timezone: TimeZone,
    isDarkModeEnabled: Boolean,
    onDarkThemeChange: () -> Unit,
    onSettingsTapped: () -> Unit
) {
    Column {
        Text(
            text = "Hello $name!, network available: $isNetworkAvailable , timezone: $timezone",
            modifier = modifier
        )
        Button(onClick = {
            mainViewModel.fetchUserData("12345")
        }) {
            Text(text = "Fetch User Data")
        }
        Button(onClick = { onSettingsTapped.invoke() }) {
            Text(text = "Settings")
        }
    }

//    SettingsScreen(isDarkModeEnabled, onDarkThemeChange)
}

@Composable
fun MainScreen(
    innerPadding: PaddingValues,
    userData: String,
    mainViewModel: MainViewModel,
    isNetworkAvailable: Boolean,
    timezone: TimeZone,
    isDarkModeEnabled: MutableState<Boolean>,
    onDarkThemeChange: () -> Unit,
    navController: NavHostController
) {
    NavHost(navController, startDestination = "main") {
        // Define your navigation graph here
        composable("main") {
            Greeting(
                name = userData,
                modifier = Modifier.padding(innerPadding),
                mainViewModel,
                isNetworkAvailable = isNetworkAvailable,
                timezone = timezone,
                isDarkModeEnabled.value,
                {
                    isDarkModeEnabled.value = !isDarkModeEnabled.value
                },
                onSettingsTapped = {
                    navController.navigate("settings")
                }
            )
        }
        composable("settings") {
            SettingsScreen(
                isDarkModeEnabled = isDarkModeEnabled.value,
                onDarkThemeChange = onDarkThemeChange,
                true,
                onSettingsDissmissed = {
                    navController.popBackStack("main", inclusive = false, saveState = true)
                }
            )
        }
    }
}

//@Preview(showBackground = true)
@Composable
fun MyNavigationBar(navController: NavController) {
    MaterialTheme {
        NavigationBar {
            NavigationBarItem(
                selected = true,
                onClick = { navController.navigate("main") },
                icon = { Icon(Icons.Default.Add, contentDescription = "Add") },
                label = { Text("Add") }
            )
            NavigationBarItem(
                selected = false,
                onClick = { navController.navigate("settings") },
                icon = { Icon(Icons.Default.Add, contentDescription = "Settings") },
                label = { Text("Settings") }
            )
        }
    }
}

//@Preview(showBackground = true)
//@Composable
//fun GreetingPreview() {
//    ComposePracticeTheme {
//        Greeting("Android")
//    }
//}