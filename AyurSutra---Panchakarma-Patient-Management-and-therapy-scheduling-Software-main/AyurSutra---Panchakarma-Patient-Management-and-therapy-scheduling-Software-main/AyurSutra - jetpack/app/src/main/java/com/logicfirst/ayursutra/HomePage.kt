package com.logicfirst.ayursutra

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.GenerateContentResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

import java.text.SimpleDateFormat
import java.util.*
import kotlin.random.Random
import kotlinx.coroutines.delay

// Primary Colors
          // Light gray for progress tracks
val DarkGray = Color(0xFF9E9E9E)           // Medium gray

// Status Colors
val LightRed = Color(0xFFFFCDD2)           // Light red for notifications
val Gold = Color(0xFFFFC107)               // Gold for highlights
val Orange = Color(0xFFFF9800)             // Orange for statistics

// Dosha Colors
val VataColor = Color(0xFF8E24AA)          // Purple for Vata dosha
val PittaColor = Color(0xFFF44336)         // Red for Pitta dosha
val KaphaColor = Color(0xFF2196F3)         // Blue for Kapha dosha

// Semantic Colors
val SuccessGreen = Color(0xFF4CAF50)       // Success states (same as PrimaryGreen)
val WarningAmber = Color(0xFFFFC107)       // Warning states (same as Gold)
val ErrorRed = Color(0xFFF44336)           // Error states (same as PittaColor)
val InfoBlue = Color(0xFF2196F3)           // Information states (same as KaphaColor)

// Chat Colors
val UserMessageGreen = PrimaryGreen        // User chat bubbles
val AIMessageWhite = White                 // AI chat bubbles
val ChatTimestampGray = Color(0xFF757575)  // Chat timestamp text

// Notification Colors
val NotificationUnread = PrimaryGreen.copy(alpha = 0.1f)  // Unread notification background
val NotificationRead = White                              // Read notification background

// Border Colors
val BorderLightGray = Color(0xFFE0E0E0)    // Light borders
val BorderGreen = DarkGreen                // Green borders

// Text Colors
val TextPrimary = DarkGreen                // Primary text
val TextSecondary = Color(0xFF666666)      // Secondary text
val TextDisabled = Color(0xFF9E9E9E)       // Disabled text
val TextWhite = White                      // Text on colored backgrounds

// Background Colors
val BackgroundLight = LightGreen           // Main app background
val BackgroundWhite = White                // Card backgrounds
val BackgroundDark = DarkGreen             // Dark backgrounds

// Interactive Colors
val ButtonPrimary = PrimaryGreen           // Primary buttons
val ButtonSecondary = Color(0xFFE0E0E0)    // Secondary buttons
val ButtonDisabled = Color(0xFFBDBDBD)     // Disabled buttons

// Progress & Indicator Colors
val ProgressActive = PrimaryGreen          // Active progress
val ProgressTrack = LightGray              // Progress track
val IndicatorActive = PrimaryGreen         // Active indicators
val IndicatorInactive = Color(0xFFE0E0E0)  // Inactive indicators

// Shadow Colors
val ShadowColor = Color(0x26000000)        // Shadow color (15% opacity black)

// Gradient Colors
val GradientStart = PrimaryGreen
val GradientEnd = AccentGreen

// Status Colors for Appointments
val StatusConfirmed = PrimaryGreen
val StatusPending = Gold
val StatusCancelled = Color(0xFFF44336)
val StatusCompleted = Color(0xFF2196F3)

// Transparency Modifiers
val Alpha10 = 0.1f
val Alpha20 = 0.2f
val Alpha30 = 0.3f
val Alpha40 = 0.4f
val Alpha50 = 0.5f
val Alpha60 = 0.6f
val Alpha70 = 0.7f
val Alpha80 = 0.8f
val Alpha90 = 0.9f

// Utility extension functions for common alpha variations
fun Color.withAlpha(alpha: Float) = this.copy(alpha = alpha)

// Common alpha variations of primary colors
val PrimaryGreen10 get() = PrimaryGreen.withAlpha(0.1f)
val PrimaryGreen20 get() = PrimaryGreen.withAlpha(0.2f)
val PrimaryGreen50 get() = PrimaryGreen.withAlpha(0.5f)

val DarkGreen10 get() = DarkGreen.withAlpha(0.1f)
val DarkGreen50 get() = DarkGreen.withAlpha(0.5f)
val DarkGreen70 get() = DarkGreen.withAlpha(0.7f)
val DarkGreen80 get() = DarkGreen.withAlpha(0.8f)

// Quick reference for main color groups
object AppColors {
    // Green Theme
    val primary = PrimaryGreen
    val primaryVariant = DarkGreen
    val secondary = AccentGreen
    val background = LightGreen
    val surface = White

    // Text
    val onPrimary = White
    val onSecondary = DarkGreen
    val onBackground = DarkGreen
    val onSurface = DarkGreen

    // Status
    val success = PrimaryGreen
    val warning = Gold
    val error = PittaColor
    val info = KaphaColor
}

// Color aliases for backward compatibility
val GreenPrimary = PrimaryGreen
val GreenDark = DarkGreen
val GreenLight = LightGreen
val GreenAccent = AccentGreen

// ---- Data Models ----
data class Appointment(
    val id: String,
    val date: String,
    val time: String,
    val treatmentType: String,
    val status: String,
    val practitioner: String = "Dr. Sharma",
    val duration: String = "60 mins",
    val notes: String = ""
)

data class TimeSlot(
    val time: String,
    val isAvailable: Boolean
)

data class Notification(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: String,
    val type: NotificationType,
    val isRead: Boolean = false
)

enum class NotificationType {
    APPOINTMENT_REMINDER, TREATMENT_UPDATE, HEALTH_TIP, SYSTEM
}

data class UserProfile(
    val name: String,
    val age: Int,
    val dosha: String,
    val joinDate: String,
    val completedTreatments: Int
)

// ---- Bottom Nav Items ----
sealed class BottomNavItem(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Home : BottomNavItem("Home", Icons.Default.Home)
    object Chat : BottomNavItem("AI Chat", Icons.Default.Call)
    object Appointment : BottomNavItem("Appointments", Icons.Default.Home)
    object History : BottomNavItem("History", Icons.Default.AccountBox)
    object Profile : BottomNavItem("Profile", Icons.Default.Person)
}


