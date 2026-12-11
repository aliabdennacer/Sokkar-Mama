package com.sokkarmama.app

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sokkarmama.app.data.Category
import com.sokkarmama.app.data.Foods
import com.sokkarmama.app.data.Store
import com.sokkarmama.app.reminders.Reminders
import com.sokkarmama.app.screens.FamilyScreen
import com.sokkarmama.app.screens.FoodRulesScreen
import com.sokkarmama.app.screens.HealthSettingsScreen
import com.sokkarmama.app.screens.HomeScreenSettingsScreen
import com.sokkarmama.app.screens.MedicinesScreen
import com.sokkarmama.app.screens.ReportScreen
import com.sokkarmama.app.screens.GiResultScreen
import com.sokkarmama.app.screens.GiSearchScreen
import com.sokkarmama.app.screens.GlucoseScreen
import com.sokkarmama.app.screens.HabitsScreen
import com.sokkarmama.app.screens.HomeScreen
import com.sokkarmama.app.screens.ListenScreen
import com.sokkarmama.app.screens.LowSugarScreen
import com.sokkarmama.app.screens.MedicineEditScreen
import com.sokkarmama.app.screens.MedicineScreen
import com.sokkarmama.app.screens.NotUnderstoodScreen
import com.sokkarmama.app.screens.PinScreen
import com.sokkarmama.app.screens.RecipesScreen
import com.sokkarmama.app.screens.SettingsScreen
import com.sokkarmama.app.screens.TeaScreen
import com.sokkarmama.app.screens.VerdictScreen
import com.sokkarmama.app.screens.VoiceResultsScreen
import com.sokkarmama.app.screens.VoiceTestScreen
import com.sokkarmama.app.screens.WeekScreen
import com.sokkarmama.app.screens.WelcomeScreen
import com.sokkarmama.app.ui.SokkarTheme
import com.sokkarmama.app.voice.Speaker

class MainActivity : ComponentActivity() {
    /** Set when the app is opened from a medicine reminder: (medicineId, time). */
    private val openMedicine = mutableStateOf<Pair<String, String>?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Store.init(this)
        Speaker.init(this)
        Reminders.createChannel(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }
        readReminder(intent)
        setContent { SokkarApp(openMedicine) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        readReminder(intent)
    }

    private fun readReminder(intent: Intent?) {
        val med = intent?.getStringExtra("med") ?: return
        openMedicine.value = med to (intent.getStringExtra("time") ?: "")
    }
}

private fun enc(s: String) = Uri.encode(s.ifBlank { "-" })
private fun dec(s: String?) = (s ?: "").let { if (it == "-") "" else Uri.decode(it) }

