package com.example.practica8

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class MainActivity : AppCompatActivity() {
    
    private lateinit var userRef: DatabaseReference
    private lateinit var nameEditText: EditText
    private lateinit var lastNameEditText: EditText
    private lateinit var ageEditText: EditText
    private lateinit var listTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize Firebase
        userRef = FirebaseDatabase.getInstance().getReference("Users")

        // Initialize Views
        nameEditText = findViewById(R.id.et_name)
        lastNameEditText = findViewById(R.id.et_lastName)
        ageEditText = findViewById(R.id.et_age)
        listTextView = findViewById(R.id.list_textView)
        
        val btnSave: Button = findViewById(R.id.save_button)
        btnSave.setOnClickListener { saveUserFromForm() }

        // Set up Firebase listener
        userRef.addChildEventListener(object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                try {
                    val user = snapshot.getValue(User::class.java)
                    user?.let { addUserToText(it) }
                } catch (e: Exception) {
                    // Skip data that doesn't match the User class structure
                }
            }

            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onChildRemoved(snapshot: DataSnapshot) {}
            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun saveUserFromForm() {
        val firstName = nameEditText.text.toString().trim()
        val lastName = lastNameEditText.text.toString().trim()
        val age = ageEditText.text.toString().trim()

        if (firstName.isEmpty() || lastName.isEmpty() || age.isEmpty()) {
            return
        }

        val user = User(firstName, lastName, age)
        userRef.push().setValue(user)

        // Clear input fields
        nameEditText.text.clear()
        lastNameEditText.text.clear()
        ageEditText.text.clear()
    }

    private fun addUserToText(user: User) {
        val currentText = listTextView.text.toString()
        val newText = "$currentText${user}\n"
        listTextView.text = newText
    }
}
