package com.example.firebase

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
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
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MaterialTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        CenterAlignedTopAppBar(title = { Text("Thêm khóa học") })
                    }
                ) { innerPadding ->
                    AddCourseScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun AddCourseScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    var courseName by remember { mutableStateOf("") }
    var courseDuration by remember { mutableStateOf("") }
    var courseDescription by remember { mutableStateOf("") }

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

                    else -> addDataToFirestore(
                        courseName.trim(),
                        courseDuration.trim(),
                        courseDescription.trim(),
                        context
                    ) {
                        // Xóa form sau khi thêm thành công
                        courseName = ""
                        courseDuration = ""
                        courseDescription = ""
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Thêm dữ liệu", modifier = Modifier.padding(8.dp))
        }
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = {
                context.startActivity(Intent(context, CourseDetailsActivity::class.java))
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Xem danh sách khóa học", modifier = Modifier.padding(8.dp))
        }
    }
}

private fun addDataToFirestore(
    name: String,
    duration: String,
    description: String,
    context: Context,
    onSuccess: () -> Unit
) {
    val collection = FirebaseFirestore.getInstance().collection("Courses")
    val docRef = collection.document() // tự tạo ID mới
    val course = Course(docRef.id, name, duration, description)

    docRef.set(course)
        .addOnSuccessListener {
            Log.d("Firestore", "Thêm thành công: ${docRef.id}")
            Toast.makeText(context, "Thêm khóa học thành công", Toast.LENGTH_SHORT).show()
            onSuccess()
        }
        .addOnFailureListener {
            Log.e("Firestore", "Thêm thất bại", it)
            Toast.makeText(context, "Thêm thất bại: ${it.message}", Toast.LENGTH_LONG).show()
        }
}

@Preview(showBackground = true)
@Composable
fun AddCourseScreenPreview() {
    MaterialTheme {
        AddCourseScreen()
    }
}