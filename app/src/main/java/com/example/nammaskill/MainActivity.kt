package com.example.nammaskill
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.FirebaseApp
import com.google.firebase.database.FirebaseDatabase
data class Course(
    val title: String = "",
    val duration: String = "",
    val jobGuarantee: String = "",
    val category: String = "",
    val type: String = ""
)
data class SuccessStory(
    val name: String = "",
    val job: String = "",
    val story: String = ""
)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        setContent {
            MaterialTheme {
                CourseScreen()
            }
        }
    }
}
@Composable
fun CourseScreen() {
    val context = LocalContext.current
    val courseList = remember {
        mutableStateListOf<Course>()
    }
    val storyList = remember {
        mutableStateListOf<SuccessStory>()
    }
    var selectedCategory by remember {
        mutableStateOf("All")
    }
    LaunchedEffect(Unit) {
        FirebaseDatabase.getInstance()
            .getReference("courses")
            .get()
            .addOnSuccessListener { snapshot ->
                courseList.clear()
                for (courseSnapshot in snapshot.children) {
                    val course =
                        courseSnapshot.getValue(Course::class.java)
                    if (course != null) {
                        courseList.add(course)
                    }
                }
            }
        FirebaseDatabase.getInstance()
            .getReference("successStories")
            .get()
            .addOnSuccessListener { snapshot ->
                storyList.clear()
                for (storySnapshot in snapshot.children) {
                    val story =
                        storySnapshot.getValue(SuccessStory::class.java)
                    if (story != null) {
                        storyList.add(story)
                    }
                }
            }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFE3F2FD),
                        Color.White
                    )
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            item {
                Text(
                    text = "nammaskill",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1565C0)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Empowering Youth Through Skills",
                    color = Color.Gray,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf("All", "Electrician", "Coding").forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = {
                                selectedCategory = category
                            },
                            label = {
                                Text(category)
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
            items(
                courseList.filter {
                    selectedCategory == "All" ||
                            it.category == selectedCategory
                }
            ) { course ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Build,
                                contentDescription = null,
                                tint = Color(0xFF1565C0)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = course.title,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Duration: ${course.duration}",
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Category: ${course.category}",
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Type: ${course.type}",
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = Color(0xFFE8F5E9),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "Job Guarantee: ${course.jobGuarantee}",
                                modifier = Modifier.padding(8.dp),
                                color = Color(0xFF2E7D32)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    val applicationId =
                                        FirebaseDatabase.getInstance()
                                            .getReference("applications")
                                            .push()
                                            .key
                                    val data = mapOf(
                                        "courseTitle" to course.title,
                                        "status" to "Applied"
                                    )
                                    if (applicationId != null) {
                                        FirebaseDatabase.getInstance()
                                            .getReference("applications")
                                            .child(applicationId)
                                            .setValue(data)
                                    }
                                    Toast.makeText(
                                        context,
                                        "Applied Successfully",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            ) {
                                Text("Apply")
                            }
                            OutlinedButton(
                                onClick = {
                                    Toast.makeText(
                                        context,
                                        "Trainer will contact you soon",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            ) {
                                Text("Interested")
                            }
                        }
                    }
                }
            }
            item {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Success Stories",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1565C0)
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
            items(storyList) { story ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFF3F8FF)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Build,
                                contentDescription = null,
                                tint = Color(0xFF1565C0)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = story.name,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Job: ${story.job}",
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "\"${story.story}\"",
                            color = Color.DarkGray
                        )
                    }
                }
            }
        }
    }
}

