package com.johel.a14_firebaseaccess.ui.users

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.johel.a14_firebaseaccess.R
import java.util.Date

const val valorIntentSignup = 1

class LoginActivity : AppCompatActivity() {

    var auth = FirebaseAuth.getInstance()
    var db = FirebaseFirestore.getInstance()

    private lateinit var btnAutenticar: Button
    private lateinit var txtEmail: EditText
    private lateinit var txtContra: EditText
    private lateinit var txtRegister: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        btnAutenticar = findViewById(R.id.btnAutenticar)
        txtEmail = findViewById(R.id.txtEmail)
        txtContra = findViewById(R.id.txtContra)
        txtRegister = findViewById(R.id.txtRegister)

        txtRegister.setOnClickListener {
            goToSignup()
        }

        // 🔥 Step 16 – Nuevo comportamiento del botón Autenticar
        btnAutenticar.setOnClickListener {
            if (txtEmail.text.isNotEmpty() && txtContra.text.isNotEmpty()) {

                auth.signInWithEmailAndPassword(
                    txtEmail.text.toString(),
                    txtContra.text.toString()
                ).addOnCompleteListener {

                    if (it.isSuccessful) {

                        val dt: Date = Date()

                        val userUpdate = hashMapOf(
                            "ultAcceso" to dt.toString()
                        )

                        // 🔥 Actualiza el campo ultAcceso en Firestore
                        db.collection("datosUsuarios")
                            .whereEqualTo("idemp", it.result?.user?.uid.toString())
                            .get()
                            .addOnSuccessListener { documentReference ->
                                documentReference.forEach { document ->
                                    db.collection("datosUsuarios")
                                        .document(document.id)
                                        .update(userUpdate as Map<String, Any>)
                                }
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(
                                    this,
                                    "Error al actualizar los datos del usuario",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                        // Guardar en SharedPreferences
                        val prefe = this.getSharedPreferences("appData", Context.MODE_PRIVATE)
                        val editor = prefe.edit()
                        editor.putString("email", txtEmail.text.toString())
                        editor.putString("contra", txtContra.text.toString())
                        editor.commit()

                        // Regresar al MainActivity
                        Intent().let {
                            setResult(Activity.RESULT_OK)
                            finish()
                        }

                    } else {
                        showAlert("Error", "Al autenticar el usuario")
                    }

                }

            } else {
                showAlert("Error", "El correo electrónico y contraseña no pueden estar vacíos")
            }
        }
    }

    // 🔥 Step 16 – Usar startActivityForResult
    private fun goToSignup() {
        val intent = Intent(this, SignupActivity::class.java)
        startActivityForResult(intent, valorIntentSignup)
    }

    // 🔥 Step 16 – Recibir resultado del registro
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == Activity.RESULT_OK) {
            Intent().let {
                setResult(Activity.RESULT_OK)
                finish()
            }
        }
    }

    private fun showAlert(titu: String, mssg: String) {
        val diagMessage = AlertDialog.Builder(this)
        diagMessage.setTitle(titu)
        diagMessage.setMessage(mssg)
        diagMessage.setPositiveButton("Aceptar", null)

        val diagVentana: AlertDialog = diagMessage.create()
        diagVentana.show()
    }
}
