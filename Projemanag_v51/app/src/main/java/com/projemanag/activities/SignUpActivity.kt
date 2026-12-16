package com.projemanag.activities

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.projemanag.R
import com.projemanag.databinding.ActivitySignUpBinding
import com.projemanag.firebase.FirestoreClass
import com.projemanag.model.User

class SignUpActivity : BaseActivity() {

    // 'binding' is a variable that holds a link to the screen's layout, so the code can reach the buttons, text boxes, and other parts of the screen by name.
    private lateinit var binding: ActivitySignUpBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Android already has a built-in onCreate that every screen gets. Our screens write their own onCreate to replace it with the code for that screen. override is the keyword that says, "I'm replacing the built-in one."

        binding = ActivitySignUpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        setSupportActionBar(binding.toolbarSignUpActivity)
        val actionBar = supportActionBar
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true)
            actionBar.setHomeAsUpIndicator(R.drawable.ic_white_color_back_24dp)
        }
        binding.toolbarSignUpActivity.setNavigationOnClickListener { onBackPressed() }

        binding.btnSignUp.setOnClickListener {
            registerUser()
        }
    }

    private fun registerUser() {
        val name: String = binding.etName.text.toString().trim { it <= ' ' }
        val email: String = binding.etEmail.text.toString().trim { it <= ' ' }
        val password: String = binding.etPassword.text.toString().trim { it <= ' ' }

        if (validateForm(name, email, password)) {
            showProgressDialog(resources.getString(R.string.please_wait))

            auth.createUserWithEmailAndPassword(email, password) // asks Firebase to create a new account with that email and password.
                .addOnCompleteListener(this) { task -> // tells the app what to do when Firebase finishes.

                    if (task.isSuccessful) { // checks that the name, email, and password were filled in correctly. The code below runs only if the check passes.
                        val firebaseUser: FirebaseUser = task.result!!.user!! // gets the new user's account info
                        val registeredEmail = firebaseUser.email!!
                        val user = User(firebaseUser.uid, name, registeredEmail)
                        FirestoreClass().registerUser(this@SignUpActivity, user) // saves that user to the database.
                    } else {
                        hideProgressDialog()
                        Toast.makeText(
                            this@SignUpActivity,
                            task.exception!!.message,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
        }
    }

    private fun validateForm(name: String, email: String, password: String): Boolean {
        // This function checks that the name, email, and password aren't empty. It returns true if everything is filled in, and false if something is missing.
        return when {
            TextUtils.isEmpty(name) -> {
                Toast.makeText(this, "Please enter a name.", Toast.LENGTH_SHORT).show()
                false
            }
            TextUtils.isEmpty(email) -> {
                Toast.makeText(this, "Please enter an email address.", Toast.LENGTH_SHORT).show()
                false
            }
            TextUtils.isEmpty(password) -> {
                Toast.makeText(this, "Please enter a password.", Toast.LENGTH_SHORT).show()
                false
            }
            else -> true
        }
    }

    fun userRegistrationSuccess() {
        hideProgressDialog()
        Toast.makeText(
            this@SignUpActivity,
            "User registered successfully",
            Toast.LENGTH_SHORT
        ).show()
        startActivity(Intent(this@SignUpActivity, MainActivity::class.java))
        finish()
    }
}