// Data class for reminder notifications
data class Reminder(
    val id: String,
    val title: String,
    val message: String,
    val scheduledTime: String, // Format: "HH:mm"
    val yesResponse: String,
    val noResponse: String,
    val yesFollowUp: Reminder? = null,
    val noFollowUp: Reminder? = null,
    var isCompleted: Boolean = false
)

// Notification Manager Composable
@Composable
fun ReminderNotificationSystem() {
    var activeReminder by remember { mutableStateOf<Reminder?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    var reminderHistory by remember { mutableStateOf<List<Reminder>>(emptyList()) }

    // Sample reminders for demo
    val demoReminders = remember {
        listOf(
            Reminder(
                id = "1",
                title = "Morning Routine",
                message = "Did you drink warm water with lemon and honey?",
                scheduledTime = "15:57",
                yesResponse = "Great! This helps stimulate digestion and detoxify your body.",
                noResponse = "Try to make it a habit. Warm water with lemon boosts metabolism.",
                yesFollowUp = Reminder(
                    id = "1a",
                    title = "Follow-up",
                    message = "Have you done your morning meditation?",
                    scheduledTime = "08:30",
                    yesResponse = "Excellent! Meditation balances your doshas.",
                    noResponse = "Even 5 minutes can make a difference for your mental health."
                )
            ),
            Reminder(
                id = "2",
                title = "Lunch Time",
                message = "Did you eat your lunch mindfully without distractions?",
                scheduledTime = "13:00",
                yesResponse = "Perfect! Mindful eating improves digestion.",
                noResponse = "Try to focus on your food. It helps in better nutrient absorption."
            ),
            Reminder(
                id = "3",
                title = "Evening Routine",
                message = "Have you practiced yoga or light exercise today?",
                scheduledTime = "18:00",
                yesResponse = "Well done! Exercise maintains dosha balance.",
                noResponse = "A short walk can also be beneficial for your health.",
                yesFollowUp = Reminder(
                    id = "3a",
                    title = "Follow-up",
                    message = "Did you do Pranayama breathing exercises?",
                    scheduledTime = "18:30",
                    yesResponse = "Excellent! Pranayama enhances life energy.",
                    noResponse = "Try deep breathing for 5 minutes before sleep."
                )
            ),
            Reminder(
                id = "4",
                title = "Bedtime",
                message = "Are you going to sleep before 10 PM?",
                scheduledTime = "21:30",
                yesResponse = "Good! Adequate sleep is crucial for body repair.",
                noResponse = "Try to maintain consistent sleep timing for better health."
            )
        )
    }

    // Check for reminders every minute
    LaunchedEffect(Unit) {
        while (true) {
            delay(60000) // Check every minute
            val currentTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

            demoReminders.forEach { reminder ->
                if (reminder.scheduledTime == currentTime && !reminder.isCompleted &&
                    !reminderHistory.any { it.id == reminder.id }) {
                    activeReminder = reminder
                    showDialog = true
                    return@forEach
                }
            }
        }
    }

    // Show the reminder dialog
    if (showDialog && activeReminder != null) {
        ReminderDialog(
            reminder = activeReminder!!,
            onYesClick = {
                // Handle yes response
                reminderHistory = reminderHistory + activeReminder!!.copy(isCompleted = true)
                showDialog = false

                // Show follow-up after delay if exists
                activeReminder?.yesFollowUp?.let { followUp ->
                    activeReminder = followUp
                    LaunchedEffect(Unit) {
                        delay(3000) // Show follow-up after 3 seconds
                        showDialog = true
                    }
                }
            },
            onNoClick = {
                // Handle no response
                reminderHistory = reminderHistory + activeReminder!!.copy(isCompleted = true)
                showDialog = false

                // Show follow-up after delay if exists
                activeReminder?.noFollowUp?.let { followUp ->
                    activeReminder = followUp
                    LaunchedEffect(Unit) {
                        delay(3000) // Show follow-up after 3 seconds
                        showDialog = true
                    }
                }
            },
            onDismiss = {
                showDialog = false
                // Mark as completed even if dismissed
                reminderHistory = reminderHistory + activeReminder!!.copy(isCompleted = true)
            }
        )
    }

    // Show reminder history (for debugging/demo purposes)
    ReminderHistory(reminderHistory)
}

@Composable
fun ReminderDialog(
    reminder: Reminder,
    onYesClick: @Composable () -> Unit,
    onNoClick: @Composable () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = "Reminder",
                        tint = PrimaryGreen,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        reminder.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreen
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Message
                Text(
                    reminder.message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = DarkGreen,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // No Button
                    Button(
                        onClick = onNoClick as () -> Unit,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LightRed,
                            contentColor = Color.Red
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "No")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("No")
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // Yes Button
                    Button(
                        onClick = onYesClick as () -> Unit,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryGreen,
                            contentColor = White
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Yes")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Yes")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Dismiss Button
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Remind me later", color = DarkGreen.copy(alpha = 0.7f))
                }
            }
        }
    }
}


