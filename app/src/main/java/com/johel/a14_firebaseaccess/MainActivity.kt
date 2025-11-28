package com.johel.a14_firebaseaccess

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ListView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// Firebase imports
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

// App imports
import com.johel.a14_firebaseaccess.entities.cls_Category
import com.johel.a14_firebaseaccess.ui.users.CategoryAdapter
import com.johel.a14_firebaseaccess.ui.users.LoginActivity




const val valorIntentLogin = 1

class MainActivity : AppCompatActivity() {

    // 🔥 Step 24 – variables agregadas
    var db = FirebaseFirestore.getInstance()
    var TAG = "YorkTestingApp"

    var auth = FirebaseAuth.getInstance()
    var email: String? = null
    var contra: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Obtener datos locales
        val prefe = getSharedPreferences("appData", Context.MODE_PRIVATE)
        email = prefe.getString("email", "")
        contra = prefe.getString("contra", "")

        if (email.toString().trim { it <= ' ' }.isEmpty()) {

            // Step 17 – login con resultado
            val intent = Intent(this, LoginActivity::class.java)
            startActivityForResult(intent, valorIntentLogin)

        } else {

            val uid: String = auth.uid.toString()

            if (uid == "null") {
                auth.signInWithEmailAndPassword(email.toString(), contra.toString())
                    .addOnCompleteListener {
                        if (it.isSuccessful) {
                            Toast.makeText(this, "Autenticación correcta", Toast.LENGTH_SHORT).show()
                        }
                    }
            }

            // 🔥 Ahora sí llama a Firestore
            obtenerDatos()
        }
    }

    // 🔥 Step 24 – Reemplazo total de obtenerDatos()
    private fun obtenerDatos() {

        var coleccion: ArrayList<cls_Category?> = ArrayList()
        var listaView: ListView = findViewById(R.id.lstCategories)

        db.collection("Categories")
            .orderBy("CategoryID")
            .get()
            .addOnCompleteListener { docc ->

                if (docc.isSuccessful) {

                    for (document in docc.result!!) {
                        Log.d(TAG, document.id + " => " + document.data)

                        val datos = cls_Category(
                            document.data["CategoryID"].toString().toInt(),
                            document.data["CategoryName"].toString(),
                            document.data["Description"].toString(),
                            document.data["urlImage"].toString()
                        )

                        coleccion.add(datos)
                    }

                    val adapter = CategoryAdapter(this, coleccion)
                    listaView.adapter = adapter

                } else {
                    Log.w(TAG, "Error getting documents.", docc.exception)
                }
            }
    }
}
