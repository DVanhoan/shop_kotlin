package com.hoan.myapplication.fragments

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.Navigation
import androidx.recyclerview.widget.LinearLayoutManager
import com.hoan.myapplication.utils.Extensions.toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.hoan.myapplication.R
import com.hoan.myapplication.adapters.CartAdapter
import com.hoan.myapplication.databinding.FragmentCartpageBinding
import com.hoan.myapplication.models.Cart

class CartFragment : Fragment(R.layout.fragment_cartpage), CartAdapter.OnLongClickRemove {

    private lateinit var binding: FragmentCartpageBinding
    private lateinit var cartList: ArrayList<Cart>
    private lateinit var auth: FirebaseAuth
    private lateinit var adapter: CartAdapter
    private var subTotalPrice = 0
    private var totalPrice = 240

    private var orderDatabaseReference = FirebaseDatabase.getInstance().getReference("orders")

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding = FragmentCartpageBinding.bind(view)
        auth = FirebaseAuth.getInstance()

        binding.cartActualToolbar.setNavigationOnClickListener {
            Navigation.findNavController(requireView()).popBackStack()
        }


        val layoutManager = LinearLayoutManager(context)


        cartList = ArrayList()

        retrieveCartItems()



        adapter = CartAdapter(requireContext(),cartList ,this)
        binding.rvCartItems.adapter = adapter
        binding.rvCartItems.layoutManager = layoutManager



        binding.btnCartCheckout.setOnClickListener {
            requireActivity().toast("Whooooa!! You've Ordered Products worth ${totalPrice}\n Your Product will be delivered in next 7 days")
            cartList.clear()
            binding.tvLastSubTotalprice.text ="0"
            binding.tvLastTotalPrice.text ="Min 1 product is Required"
            binding.tvLastTotalPrice.setTextColor(Color.RED)
            adapter.notifyDataSetChanged()
        }


    }




    private fun retrieveCartItems() {
        val databaseReference = FirebaseDatabase.getInstance().getReference("orders")

        databaseReference.orderByChild("uid").equalTo(auth.currentUser!!.uid)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    cartList.clear()
                    var subTotal = 0
                    if (snapshot.exists()) {
                        for (data in snapshot.children) {
                            val order = data.getValue(Cart::class.java)
                            cartList.add(order!!)
                            subTotal += order.price!!.toInt()
                        }
                        subTotalPrice = subTotal
                        totalPrice = subTotal

                        binding.tvLastSubTotalprice.text = subTotalPrice.toString()
                        binding.tvLastTotalPrice.text = totalPrice.toString()
                        binding.tvLastSubTotalItems.text = "Subtotal Items(${cartList.size})"

                        adapter.notifyDataSetChanged()
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    requireActivity().toast("Error: ${error.message}")
                }
            })
    }



    override fun onLongRemove(item: Cart, position: Int) {
        orderDatabaseReference
            .orderByChild("uid")
            .equalTo(item.uid)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    for (orderSnapshot in snapshot.children) {
                        val order = orderSnapshot.getValue(Cart::class.java)

                        if (order != null && order.pid == item.pid && order.size == item.size) {
                            orderSnapshot.ref.removeValue()
                                .addOnSuccessListener {
                                    cartList.removeAt(position)
                                    adapter.notifyItemRemoved(position)
                                    requireActivity().toast("Removed Successfully!")
                                }
                                .addOnFailureListener {
                                    requireActivity().toast("Failed to remove")
                                }
                            return
                        }
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    requireActivity().toast("Error: ${error.message}")
                }
            })
    }





}