@Composable
fun ReminderHistory(history: List<Reminder>) {
    // This is for demo purposes - shows the reminder history
    if (history.isNotEmpty()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = LightGreen)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Reminder History (Demo)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreen
                )
                Spacer(modifier = Modifier.height(8.dp))
                history.forEach { reminder ->
                    Text(
                        "✓ ${reminder.title} - ${reminder.scheduledTime}",
                        color = DarkGreen.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

// Enhanced version with response tracking
@Composable
fun InteractiveReminderSystem() {
    var currentReminder by remember { mutableStateOf<Reminder?>(null) }
    var showReminder by remember { mutableStateOf(false) }
    var showResponse by remember { mutableStateOf(false) }
    var responseMessage by remember { mutableStateOf("") }
    var userResponses by remember { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
    var lastTriggeredMinute by remember { mutableStateOf(-1) }

    val dailyReminders = remember {
        listOf(
            Reminder(
                id = "water",
                title = "🌅 Morning Hydration",
                message = "Did you drink warm water with lemon and honey this morning?",
                scheduledTime = "08:49", // Change this to current time + 1 minute for testing
                yesResponse = "Excellent! This helps stimulate Agni (digestive fire) and remove toxins.",
                noResponse = "No worries! Try to incorporate it tomorrow. It boosts metabolism and alkalizes the body."
            ),
            Reminder(
                id = "meditation",
                title = "🧘 Daily Meditation",
                message = "Have you practiced 10 minutes of meditation today?",
                scheduledTime = "16:05", // Stagger times for testing
                yesResponse = "Wonderful! Meditation balances Vata dosha and reduces stress.",
                noResponse = "Even 2 minutes can help. Meditation improves Ojas (vitality) and mental clarity."
            )
        )
    }

    // Fixed time checking logic
    LaunchedEffect(Unit) {
        while (true) {
            delay(10000) // Check every 10 seconds

            val currentTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            val currentMinute = Calendar.getInstance().get(Calendar.MINUTE)

            // Only trigger once per minute to avoid duplicates
            if (currentMinute != lastTriggeredMinute) {
                lastTriggeredMinute = currentMinute

                // Debug: Print current time to verify
                println("Current time: $currentTime")

                dailyReminders.forEach { reminder ->
                    if (reminder.scheduledTime == currentTime &&
                        !userResponses.containsKey(reminder.id) &&
                        currentReminder?.id != reminder.id) {

                        println("Triggering reminder: ${reminder.title}")
                        currentReminder = reminder
                        showReminder = true
                        return@forEach
                    }
                }
            }
        }
    }

    // Reminder Dialog
    if (showReminder && currentReminder != null) {
        AyurvedaReminderDialog(
            reminder = currentReminder!!,
            onYesClick = {
                userResponses = userResponses + (currentReminder!!.id to true)
                responseMessage = currentReminder!!.yesResponse
                showReminder = false
                showResponse = true
            },
            onNoClick = {
                userResponses = userResponses + (currentReminder!!.id to false)
                responseMessage = currentReminder!!.noResponse
                showReminder = false
                showResponse = true
            }
        )
    }

    // Response Dialog
    if (showResponse) {
        ResponseDialog(
            message = responseMessage,
            onOkClick = {
                showResponse = false
                currentReminder = null
            }
        )
    }

    // Debug info
    DebugReminderInfo(currentReminder, userResponses)
}

// Add this composable for debugging
@Composable
fun DebugReminderInfo(currentReminder: Reminder?, userResponses: Map<String, Boolean>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = LightGreen)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Reminder Debug Info",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = DarkGreen
            )
            Text("Current reminder: ${currentReminder?.title ?: "None"}",
                fontSize = 12.sp, color = DarkGreen)
            Text("Responses count: ${userResponses.size}",
                fontSize = 12.sp, color = DarkGreen)
            Text("Current time: ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())}",
                fontSize = 12.sp, color = DarkGreen)
        }
    }
}

// Simplified ReminderDialog without follow-ups for testing
@Composable
fun AyurvedaReminderDialog(
    reminder: Reminder,
    onYesClick: () -> Unit,
    onNoClick: () -> Unit
) {
    Dialog(onDismissRequest = onNoClick) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = White)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    reminder.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreen
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    reminder.message,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = DarkGreen
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = onNoClick,
                        colors = ButtonDefaults.buttonColors(containerColor = LightRed)
                    ) {
                        Text("No")
                    }

                    Button(
                        onClick = onYesClick,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                    ) {
                        Text("Yes")
                    }
                }
            }
        }
    }
}

// Fix the ResponseDialog parameters
@Composable
fun ResponseDialog(
    message: String,
    onOkClick: () -> Unit
) {
    Dialog(onDismissRequest = onOkClick) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = White)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    message,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onOkClick,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("OK")
                }
            }
        }
    }
}


