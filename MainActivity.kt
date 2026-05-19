package com.example.nammaskill

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.nammaskill.ui.theme.NammaSkillTheme

// 1. Data Model for Vocational Courses
data class Course(
    val id: Int,
    val title: String,
    val trade: String,
    val duration: String,
    val eligibility: String,
    val jobGuarantee: Boolean
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NammaSkillTheme {
                NammaSkillApp()
            }
        }
    }
}

@Composable
fun NammaSkillApp() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "course_list") {
        composable("course_list") {
            CourseListScreen(onApplyClick = { courseTitle ->
                navController.navigate("registration/$courseTitle")
            })
        }
        composable("registration/{courseTitle}") { backStackEntry ->
            val courseTitle = backStackEntry.arguments?.getString("courseTitle") ?: ""
            RegistrationScreen(
                courseTitle = courseTitle,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseListScreen(onApplyClick: (String) -> Unit) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Namma-Skill") },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                )
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        CourseFinderScreen(
            modifier = Modifier.padding(innerPadding),
            onApplyClick = onApplyClick
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseFinderScreen(modifier: Modifier = Modifier, onApplyClick: (String) -> Unit) {
    val courses = remember {
        listOf(
            Course(1, "Basic Electrician", "Electrician", "3 Months (Short-term)", "10th Pass", true),
            Course(2, "Advanced Tailoring", "Sewing", "6 Months (Long-term)", "8th Pass", false),
            Course(3, "Mobile Repairing", "Electronics", "3 Months (Short-term)", "10th Pass", true),
            Course(4, "Intro to Python", "Coding", "4 Months (Short-term)", "12th Pass", true),
            Course(5, "Solar Panel Tech", "Electrician", "2 Months (Short-term)", "10th Pass", true)
        )
    }

    var selectedTrade by remember { mutableStateOf("All") }
    val trades = listOf("All", "Electrician", "Sewing", "Electronics", "Coding")

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Find Your Trade",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            trades.forEach { trade ->
                FilterChip(
                    selected = selectedTrade == trade,
                    onClick = { selectedTrade = trade },
                    label = { Text(trade) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            val filteredCourses = if (selectedTrade == "All") courses 
                                 else courses.filter { it.trade == selectedTrade }
            
            items(filteredCourses) { course ->
                CourseCard(course, onApplyClick = { onApplyClick(course.title) })
            }
        }
    }
}

@Composable
fun CourseCard(course: Course, onApplyClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = course.title,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.weight(1f)
                )
                if (course.jobGuarantee) {
                    Badge(containerColor = MaterialTheme.colorScheme.tertiary) {
                        Text("Job Guarantee", modifier = Modifier.padding(4.dp))
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(text = "Trade: ${course.trade}", style = MaterialTheme.typography.bodyLarge)
            Text(text = "Duration: ${course.duration}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Eligibility: ${course.eligibility}", style = MaterialTheme.typography.bodyMedium)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { /* Interest Ping */ },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Interested")
                }
                Button(
                    onClick = onApplyClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Apply Now")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationScreen(courseTitle: String, onBackClick: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Male") }
    var nativePlace by remember { mutableStateOf("") }
    var isStudent by remember { mutableStateOf(false) }
    var collegeName by remember { mutableStateOf("") }

    val genderOptions = listOf("Male", "Female", "Other")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registration - $courseTitle") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Enter Your Details", style = MaterialTheme.typography.headlineMedium)

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                label = { Text("Phone Number") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = dob,
                onValueChange = { dob = it },
                label = { Text("Date of Birth (DD/MM/YYYY)") },
                modifier = Modifier.fillMaxWidth()
            )

            Text("Gender", style = MaterialTheme.typography.bodyLarge)
            Row(Modifier.selectableGroup()) {
                genderOptions.forEach { text ->
                    Row(
                        Modifier
                            .height(48.dp)
                            .selectable(
                                selected = (text == gender),
                                onClick = { gender = text },
                                role = Role.RadioButton
                            )
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = (text == gender),
                            onClick = null // null recommended for accessibility with selectable modifier
                        )
                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = nativePlace,
                onValueChange = { nativePlace = it },
                label = { Text("Native Place") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = isStudent,
                    onCheckedChange = { isStudent = it }
                )
                Text("Are you a student?", style = MaterialTheme.typography.bodyLarge)
            }

            if (isStudent) {
                OutlinedTextField(
                    value = collegeName,
                    onValueChange = { collegeName = it },
                    label = { Text("College Name") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Button(
                onClick = { /* Handle Registration Submission */ },
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
            ) {
                Text("Submit Registration")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    NammaSkillTheme {
        NammaSkillApp()
    }
}
