package com.example.firebase

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore

class UpdateCourse : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val courseID = intent.getStringExtra("courseID") ?: ""
        val name = intent.getStringExtra("courseName") ?: ""
        val duration = intent.getStringExtra("courseDuration") ?: ""
        val description = intent.getStringExtra("courseDescription") ?: ""

        setContent {
            MaterialTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        CenterAlignedTopAppBar(title = { Text("Cập nhật dữ liệu") })
                    }
                ) { innerPadding ->
                    UpdateCourseScreen(
                        modifier = Modifier.padding(innerPadding),
                        courseID = courseID,
                        initialName = name,
                        initialDuration = duration,
                        initialDescription = description,
                        onDone = { finish() }
                    )
                }
            }
        }
    }
}

@Composable
fun UpdateCourseScreen(
    modifier: Modifier = Modifier,
    courseID: String,
    initialName: String,
    initialDuration: String,
    initialDescription: String,
    onDone: () -> Unit
) {
    val context = LocalContext.current

    var courseName by remember { mutableStateOf(initialName) }
    var courseDuration by remember { mutableStateOf(initialDuration) }
    var courseDescription by remember { mutableStateOf(initialDescription) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = courseName,
            onValueChange = { courseName = it },
            label = { Text("Tên khóa học") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = courseDuration,
            onValueChange = { courseDuration = it },
            label = { Text("Thời gian học") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = courseDescription,
            onValueChange = { courseDescription = it },
            label = { Text("Mô tả khóa học") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                when {
                    courseName.isBlank() ->
                        Toast.makeText(context, "Vui lòng nhập tên khóa học", Toast.LENGTH_SHORT).show()

                    courseDuration.isBlank() ->
                        Toast.makeText(context, "Vui lòng nhập thời gian học", Toast.LENGTH_SHORT).show()

                    courseDescription.isBlank() ->
                        Toast.makeText(context, "Vui lòng nhập mô tả", Toast.LENGTH_SHORT).show()

                    else -> updateDataToFirebase(
                        courseID,
                        courseName.trim(),
                        courseDuration.trim(),
                        courseDescription.trim(),
                        context,
                        onDone
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Update Data", modifier = Modifier.padding(8.dp))
        }
        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = { deleteDataFromFirebase(courseID, context, onDone) },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Delete Data", modifier = Modifier.padding(8.dp))
        }
    }
}

private fun updateDataToFirebase(
    courseID: String,
    name: String,
    duration: String,
    description: String,
    context: Context,
    onDone: () -> Unit
) {
    val updatedCourse = Course(courseID, name, duration, description)

    FirebaseFirestore.getInstance()
        .collection("Courses")
        .document(courseID)
        .set(updatedCourse)
        .addOnSuccessListener {
            Toast.makeText(context, "Cập nhật thành công", Toast.LENGTH_SHORT).show()
            onDone()
        }
        .addOnFailureListener {
            Toast.makeText(context, "Cập nhật thất bại: ${it.message}", Toast.LENGTH_LONG).show()
        }
}

private fun deleteDataFromFirebase(
    courseID: String,
    context: Context,
    onDone: () -> Unit
) {
    FirebaseFirestore.getInstance()
        .collection("Courses")
        .document(courseID)
        .delete()
        .addOnSuccessListener {
            Toast.makeText(context, "Đã xóa khóa học", Toast.LENGTH_SHORT).show()
            onDone()
        }
        .addOnFailureListener {
            Toast.makeText(context, "Xóa thất bại: ${it.message}", Toast.LENGTH_LONG).show()
        }
}