@Composable
fun WellnessProgressTracker(responses: Map<String, Boolean>, totalReminders: Int) {
    val completedCount = responses.size
    val progress = if (totalReminders > 0) completedCount.toFloat() / totalReminders else 0f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Today's Wellness Progress",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DarkGreen
            )

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = PrimaryGreen,
                trackColor = LightGray
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "$completedCount/$totalReminders habits completed",
                color = DarkGreen.copy(alpha = 0.7f),
                fontSize = 14.sp
            )

            if (completedCount > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Great job maintaining your Ayurvedic routine!",
                    color = PrimaryGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// Usage in your main app:
@Composable
fun HomeScreenWithReminders() {
    Column(modifier = Modifier.fillMaxSize()) {
        HomeScreenContent() // Your existing home screen
        InteractiveReminderSystem() // Add the reminder system
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePage() {
    var selectedItem by remember { mutableStateOf<BottomNavItem>(BottomNavItem.Home) }
    var notifications by remember { mutableStateOf(emptyList<Notification>()) }
    var unreadCount by remember { mutableStateOf(0) }

    // Initialize notifications
    LaunchedEffect(Unit) {
        notifications = generateSampleNotifications()
        unreadCount = notifications.count { !it.isRead }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("AyurSutra", color = White, fontWeight = FontWeight.Bold)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryGreen,
                    titleContentColor = White
                ),
                actions = {
                    // Notification bell with badge
                    Box(
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .clickable {
                                selectedItem = BottomNavItem.Home
                                // Show notifications dialog
                            }
                    ) {
                        Icon(
                            Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = White
                        )
                        if (unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(LightRed)
                                    .align(Alignment.TopEnd),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    unreadCount.toString(),
                                    color = White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = White,
                modifier = Modifier
                    .height(70.dp)
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                val items = listOf(
                    BottomNavItem.Home,
                    BottomNavItem.Chat,
                    BottomNavItem.Appointment,
                    BottomNavItem.History,
                    BottomNavItem.Profile
                )
                items.forEach { item ->
                    NavigationBarItem(
                        icon = {
                            Icon(
                                item.icon,
                                contentDescription = item.label,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        label = {
                            Text(
                                item.label,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        },
                        selected = selectedItem == item,
                        onClick = { selectedItem = item },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryGreen,
                            selectedTextColor = PrimaryGreen,
                            unselectedIconColor = DarkGreen.copy(alpha = 0.6f),
                            unselectedTextColor = DarkGreen.copy(alpha = 0.6f),
                            indicatorColor = LightGreen
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(LightGreen)
        ) {
            when (selectedItem) {
                is BottomNavItem.Home -> HomeScreenContent(notifications, unreadCount)
                is BottomNavItem.Chat -> ChatScreen()
                is BottomNavItem.Appointment -> AppointmentScreen()
                is BottomNavItem.History -> HistoryScreen()
                is BottomNavItem.Profile -> ProfileScreen()
            }
        }
    }
}


@Composable
fun HomeScreenContent(notifications: List<Notification>, unreadCount: Int) {
    var currentTime by remember { mutableStateOf(getCurrentTimeGreeting()) }
    var userProfile by remember { mutableStateOf(getSampleUserProfile()) }
    var showNotifications by remember { mutableStateOf(false) }

    // Update greeting every minute
    LaunchedEffect(Unit) {
        while (true) {
            delay(60000) // Update every minute
            currentTime = getCurrentTimeGreeting()
        }
    }

    if (showNotifications) {
        NotificationsDialog(
            notifications = notifications,
            onDismiss = { showNotifications = false },
            onNotificationRead = { /* Update read status */ }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreen),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Welcome Header with Notifications
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        currentTime,
                        style = MaterialTheme.typography.titleMedium,
                        color = DarkGreen.copy(alpha = 0.7f)
                    )
                    Text(
                        userProfile.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = DarkGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Dosha: ${userProfile.dosha} • ${userProfile.completedTreatments} treatments completed",
                        style = MaterialTheme.typography.bodySmall,
                        color = DarkGreen.copy(alpha = 0.6f)
                    )
                }
                Box(
                    modifier = Modifier.clickable { showNotifications = true }
                ) {
                    Icon(
                        Icons.Default.Notifications,
                        contentDescription = "Notifications",
                        modifier = Modifier
                            .size(48.dp)
                            .padding(8.dp)
                            .clip(CircleShape)
                            .background(PrimaryGreen.copy(alpha = 0.1f))
                            .padding(8.dp),
                        tint = PrimaryGreen
                    )
                    if (unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(LightRed)
                                .align(Alignment.TopEnd),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                unreadCount.toString(),
                                color = White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        item {
            // Health Status Card
            HealthStatusCard(userProfile.dosha)
        }

        item {
            // Current Treatment Card
            CurrentTreatmentCard()
        }

        item {
            // Quick Actions Row
            Text(
                "Quick Actions",
                style = MaterialTheme.typography.titleMedium,
                color = DarkGreen,
                fontWeight = FontWeight.SemiBold
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(quickActions) { action ->
                    QuickActionCard(action)
                }
            }
        }

        item {
            // Upcoming Appointments
            UpcomingAppointmentsSection()
        }

        item {
            // Daily Tip with Interactive Features
            InteractiveDailyTip()
        }
    }
}

@Composable
fun HealthStatusCard(dosha: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Health Balance",
                    style = MaterialTheme.typography.labelMedium,
                    color = DarkGreen.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "$dosha Balanced",
                    style = MaterialTheme.typography.titleLarge,
                    color = DarkGreen,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = 0.75f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = PrimaryGreen,
                    trackColor = LightGray
                )
            }
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(getDoshaColor(dosha).copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    dosha.first().toString(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = getDoshaColor(dosha),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun CurrentTreatmentCard() {
    var treatmentProgress by remember { mutableStateOf(0.4f) }
    var currentDay by remember { mutableStateOf(3) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "Current Treatment",
                        style = MaterialTheme.typography.labelMedium,
                        color = DarkGreen.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Panchakarma Therapy",
                        style = MaterialTheme.typography.titleLarge,
                        color = DarkGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Interactive progress with day navigation
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                if (currentDay > 1) {
                                    currentDay--
                                    treatmentProgress = (currentDay - 1) / 6f
                                }
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Previous day")
                        }

                        TreatmentProgress(progress = treatmentProgress)

                        IconButton(
                            onClick = {
                                if (currentDay < 7) {
                                    currentDay++
                                    treatmentProgress = (currentDay - 1) / 6f
                                }
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.ArrowForward, contentDescription = "Next day")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Day $currentDay of 7 • ${(treatmentProgress * 100).toInt()}% Complete",
                        style = MaterialTheme.typography.bodySmall,
                        color = DarkGreen.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
fun UpcomingAppointmentsSection() {
    var upcomingAppointments by remember { mutableStateOf(getSampleAppointments().take(2)) }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Upcoming Appointments",
                style = MaterialTheme.typography.titleMedium,
                color = DarkGreen,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "View All",
                style = MaterialTheme.typography.labelSmall,
                color = PrimaryGreen,
                modifier = Modifier.clickable { /* Navigate to appointments */ }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (upcomingAppointments.isNotEmpty()) {
            upcomingAppointments.forEach { appointment ->
                AppointmentCard(appointment = appointment, showActions = true)
                Spacer(modifier = Modifier.height(8.dp))
            }
        } else {
            Text(
                "No upcoming appointments",
                color = DarkGreen.copy(alpha = 0.6f),
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }
    }
}

@Composable
fun InteractiveDailyTip() {
    var currentTipIndex by remember { mutableStateOf(0) }
    val dailyTips = remember {
        listOf(
            "Drink warm water with lemon and honey first thing in the morning to stimulate digestion.",
            "Practice 10 minutes of meditation daily to balance your mind and reduce stress.",
            "Include ginger in your diet to improve digestion and boost immunity.",
            "Get 7-8 hours of sleep for proper body rejuvenation and dosha balance."
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.DateRange,
                        contentDescription = "Tip",
                        modifier = Modifier.size(20.dp),
                        tint = Gold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Daily Ayurveda Tip",
                        style = MaterialTheme.typography.titleSmall,
                        color = DarkGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row {
                    IconButton(
                        onClick = {
                            currentTipIndex = (currentTipIndex - 1 + dailyTips.size) % dailyTips.size
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Previous tip")
                    }
                    IconButton(
                        onClick = {
                            currentTipIndex = (currentTipIndex + 1) % dailyTips.size
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(Icons.Default.ArrowForward, contentDescription = "Next tip")
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                dailyTips[currentTipIndex],
                style = MaterialTheme.typography.bodyMedium,
                color = DarkGreen.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { /* Save tip or set reminder */ },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryGreen.copy(alpha = 0.1f),
                    contentColor = PrimaryGreen
                ),
                elevation = null
            ) {
                Text("Set Reminder for This Tip")
            }
        }
    }
}

@Composable
fun NotificationsDialog(
    notifications: List<Notification>,
    onDismiss: () -> Unit,
    onNotificationRead: (String) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(500.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column {
                Text(
                    "Notifications",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp)
                )

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(notifications) { notification ->
                        NotificationItem(
                            notification = notification,
                            onRead = { onNotificationRead(notification.id) }
                        )
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text("Close")
                }
            }
        }
    }
}

@Composable
fun NotificationItem(notification: Notification, onRead: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onRead() },
        colors = CardDefaults.cardColors(
            containerColor = if (!notification.isRead) PrimaryGreen.copy(alpha = 0.1f) else White
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = when (notification.type) {
                    NotificationType.APPOINTMENT_REMINDER -> Icons.Default.DateRange
                    NotificationType.TREATMENT_UPDATE -> Icons.Default.Call
                    NotificationType.HEALTH_TIP -> Icons.Default.AddCircle
                    NotificationType.SYSTEM -> Icons.Default.Info
                },
                contentDescription = null,
                tint = PrimaryGreen,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    notification.title,
                    fontWeight = if (!notification.isRead) FontWeight.Bold else FontWeight.Normal,
                    color = DarkGreen
                )
                Text(
                    notification.message,
                    color = DarkGreen.copy(alpha = 0.7f),
                    fontSize = 12.sp
                )
                Text(
                    notification.timestamp,
                    color = DarkGreen.copy(alpha = 0.5f),
                    fontSize = 10.sp
                )
            }

            if (!notification.isRead) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(PrimaryGreen)
                )
            }
        }
    }
}

// Enhanced Chat Screen with AI responses
@Composable
fun ChatScreen() {
    var message by remember { mutableStateOf("") }
    var chatHistory by remember { mutableStateOf(listOf<ChatMessage>()) }
    var isTyping by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreen)
    ) {
        // Chat Header
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = White)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(PrimaryGreen.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Build, contentDescription = "AI", tint = PrimaryGreen)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Ayurveda AI Assistant", fontWeight = FontWeight.Bold, color = DarkGreen)
                    Text("Online • Ready to help", color = DarkGreen.copy(alpha = 0.6f), fontSize = 12.sp)
                }
            }
        }

        // Chat Messages
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            items(chatHistory) { chatMessage ->
                ChatBubble(chatMessage)
            }

            if (isTyping) {
                item {
                    TypingIndicator()
                }
            }
        }

        // Message Input
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Ask about Ayurveda, treatments, or health...") },
                shape = RoundedCornerShape(25.dp),
                trailingIcon = {
                    if (message.isNotEmpty()) {
                        IconButton(onClick = { message = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear")
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    if (message.isNotBlank()) {
                        val userMessage = ChatMessage(message, "user", System.currentTimeMillis())
                        chatHistory = chatHistory + userMessage
                        isTyping = true

                        // Simulate AI response after delay
                        simulateAIResponse(message) { response ->
                            val aiMessage = ChatMessage(response, "ai", System.currentTimeMillis())
                            chatHistory = chatHistory + aiMessage
                            isTyping = false
                        }
                        message = ""
                    }
                },
                modifier = Modifier
                    .size(50.dp)
                    .background(PrimaryGreen, CircleShape)
            ) {
                Icon(
                    Icons.Default.Send,
                    contentDescription = "Send message",
                    tint = White
                )
            }
        }
    }
}

