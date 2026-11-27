package com.example.firebase

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore

class CourseDetailsActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MaterialTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        CenterAlignedTopAppBar(title = { Text("Danh sách khóa học") })
                    }
                ) { innerPadding ->
                    CourseListScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun CourseListScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val courseList = remember { mutableStateListOf<Course>() }

    DisposableEffect(Unit) {
        val registration = FirebaseFirestore.getInstance()
            .collection("Courses")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Toast.makeText(context, "Lỗi tải dữ liệu: ${error.message}", Toast.LENGTH_LONG).show()
                    return@addSnapshotListener
                }
                courseList.clear()
                android.util.Log.d(
                    "CoursesDebug",
                    "project=${com.google.firebase.FirebaseApp.getInstance().options.projectId}, docs=${snapshot?.size()}, fromCache=${snapshot?.metadata?.isFromCache}"
                )
                snapshot?.documents?.forEach { d ->
                    d.toObject(Course::class.java)?.let { course ->
                        courseList.add(course.copy(courseID = d.id))
                    }
                }
            }
        onDispose { registration.remove() }
    }

    if (courseList.isEmpty()) {
        Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Chưa có dữ liệu")
        }
    } else {
        LazyColumn(modifier = modifier.fillMaxSize()) {
            items(courseList) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .clickable {
                            val i = Intent(context, UpdateCourse::class.java)
                            i.putExtra("courseID", item.courseID)
                            i.putExtra("courseName", item.courseName)
                            i.putExtra("courseDuration", item.courseDuration)
                            i.putExtra("courseDescription", item.courseDescription)
                            context.startActivity(i)
                        }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = item.courseName ?: "",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = item.courseDuration ?: "",
                            fontSize = 15.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Text(
                            text = item.courseDescription ?: "",
                            fontSize = 15.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}