@Composable
fun SokkarApp(openMedicine: MutableState<Pair<String, String>?>) {
    val data by Store.data.collectAsState()
    val nav = rememberNavController()
    val start = remember { if (Store.data.value.onboarded) "home" else "welcome" }
    val permissions = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }

    LaunchedEffect(openMedicine.value) {
        val m = openMedicine.value ?: return@LaunchedEffect
        nav.navigate("medicine/${enc(m.first)}/${enc(m.second)}")
        openMedicine.value = null
    }

    val base = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(base.density, base.fontScale * data.textScale)) {
        SokkarTheme {
            NavHost(nav, startDestination = start) {
                composable("welcome") {
                    WelcomeScreen(onStart = {
                        val list = mutableListOf(Manifest.permission.RECORD_AUDIO)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) list += Manifest.permission.POST_NOTIFICATIONS
                        permissions.launch(list.toTypedArray())
                        nav.navigate("voicetest")
                    })
                }
                composable("voicetest") {
                    VoiceTestScreen(onBack = { nav.popBackStack() }, onDone = { nav.navigate("voiceresults") })
                }
                composable("voiceresults") {
                    VoiceResultsScreen(onBack = { nav.popBackStack() }, onContinue = { nav.navigate("pin") })
                }
                composable("home") {
                    HomeScreen(
                        onAsk = { nav.navigate("listen/ask") },
                        onMedicine = { id, t -> nav.navigate("medicine/${enc(id)}/${enc(t)}") },
                        onGlucose = { nav.navigate("glucose") },
                        onWeek = { nav.navigate("week") },
                        onHabits = { nav.navigate("habits") },
                        onFoods = { nav.navigate("gi/FRUIT") },
                        onHelp = { nav.navigate("low") },
                        onCaregiver = { nav.navigate("pin") }
                    )
                }
                composable("listen/{mode}") { entry ->
                    val mode = entry.arguments?.getString("mode") ?: "ask"
                    ListenScreen(
                        onCancel = { nav.popBackStack() },
                        onFound = { food, heard ->
                            val route = if (mode == "gi") "food/${food.id}" else "verdict/${food.id}/${enc(heard)}"
                            nav.navigate(route) { popUpTo("listen/{mode}") { inclusive = true } }
                        },
                        onNotFound = { heard ->
                            nav.navigate("notunderstood/${enc(heard)}") { popUpTo("listen/{mode}") { inclusive = true } }
                        }
                    )
                }
                composable("verdict/{id}/{heard}") { entry ->
                    val food = Foods.byId(entry.arguments?.getString("id") ?: "")
                    if (food == null) nav.popBackStack()
                    else VerdictScreen(food, dec(entry.arguments?.getString("heard")),
                        onBack = { nav.popBackStack() },
                        onAgain = { nav.navigate("listen/ask") { popUpTo("verdict/{id}/{heard}") { inclusive = true } } })
                }
                composable("notunderstood/{heard}") { entry ->
                    NotUnderstoodScreen(
                        heard = dec(entry.arguments?.getString("heard")),
                        onBack = { nav.popBackStack() },
                        onRetry = { nav.navigate("listen/ask") { popUpTo("notunderstood/{heard}") { inclusive = true } } },
                        onPick = { id -> nav.navigate("verdict/$id/-") },
                        onFruits = { nav.navigate("gi/FRUIT") }
                    )
                }
                composable("medicine/{id}/{time}") { entry ->
                    MedicineScreen(dec(entry.arguments?.getString("id")), dec(entry.arguments?.getString("time")), onDone = { goHome(nav) })
                }
                composable("glucose") { GlucoseScreen(onBack = { nav.popBackStack() }, onLow = { nav.navigate("low") { popUpTo("glucose") { inclusive = true } } }) }
                composable("low") { LowSugarScreen(onDone = { goHome(nav) }) }
                composable("week") { WeekScreen(onBack = { nav.popBackStack() }) }
                composable("habits") { HabitsScreen(onBack = { nav.popBackStack() }, onTea = { nav.navigate("tea") }, onRecipes = { nav.navigate("recipes") }) }
                composable("tea") { TeaScreen(onBack = { nav.popBackStack() }) }
                composable("recipes") { RecipesScreen(onBack = { nav.popBackStack() }) }
                composable("gi/{cat}") { entry ->
                    val cat = runCatching { Category.valueOf(entry.arguments?.getString("cat") ?: "FRUIT") }.getOrDefault(Category.FRUIT)
                    GiSearchScreen(cat, onBack = { nav.popBackStack() }, onVoice = { nav.navigate("listen/gi") }, onOpen = { nav.navigate("food/${it.id}") })
                }
                composable("food/{id}") { entry ->
                    val food = Foods.byId(entry.arguments?.getString("id") ?: "")
                    if (food == null) nav.popBackStack()
                    else GiResultScreen(food, onBack = { nav.popBackStack() }, onAnother = { nav.navigate("listen/gi") { popUpTo("food/{id}") { inclusive = true } } })
                }
                composable("pin") {
                    PinScreen(onCancel = { nav.popBackStack() }, onUnlocked = { nav.navigate("settings") { popUpTo("pin") { inclusive = true } } })
                }
                composable("settings") {
                    SettingsScreen(
                        onLock = { goHome(nav) },
                        onHealth = { nav.navigate("set/health") },
                        onMedicines = { nav.navigate("set/medicines") },
                        onFoodRules = { nav.navigate("set/food") },
                        onFamily = { nav.navigate("family") },
                        onVoiceTest = { nav.navigate("voicetest") },
                        onHomeScreen = { nav.navigate("set/home") },
                        onReport = { nav.navigate("set/report") }
                    )
                }
                composable("set/health") { HealthSettingsScreen(onBack = { nav.popBackStack() }) }
                composable("set/medicines") { MedicinesScreen(onBack = { nav.popBackStack() }, onEdit = { nav.navigate("mededit/$it") }) }
                composable("set/food") { FoodRulesScreen(onBack = { nav.popBackStack() }) }
                composable("set/home") { HomeScreenSettingsScreen(onBack = { nav.popBackStack() }) }
                composable("set/report") { ReportScreen(onBack = { nav.popBackStack() }) }
                composable("mededit/{id}") { entry ->
                    MedicineEditScreen(entry.arguments?.getString("id") ?: "new", onDone = { nav.popBackStack() })
                }
                composable("family") { FamilyScreen(onBack = { nav.popBackStack() }) }
            }
        }
    }
}

private fun goHome(nav: NavHostController) {
    nav.navigate("home") { popUpTo(0) { inclusive = true } }
}