data class ChatMessage(val text: String, val sender: String, val timestamp: Long)

@Composable
fun ChatBubble(message: ChatMessage) {
    val isUser = message.sender == "user"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (isUser) PrimaryGreen else White
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = message.text,
                    color = if (isUser) White else DarkGreen
                )
                Text(
                    text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.timestamp)),
                    color = if (isUser) White.copy(alpha = 0.7f) else DarkGreen.copy(alpha = 0.5f),
                    fontSize = 10.sp,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}

@Composable
fun TypingIndicator() {
    Row(
        modifier = Modifier.padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("AI is typing", color = DarkGreen.copy(alpha = 0.5f), fontSize = 12.sp)
        Spacer(modifier = Modifier.width(4.dp))
        DotTypingAnimation()
    }
}

@Composable
fun DotTypingAnimation() {
    var dotState by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(500)
            dotState = (dotState + 1) % 4
        }
    }

    Text(
        text = ".".repeat(dotState),
        color = PrimaryGreen,
        fontSize = 16.sp
    )
}

// Enhanced Appointment Screen
@Composable
fun AppointmentScreen() {
    var appointments by remember { mutableStateOf(getSampleAppointments()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf(Calendar.getInstance()) }
    var selectedTimeSlot by remember { mutableStateOf<TimeSlot?>(null) }
    var showAppointmentDialog by remember { mutableStateOf(false) }
    var showAppointmentDetails by remember { mutableStateOf<Appointment?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreen)
            .padding(16.dp)
    ) {
        // Header
        Text(
            "Your Appointments",
            style = MaterialTheme.typography.headlineSmall,
            color = DarkGreen,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Statistics
        AppointmentStatistics(appointments)

        Spacer(modifier = Modifier.height(16.dp))

        // Book Appointment Button
        Button(
            onClick = {
                showDatePicker = true
                selectedTimeSlot = null
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryGreen,
                contentColor = White
            )
        ) {
            Icon(Icons.Default.Add, contentDescription = "New Appointment")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Book New Appointment", fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Appointments List
        if (appointments.isNotEmpty()) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(appointments.sortedBy { it.date }) { appointment ->
                    AppointmentCard(
                        appointment = appointment,
                        onCardClick = { showAppointmentDetails = appointment },
                        onCancelClick = {
                            appointments = appointments.map {
                                if (it.id == appointment.id) it.copy(status = "Cancelled")
                                else it
                            }
                        }
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No appointments scheduled",
                    color = DarkGreen.copy(alpha = 0.6f)
                )
            }
        }
    }

    // Date Picker Dialog
    if (showDatePicker) {
        DateSelectionDialog(
            onDateSelected = { date ->
                selectedDate = date
                showDatePicker = false
                showAppointmentDialog = true
            },
            onDismiss = { showDatePicker = false }
        )
    }

    // Time Slot Selection Dialog
    if (showAppointmentDialog) {
        TimeSlotSelectionDialog(
            selectedDate = selectedDate,
            onTimeSlotSelected = { timeSlot ->
                selectedTimeSlot = timeSlot
                showAppointmentDialog = false

                // Create new appointment
                val newAppointment = Appointment(
                    id = (appointments.size + 1).toString(),
                    date = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(selectedDate.time),
                    time = timeSlot.time,
                    treatmentType = "Consultation", // Default treatment
                    status = "Confirmed",
                    practitioner = "Dr. Sharma",
                    duration = "30 mins",
                    notes = "New appointment scheduled"
                )

                appointments = appointments + newAppointment
                selectedTimeSlot = null
            },
            onDismiss = { showAppointmentDialog = false }
        )
    }

    // Appointment Details Dialog
    if (showAppointmentDetails != null) {
        AppointmentDetailsDialog(
            appointment = showAppointmentDetails!!,
            onDismiss = { showAppointmentDetails = null },
            onReschedule = {
                showAppointmentDetails = null
                showDatePicker = true
            },
            onCancel = {
                appointments = appointments.map {
                    if (it.id == showAppointmentDetails!!.id) it.copy(status = "Cancelled")
                    else it
                }
                showAppointmentDetails = null
            }
        )
    }
}

@Composable
fun AppointmentStatistics(appointments: List<Appointment>) {
    val upcomingCount = appointments.count { it.status == "Confirmed" }
    val completedCount = appointments.count { it.status == "Completed" }
    val cancelledCount = appointments.count { it.status == "Cancelled" }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        StatCard("Upcoming", upcomingCount.toString(), PrimaryGreen, Icons.Default.Call)
        StatCard("Completed", completedCount.toString(), SuccessGreen, Icons.Default.CheckCircle)
        StatCard("Cancelled", cancelledCount.toString(), ErrorRed, Icons.Default.AddCircle)
    }
}

