
package cl.inacap.serverguard

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class DashboardActivity : AppCompatActivity() {

    private lateinit var database: DatabaseReference
    private lateinit var conexion: DatabaseReference
    private lateinit var datosListener: ValueEventListener
    private lateinit var conexionListener: ValueEventListener

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { vista, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            vista.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        if (FirebaseAuth.getInstance().currentUser == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        val tvEstado = findViewById<TextView>(R.id.tvEstado)
        val tvTemperatura = findViewById<TextView>(R.id.tvTemperatura)
        val tvHumedad = findViewById<TextView>(R.id.tvHumedad)
        val tvAlerta = findViewById<TextView>(R.id.tvAlerta)
        val tvModoLed = findViewById<TextView>(R.id.tvModoLed)

        val btnEncenderLed = findViewById<Button>(R.id.btnEncenderLed)
        val btnModoAutomatico = findViewById<Button>(R.id.btnModoAutomatico)
        val btnCerrarSesion = findViewById<Button>(R.id.btnCerrarSesion)

        btnEncenderLed.isEnabled = false
        btnModoAutomatico.isEnabled = false

        val firebase = FirebaseDatabase.getInstance(
            "https://serverguard-a2c14-default-rtdb.firebaseio.com"
        )

        database = firebase.getReference("serverguard")
        conexion = firebase.getReference(".info/connected")

        conexionListener = object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {
                val conectado = snapshot.getValue(Boolean::class.java) == true

                btnEncenderLed.isEnabled = conectado
                btnModoAutomatico.isEnabled = conectado

                if (conectado) {
                    tvEstado.text = "Firebase conectado"
                    tvEstado.setTextColor(Color.parseColor("#166534"))
                } else {
                    tvEstado.text = "Sin conexión"
                    tvEstado.setTextColor(Color.RED)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                tvEstado.text = "Error de conexión"
                btnEncenderLed.isEnabled = false
                btnModoAutomatico.isEnabled = false
            }
        }

        conexion.addValueEventListener(conexionListener)

        datosListener = object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                val temperatura = snapshot.child("temperatura")
                    .getValue(Double::class.java)

                val humedad = snapshot.child("humedad")
                    .getValue(Double::class.java)

                val modoManual = snapshot.child("modoManual")
                    .getValue(Boolean::class.java) ?: false

                tvTemperatura.text = if (temperatura != null) {
                    "$temperatura °C"
                } else {
                    "-- °C"
                }

                tvHumedad.text = if (humedad != null) {
                    "$humedad %"
                } else {
                    "-- %"
                }

                if (temperatura == null || humedad == null) {
                    tvAlerta.text = "Datos incompletos"
                    tvAlerta.setTextColor(Color.GRAY)
                } else if (temperatura >= 30 || humedad >= 70) {
                    tvAlerta.text = "Alerta activa"
                    tvAlerta.setTextColor(Color.RED)
                } else {
                    tvAlerta.text = "Sin alertas"
                    tvAlerta.setTextColor(Color.parseColor("#166534"))
                }

                if (modoManual) {
                    tvModoLed.text = "Modo manual solicitado"
                    tvModoLed.setTextColor(Color.RED)
                } else {
                    tvModoLed.text = "Modo automático"
                    tvModoLed.setTextColor(Color.parseColor("#166534"))
                }
            }

            override fun onCancelled(error: DatabaseError) {
                tvTemperatura.text = "-- °C"
                tvHumedad.text = "-- %"
                tvAlerta.text = "Error al leer los datos"
                tvAlerta.setTextColor(Color.RED)
                tvModoLed.text = "Modo desconocido"
            }
        }

        database.addValueEventListener(datosListener)

        btnEncenderLed.setOnClickListener {
            database.child("modoManual").setValue(true)
                .addOnSuccessListener {
                    Toast.makeText(
                        this,
                        "Orden de encendido enviada",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                .addOnFailureListener {
                    Toast.makeText(
                        this,
                        "Error al enviar la orden",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }

        btnModoAutomatico.setOnClickListener {
            database.child("modoManual").setValue(false)
                .addOnSuccessListener {
                    Toast.makeText(
                        this,
                        "Modo automático solicitado",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                .addOnFailureListener {
                    Toast.makeText(
                        this,
                        "Error al cambiar el modo",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }

        btnCerrarSesion.setOnClickListener {

            FirebaseAuth.getInstance().signOut()

            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
            finish()
        }
    }

    override fun onDestroy() {

        if (::database.isInitialized && ::datosListener.isInitialized) {
            database.removeEventListener(datosListener)
        }

        if (::conexion.isInitialized && ::conexionListener.isInitialized) {
            conexion.removeEventListener(conexionListener)
        }

        super.onDestroy()
    }
}
