package com.example.lab4_aniq;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.FirebaseApp;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText editTextName;
    Button buttonAdd;
    DatabaseReference databaseCourses;
    ArrayList<Course> courseList;
    ListView listViewCourses;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        FirebaseApp.initializeApp(this);

        // Initialize database reference
        databaseCourses = FirebaseDatabase.getInstance().getReference("courses");

        // Initialize variables from XML layout
        editTextName = (EditText) findViewById(R.id.editTextName);
        buttonAdd = (Button) findViewById(R.id.buttonAddData);
        listViewCourses = (ListView) findViewById(R.id.ListViewCourses);
        courseList = new ArrayList<Course>();


        buttonAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                addCourse();
            }
        });
    }

    private void addCourse() {
        String name = editTextName.getText().toString().trim();


        if (!TextUtils.isEmpty(name)) {
            String id = databaseCourses.push().getKey();
            Course course = new Course(id, name);
            databaseCourses.child(id).setValue(course);

            Toast.makeText(this, "Data added", Toast.LENGTH_LONG).show();
            editTextName.setText(""); // Reset text field
        } else {
            Toast.makeText(this, "Please enter data", Toast.LENGTH_LONG).show(); // Validation message
        }
    }

    @Override
    protected void onStart() {
        super.onStart();

        databaseCourses.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                courseList.clear(); // Clear old data


                for (DataSnapshot postSnapshot : dataSnapshot.getChildren()) {
                    Course course = postSnapshot.getValue(Course.class); // Get the course
                    courseList.add(course); // Add to list
                }


                CourseList courseAdapter = new CourseList(MainActivity.this, courseList);
                listViewCourses.setAdapter(courseAdapter);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });
    }
}