@Composable
fun StatCard(title: String, value: String, color: Color, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(
        colors = CardDefaults.cardColors(containerColor = White),
        modifier = Modifier.width(100.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = title, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontWeight = FontWeight.Bold, color = color, fontSize = 18.sp)
            Text(title, color = DarkGreen.copy(alpha = 0.7f), fontSize = 12.sp)
        }
    }
}

@Composable
fun AppointmentCard(
    appointment: Appointment,
    onCardClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() },
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        appointment.treatmentType,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreen
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "${appointment.date} • ${appointment.time}",
                        color = DarkGreen.copy(alpha = 0.7f),
                        fontSize = 14.sp
                    )
                    Text(
                        "Dr. ${appointment.practitioner} • ${appointment.duration}",
                        color = DarkGreen.copy(alpha = 0.6f),
                        fontSize = 12.sp
                    )
                }

                // Status Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(getStatusColor(appointment.status).copy(alpha = 0.2f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        appointment.status,
                        color = getStatusColor(appointment.status),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons
            if (appointment.status == "Confirmed") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onCancelClick) {
                        Text("Cancel Appointment", color = ErrorRed)
                    }
                }
            }
        }
    }
}

@Composable
fun DateSelectionDialog(
    onDateSelected: (Calendar) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedDate by remember { mutableStateOf(Calendar.getInstance()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Select Date",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreen
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Simple date display
                Text(
                    "Selected: ${SimpleDateFormat("EEE, MMM dd, yyyy", Locale.getDefault()).format(selectedDate.time)}",
                    color = DarkGreen,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Date navigation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = {
                            selectedDate.add(Calendar.DAY_OF_MONTH, -1)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LightGray)
                    ) {
                        Text("Previous", color = DarkGreen)
                    }

                    Button(
                        onClick = {
                            selectedDate.add(Calendar.DAY_OF_MONTH, 1)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                    ) {
                        Text("Next", color = White)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = DarkGreen)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onDateSelected(selectedDate) },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                    ) {
                        Text("Select Date")
                    }
                }
            }
        }
    }
}

@Composable
fun TimeSlotSelectionDialog(
    selectedDate: Calendar,
    onTimeSlotSelected: (TimeSlot) -> Unit,
    onDismiss: () -> Unit
) {
    val timeSlots = remember {
        listOf(
            TimeSlot("09:00 AM", true),
            TimeSlot("10:00 AM", true),
            TimeSlot("11:00 AM", true),
            TimeSlot("02:00 PM", true),
            TimeSlot("03:00 PM", true),
            TimeSlot("04:00 PM", true)
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Select Time Slot",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreen
                )

                Text(
                    "for ${SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(selectedDate.time)}",
                    color = DarkGreen.copy(alpha = 0.7f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Time slots grid
                LazyColumn(
                    modifier = Modifier.height(200.dp)
                ) {
                    items(timeSlots) { slot ->
                        TimeSlotItem(
                            timeSlot = slot,
                            onClick = { onTimeSlotSelected(slot) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = LightGray)
                ) {
                    Text("Cancel", color = DarkGreen)
                }
            }
        }
    }
}

@Composable
fun TimeSlotItem(timeSlot: TimeSlot, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(enabled = timeSlot.isAvailable, onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (timeSlot.isAvailable) PrimaryGreen.copy(alpha = 0.1f) else LightGray
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Build,
                contentDescription = "Time",
                tint = if (timeSlot.isAvailable) PrimaryGreen else DarkGreen.copy(alpha = 0.3f)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                timeSlot.time,
                color = if (timeSlot.isAvailable) DarkGreen else DarkGreen.copy(alpha = 0.3f),
                fontWeight = FontWeight.Medium
            )
            if (!timeSlot.isAvailable) {
                Spacer(modifier = Modifier.weight(1f))
                Text("Not Available", color = DarkGreen.copy(alpha = 0.5f), fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun AppointmentDetailsDialog(
    appointment: Appointment,
    onDismiss: () -> Unit,
    onReschedule: () -> Unit,
    onCancel: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Appointment Details",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreen
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Appointment details
                DetailRow("Treatment", appointment.treatmentType)
                DetailRow("Date", appointment.date)
                DetailRow("Time", appointment.time)
                DetailRow("Duration", appointment.duration)
                DetailRow("Practitioner", "Dr. ${appointment.practitioner}")
                DetailRow("Status", appointment.status)

                Spacer(modifier = Modifier.height(8.dp))

                if (appointment.notes.isNotEmpty()) {
                    DetailRow("Notes", appointment.notes)
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action buttons
                if (appointment.status == "Confirmed") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Button(
                            onClick = onReschedule,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Reschedule")
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = onCancel,
                            colors = ButtonDefaults.buttonColors(containerColor = LightRed),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = LightGray)
                ) {
                    Text("Close")
                }
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            "$label:",
            color = DarkGreen.copy(alpha = 0.7f),
            fontWeight = FontWeight.Medium,
            modifier = Modifier.width(100.dp)
        )
        Text(value, color = DarkGreen)
    }
}

// Utility functions
fun getStatusColor(status: String): Color {
    return when (status.lowercase()) {
        "confirmed" -> PrimaryGreen
        "completed" -> SuccessGreen
        "cancelled" -> ErrorRed
        "pending" -> WarningAmber
        else -> DarkGreen
    }
}

fun getSampleAppointments(): List<Appointment> {
    return listOf(
        Appointment(
            id = "1",
            date = "Dec 15, 2024",
            time = "10:00 AM",
            treatmentType = "Panchakarma Therapy",
            status = "Confirmed",
            practitioner = "Sharma",
            duration = "60 mins",
            notes = "Initial consultation and treatment planning"
        ),
        Appointment(
            id = "2",
            date = "Dec 20, 2024",
            time = "02:00 PM",
            treatmentType = "Herbal Massage",
            status = "Confirmed",
            practitioner = "Patel",
            duration = "45 mins",
            notes = "Follow-up session"
        ),
        Appointment(
            id = "3",
            date = "Nov 28, 2024",
            time = "11:00 AM",
            treatmentType = "Consultation",
            status = "Completed",
            practitioner = "Sharma",
            duration = "30 mins",
            notes = "Routine checkup"
        )
    )
}
@Composable
fun StatCard(title: String, value: String, color: Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = White),
        modifier = Modifier.width(100.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontWeight = FontWeight.Bold, color = color, fontSize = 18.sp)
            Text(title, color = DarkGreen.copy(alpha = 0.7f), fontSize = 12.sp)
        }
    }
}

