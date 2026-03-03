package com.example.kotlinandxml

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

import android.widget.Button
import android.widget.EditText
import android.widget.TextView
//import android.widget.Toast
//import org.w3c.dom.Text

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val welcomeBtn: Button = findViewById(R.id.welcome_btn)

        val uname = findViewById<EditText>(R.id.editTextText)
        val num1 = findViewById<EditText>(R.id.editTextNumber)
        val num2 = findViewById<EditText>(R.id.editTextNumber2)

        val text = findViewById<TextView>(R.id.textView2)

        welcomeBtn.setOnClickListener {
            val name = uname.text.toString()
            val n1 = num1.text.toString().toIntOrNull() ?: 0
            val n2 = num2.text.toString().toIntOrNull() ?: 0

            val sum = n1 + n2

            text.text = getString(R.string.greeting, name, sum)
//            Toast.makeText(this,"Welcome! to my Application", Toast.LENGTH_SHORT).show()
        }
    }

}