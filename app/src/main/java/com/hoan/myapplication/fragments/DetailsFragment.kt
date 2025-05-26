package com.hoan.myapplication.fragments

import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.navigation.Navigation
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.hoan.myapplication.utils.Extensions.toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.hoan.myapplication.R
import com.hoan.myapplication.adapters.SizeAdapter
import com.hoan.myapplication.adapters.SizeOnClickInterface
import com.hoan.myapplication.databinding.FragmentDetailspageBinding
import com.hoan.myapplication.models.Order
import com.hoan.myapplication.models.Product

class DetailsFragment : Fragment(R.layout.fragment_detailspage), SizeOnClickInterface {

    private lateinit var binding: FragmentDetailspageBinding
    private lateinit var productDatabaseReference: DatabaseReference
    private lateinit var sizeAdapter: SizeAdapter
    private lateinit var auth: FirebaseAuth
    private val args: DetailsFragmentArgs by navArgs()

    private lateinit var currentUID :  String
    private lateinit var orderImageUrl:String
    private lateinit var orderName:String
    private var orderSize:String?  = null
    private var orderQuantity:Int  = 1
    private lateinit var orderPrice:String


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentDetailspageBinding.bind(view)

        productDatabaseReference = FirebaseDatabase.getInstance().getReference("products")

        val productId = args.productId
        auth = FirebaseAuth.getInstance()

        currentUID = auth.currentUser?.uid ?: ""

        binding.detailActualToolbar.setNavigationOnClickListener {
            Navigation.findNavController(requireView()).popBackStack()
        }


        val valueEvent = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                if (snapshot.exists()) {
                    for (dataSnapshot in snapshot.children) {
                        val products = dataSnapshot.getValue(Product::class.java)

                        if (products!!.id == productId) {
                            Glide
                                .with(requireContext())
                                .load(products.imageUrl)
                                .into(binding.ivDetails)

                            orderImageUrl = products.imageUrl!!
                            orderName = products.name!!
                            orderPrice = products.price!!

                            binding.tvDetailsProductPrice.text = "₹${products.price}"
                            binding.tvDetailsProductName.text = "${products.brand} ${products.name}"
                            binding.tvDetailsProductDescription.text = products.description
                        }
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                requireActivity().toast(error.message)
            }

        }


        productDatabaseReference.addValueEventListener(valueEvent)


        val sizeList = ArrayList<String>()
        sizeList.add("5")
        sizeList.add("6")
        sizeList.add("7")
        sizeList.add("8")
        sizeList.add("9")
        sizeList.add("10")


        sizeAdapter = SizeAdapter(requireContext() , sizeList , this)
        binding.rvSelectSize.adapter = sizeAdapter


        binding.btnDetailsAddToCart.setOnClickListener {

            if (auth.currentUser == null) {
                requireActivity().toast("Bạn cần đăng nhập để thêm vào giỏ hàng.")
                Navigation.findNavController(view).navigate(R.id.action_detailsFragment_to_signInFragment)
                return@setOnClickListener
            }

            val orderedProduct = Order(
                id = null,
                uid = currentUID,
                pid = productId,
                imageUrl = orderImageUrl,
                name = orderName,
                size = orderSize,
                quantity = orderQuantity,
                price = orderPrice
            )

            if(orderSize.isNullOrBlank()){
                requireActivity().toast("Select Size")
            }else{
                addDataToOrdersDatabase(orderedProduct)

                Navigation.findNavController(view).navigate(R.id.action_detailsFragment_to_cartFragment)
            }


        }

    }

    private fun addDataToOrdersDatabase(orderedProduct: Order) {
        val orderDatabaseReference = FirebaseDatabase.getInstance().getReference("orders")

        val orderId = orderDatabaseReference.push().key
        orderedProduct.id = orderId

        orderDatabaseReference.child(orderId!!).setValue(orderedProduct)
            .addOnSuccessListener {
                requireActivity().toast("Order successfully added to database!")
            }
            .addOnFailureListener { e ->
                requireActivity().toast("Failed to add order: ${e.localizedMessage}")
            }
    }


    override fun onClickSize(button: Button , position :Int) {
        orderSize = button.text.toString()
        requireActivity().toast("Size ${button.text} Selected")
    }

}