// Enhanced Profile Screen
@Composable
fun ProfileScreen() {
    var userProfile by remember { mutableStateOf(getSampleUserProfile()) }
    var showEditProfile by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreen),
        contentPadding = PaddingValues(16.dp)
    ) {
        item {
            // Profile Header
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = White)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(PrimaryGreen.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            userProfile.name.split(" ").map { it.first() }.joinToString(""),
                            style = MaterialTheme.typography.headlineMedium,
                            color = PrimaryGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(userProfile.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Ayurveda Member since ${userProfile.joinDate}", color = DarkGreen.copy(alpha = 0.7f))

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { showEditProfile = true },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                    ) {
                        Text("Edit Profile")
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        item {
            // Health Information
            ProfileSection("Health Information") {
                ProfileInfoItem("Dosha Type", userProfile.dosha)
                ProfileInfoItem("Age", "${userProfile.age} years")
                ProfileInfoItem("Completed Treatments", userProfile.completedTreatments.toString())
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        item {
            // Preferences
            ProfileSection("Preferences") {
                // Add preference toggles here
            }
        }
    }

    if (showEditProfile) {
        EditProfileDialog(
            profile = userProfile,
            onSave = { updatedProfile -> userProfile = updatedProfile },
            onDismiss = { showEditProfile = false }
        )
    }
}

@Composable
fun ProfileSection(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun ProfileInfoItem(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = DarkGreen.copy(alpha = 0.7f))
        Text(value, color = DarkGreen, fontWeight = FontWeight.Medium)
    }
}

// Utility functions
fun getCurrentTimeGreeting(): String {
    val calendar = Calendar.getInstance()
    return when (calendar.get(Calendar.HOUR_OF_DAY)) {
        in 5..11 -> "Good Morning"
        in 12..17 -> "Good Afternoon"
        in 18..21 -> "Good Evening"
        else -> "Good Night"
    }
}

fun getDoshaColor(dosha: String): Color {
    return when (dosha.lowercase()) {
        "vata" -> Color(0xFF8E24AA) // Purple
        "pitta" -> Color(0xFFF44336) // Red
        "kapha" -> Color(0xFF2196F3) // Blue
        else -> PrimaryGreen
    }
}

fun getSampleUserProfile(): UserProfile {
    return UserProfile(
        name = "Priya Sharma",
        age = 32,
        dosha = "Vata-Pitta",
        joinDate = "Jan 2024",
        completedTreatments = 12
    )
}

fun generateSampleNotifications(): List<Notification> {
    return listOf(
        Notification(
            id = "1",
            title = "Appointment Reminder",
            message = "Your Panchakarma session is tomorrow at 10:00 AM",
            timestamp = "2 hours ago",
            type = NotificationType.APPOINTMENT_REMINDER,
            isRead = false
        ),
        Notification(
            id = "2",
            title = "Treatment Update",
            message = "New herbal medicine prescription available",
            timestamp = "1 day ago",
            type = NotificationType.TREATMENT_UPDATE,
            isRead = true
        ),
        Notification(
            id = "3",
            title = "Health Tip",
            message = "Practice morning meditation for better dosha balance",
            timestamp = "2 days ago",
            type = NotificationType.HEALTH_TIP,
            isRead = true
        )
    )
}



// Simulate AI response with Ayurveda knowledge
fun simulateAIResponse(userMessage: String, callback: (String) -> Unit) {
    val model = GenerativeModel(
        modelName = "gemini-2.5-flash",  // you can also use gemini-1.5-pro
        apiKey = "AIzaSyCJAIFWi_5s-QlCGcu-VK6utaigT6rdM9s"
    )

    CoroutineScope(Dispatchers.IO).launch {
        try {
            val response: GenerateContentResponse = model.generateContent(userMessage)
            val reply = response.text ?: "I couldn’t generate a response. Please try again."

            // Simulate typing delay
            Thread.sleep(2000)
            callback(reply)
        } catch (e: Exception) {
            callback("Error: ${e.message}")
        }
    }
}

// Add these missing composables for completeness
@Composable
fun EditProfileDialog(profile: UserProfile, onSave: (UserProfile) -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Edit Profile", style = MaterialTheme.typography.headlineSmall)
                // Add edit fields here
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(onClick = { onSave(profile) }) { Text("Save") }
                }
            }
        }
    }
}



