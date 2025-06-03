package com.hoan.myapplication.fragments

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.hoan.myapplication.R
import com.hoan.myapplication.activities.SignInActivity
import com.hoan.myapplication.databinding.FragmentAccountBinding

class ProfileFragment : Fragment(R.layout.fragment_account) {
    private lateinit var binding : FragmentAccountBinding

    private lateinit var auth: FirebaseAuth


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding = FragmentAccountBinding.bind(view)
        auth = FirebaseAuth.getInstance()


        binding.btnLogOut.setOnClickListener {
            auth.signOut()
            val intent = Intent(requireContext(), SignInActivity::class.java)

            startActivity(intent)
            requireActivity().finish()
        }

    }


    companion object {
        fun newInstance() = ProfileFragment()
    }

}