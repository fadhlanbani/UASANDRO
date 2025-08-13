package edu.fadhlan.uasandro

import android.os.Bundle
import android.content.Intent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import edu.fadhlan.uasandro.registration.RegistrationActivity
import edu.fadhlan.uasandro.tracking.TrackingActivity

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

        findViewById<MaterialButton>(R.id.btnOpenRegistration).setOnClickListener {
            startActivity(Intent(this, RegistrationActivity::class.java))
        }
        findViewById<MaterialButton>(R.id.btnOpenTracking).setOnClickListener {
            startActivity(Intent(this, TrackingActivity::class.java))
        }
        findViewById<MaterialButton?>(R.id.btnOpenAbout)?.setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }
    }
}