@Composable
fun HomeScreenContent() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreen),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Welcome Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        "Welcome Back,",
                        style = MaterialTheme.typography.titleMedium,
                        color = DarkGreen.copy(alpha = 0.7f)
                    )
                    Text(
                        "Ayurveda Enthusiast!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = DarkGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
                Icon(
                    Icons.Default.AccountCircle,
                    contentDescription = "Profile",
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape),
                    tint = PrimaryGreen
                )
            }
        }

        item {
            // Current Treatment Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = White
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                "Current Treatment",
                                style = MaterialTheme.typography.labelMedium,
                                color = DarkGreen.copy(alpha = 0.7f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Panchakarma Therapy",
                                style = MaterialTheme.typography.titleLarge,
                                color = DarkGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            TreatmentProgress(progress = 0.4f)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Day 3 of 7 • 57% Complete",
                                style = MaterialTheme.typography.bodySmall,
                                color = DarkGreen.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }

        item {
            // Quick Actions Row
            Text(
                "Quick Actions",
                style = MaterialTheme.typography.titleMedium,
                color = DarkGreen,
                fontWeight = FontWeight.SemiBold
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(quickActions) { action ->
                    QuickActionCard(action)
                }
            }
        }

        item {
            // Upcoming Treatments
            Text(
                "Upcoming Treatments",
                style = MaterialTheme.typography.titleMedium,
                color = DarkGreen,
                fontWeight = FontWeight.SemiBold
            )
        }

        items(upcomingTreatments) { treatment ->
            TreatmentCard(treatment)
        }

        item {
            // Daily Tip
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = White)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.FavoriteBorder,
                            contentDescription = "Tip",
                            modifier = Modifier.size(20.dp),
                            tint = PrimaryGreen
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Daily Ayurveda Tip",
                            style = MaterialTheme.typography.titleSmall,
                            color = DarkGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Drink warm water with lemon and honey first thing in the morning to stimulate digestion and detoxify the body.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DarkGreen.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
fun TreatmentProgress(progress: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(LightGray)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(PrimaryGreen, AccentGreen)
                    )
                )
        )
    }
}

data class QuickAction(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val color: Color)

val quickActions = listOf(
    QuickAction("Book Appointment", Icons.Default.DateRange, PrimaryGreen),
    QuickAction("AI Chat", Icons.Default.Send, AccentGreen),
    QuickAction("Diet Plan", Icons.Default.AccountBox, Color(0xFF8D6E63)),
    QuickAction("Yoga", Icons.Default.AccountCircle, Color(0xFF0277BD))
)

@Composable
fun QuickActionCard(action: QuickAction) {
    Card(
        modifier = Modifier
            .width(120.dp)
            .height(100.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                action.icon,
                contentDescription = action.title,
                modifier = Modifier
                    .size(32.dp)
                    .padding(4.dp),
                tint = action.color
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                action.title,
                style = MaterialTheme.typography.labelMedium,
                color = DarkGreen,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

data class Treatment(val title: String, val date: String, val description: String)

val upcomingTreatments = listOf(
    Treatment("Herbal Massage", "Tomorrow • 10:00 AM", "Relaxing massage with medicated oils"),
    Treatment("Shirodhara", "Next Week • 3:00 PM", "Oil pouring therapy for mental calmness"),
    Treatment("Nasya Therapy", "In 2 weeks", "Nasal administration of herbal oils")
)

@Composable
fun TreatmentCard(treatment: Treatment) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PrimaryGreen.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Call, // ✅ using icon instead of drawable
                    contentDescription = treatment.title,
                    tint = PrimaryGreen,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    treatment.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = DarkGreen,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    treatment.date,
                    style = MaterialTheme.typography.bodySmall,
                    color = DarkGreen.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    treatment.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = DarkGreen.copy(alpha = 0.6f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                Icons.Default.KeyboardArrowRight,
                contentDescription = "View details",
                tint = DarkGreen.copy(alpha = 0.5f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}



@Composable
fun TimeSlotSelectionDialog(
    timeSlots: List<TimeSlot>,
    selectedDate: Calendar,
    onTimeSlotSelected: (TimeSlot) -> Unit,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                "Select Time Slot for ${SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(selectedDate.time)}",
                style = MaterialTheme.typography.titleLarge,
                color = DarkGreen,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Time slots grid
            LazyColumn {
                items(timeSlots.chunked(2)) { rowSlots ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        rowSlots.forEach { slot ->
                            TimeSlotButton(
                                timeSlot = slot,
                                onClick = { if (slot.isAvailable) onTimeSlotSelected(slot) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = LightGray, contentColor = DarkGreen)
            ) {
                Text("Cancel")
            }
        }
    }
}

@Composable
fun TimeSlotButton(timeSlot: TimeSlot, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(120.dp)
            .height(50.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (timeSlot.isAvailable) PrimaryGreen else LightGray)
            .clickable(enabled = timeSlot.isAvailable, onClick = onClick)
            .border(1.dp, if (timeSlot.isAvailable) DarkGreen else LightRed, RoundedCornerShape(12.dp))
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = timeSlot.time,
            color = if (timeSlot.isAvailable) White else DarkGreen.copy(alpha = 0.5f),
            fontWeight = if (timeSlot.isAvailable) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun AppointmentCard(appointment: Appointment, showActions: Boolean) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    appointment.treatmentType,
                    style = MaterialTheme.typography.titleMedium,
                    color = DarkGreen,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "${appointment.date} at ${appointment.time}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DarkGreen.copy(alpha = 0.7f)
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        when (appointment.status) {
                            "Confirmed" -> PrimaryGreen.copy(alpha = 0.2f)
                            "Pending" -> Gold.copy(alpha = 0.2f)
                            else -> LightGray
                        }
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    appointment.status,
                    color = when (appointment.status) {
                        "Confirmed" -> PrimaryGreen
                        "Pending" -> Gold
                        else -> DarkGreen.copy(alpha = 0.5f)
                    },
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun HistoryScreen() {
    var history by remember { mutableStateOf(listOf<Appointment>()) }

    // Sample history data
    LaunchedEffect(Unit) {
        history = listOf(
            Appointment("1", "Nov 15, 2023", "10:00 AM", "Panchakarma Therapy", "Completed"),
            Appointment("2", "Oct 28, 2023", "2:00 PM", "Herbal Massage", "Completed"),
            Appointment("3", "Sep 10, 2023", "11:30 AM", "Consultation", "Completed")
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .background(LightGreen)
    ) {
        Text(
            "Treatment History",
            style = MaterialTheme.typography.headlineSmall,
            color = DarkGreen,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Track your wellness journey over time",
            style = MaterialTheme.typography.bodyMedium,
            color = DarkGreen.copy(alpha = 0.7f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (history.isNotEmpty()) {
            LazyColumn {
                items(history) { appointment ->
                    HistoryAppointmentCard(appointment)
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No history yet",
                    color = DarkGreen.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
fun HistoryAppointmentCard(appointment: Appointment) {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    appointment.treatmentType,
                    style = MaterialTheme.typography.titleMedium,
                    color = DarkGreen,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "${appointment.date} at ${appointment.time}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DarkGreen.copy(alpha = 0.7f)
                )
            }

            Icon(
                Icons.Default.CheckCircle,
                contentDescription = "Completed",
                tint = PrimaryGreen,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

