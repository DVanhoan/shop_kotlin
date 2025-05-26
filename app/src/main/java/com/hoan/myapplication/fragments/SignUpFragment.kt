package com.hoan.myapplication.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.Navigation
import com.hoan.myapplication.utils.Extensions.toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.hoan.myapplication.R
import com.hoan.myapplication.databinding.FragmentSignupBinding

class SignUpFragment : Fragment(R.layout.fragment_signup) {

    private lateinit var binding: FragmentSignupBinding
    private lateinit var auth : FirebaseAuth



    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding = FragmentSignupBinding.bind(view)
        auth = FirebaseAuth.getInstance()






        binding.btnSignUp.setOnClickListener {

            if (
                binding.etEmailSignUp.text.isNotEmpty() &&
                binding.etNameSignUp.text.isNotEmpty() &&
                binding.etPasswordSignUp.text.isNotEmpty()
            ) {
                createUser(binding.etEmailSignUp.text.toString(),binding.etPasswordSignUp.text.toString())
            }
        }
        binding.tvNavigateToSignIn.setOnClickListener {
            Navigation.findNavController(view).navigate(R.id.action_signUpFragment_to_signInFragment)
        }


    }

    private fun createUser(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser!!.uid
                    val databaseReference = FirebaseDatabase.getInstance().getReference("Users")

                    val userMap = mapOf(
                        "id" to userId,
                        "name" to binding.etNameSignUp.text.toString(),
                        "email" to email
                    )

                    databaseReference.child(userId).setValue(userMap)
                        .addOnSuccessListener {
                            requireActivity().toast("User created successfully")

                            Navigation.findNavController(requireView())
                                .navigate(R.id.action_signUpFragment_to_mainFragment)
                        }
                        .addOnFailureListener { e ->
                            requireActivity().toast("Error: ${e.message}")
                        }
                } else {
                    requireActivity().toast(task.exception!!.localizedMessage ?: "Sign-up failed")
                }
            }
    }


}