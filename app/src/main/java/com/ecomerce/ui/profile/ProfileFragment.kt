package com.ecomerce.ui.profile

import android.app.AlertDialog
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.transition.AutoTransition
import android.transition.TransitionManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.ecomerce.R
import com.ecomerce.data.dto.ProductDto
import com.ecomerce.databinding.FragmentProfileBinding
import com.ecomerce.domain.model.data.User
import com.ecomerce.ui.adapter.ProductAdapter
import com.ecomerce.ui.adapter.ProfileAddressAdapter
import com.ecomerce.ui.address.AddressViewModel
import com.ecomerce.ui.favorites.FavoritesViewModel
import com.google.android.material.textfield.TextInputLayout
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels()
    private val addressViewModel: AddressViewModel by viewModels()
    private val favoritesViewModel: FavoritesViewModel by viewModels()

    private lateinit var adapterCurrent: ProductAdapter
    private lateinit var addressAdapter: ProfileAddressAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupObservers()
        setupClickListeners()
    }

    private fun setupObservers() {
        // User observer
        viewModel.user.observe(viewLifecycleOwner) { user ->
            binding.tvProfileName.text = user.username
            binding.tvProfileGender.text = user.gender

            when (user.gender) {
                "Male" -> {
                    binding.tvProfileGender.setTextColor(ContextCompat.getColor(requireContext(), R.color.secondaryColor))
                    binding.profileImageView.setBackgroundResource(R.drawable.blue_circle)
                    binding.profileImageView.setImageResource(R.drawable.ic_person)
                }
                "Female" -> {
                    binding.tvProfileGender.setTextColor(ContextCompat.getColor(requireContext(), R.color.pink))
                    binding.profileImageView.setBackgroundResource(R.drawable.pink_circle)
                    binding.profileImageView.setImageResource(R.drawable.ic_person_woman)
                }
            }

            binding.buttonProfileEditProfile.setOnClickListener {
                showEditProfileDialog(user)
            }
        }

        // Address observer
        addressViewModel.addressList.observe(viewLifecycleOwner) { addressList ->
            if (addressList.isNullOrEmpty()) {
                binding.tvNoAddress.visibility = View.VISIBLE
                binding.rvAddresses.visibility = View.GONE
            } else {
                binding.tvNoAddress.visibility = View.GONE
                binding.rvAddresses.visibility = View.VISIBLE
                addressAdapter = ProfileAddressAdapter(addressList, requireContext(), addressViewModel)
                binding.rvAddresses.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
                binding.rvAddresses.adapter = addressAdapter
            }
        }

        // Orders observer
        viewModel.orderList.observe(viewLifecycleOwner) { orderList ->
            if (orderList.isNullOrEmpty()) {
                binding.layoutNoOrder.visibility = View.VISIBLE
                binding.cvCurrentOrder.visibility = View.GONE
            } else {
                binding.layoutNoOrder.visibility = View.GONE
                binding.cvCurrentOrder.visibility = View.VISIBLE
                adapterCurrent = ProductAdapter(orderList as MutableList<ProductDto>, requireContext(), layoutInflater, favoritesViewModel)
                binding.rvCurrentOrders.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
                binding.rvCurrentOrders.adapter = adapterCurrent
            }
        }
    }

    private fun setupClickListeners() {
        // Sign out
        binding.btnSignOut.setOnClickListener {
            viewModel.signOut()
            it.findNavController().apply {
                popBackStack(R.id.nav_graph, true)
                navigate(R.id.nav_graph)
            }
        }

        // Go Home
        binding.btnGoHome.setOnClickListener {
            it.findNavController().navigate(R.id.homeFragment)
        }

        // Expand addresses
        binding.btnOpenAddresses.setOnClickListener {
            if (binding.expandableLayoutAddresses.isGone) {
                TransitionManager.beginDelayedTransition(binding.cvProfileAddresses, AutoTransition())
                binding.expandableLayoutAddresses.visibility = View.VISIBLE
                binding.btnOpenAddresses.animate().rotationX(180f).duration = 500
            } else {
                TransitionManager.beginDelayedTransition(binding.cvProfileAddresses, AutoTransition())
                binding.expandableLayoutAddresses.visibility = View.GONE
                binding.btnOpenAddresses.animate().rotationX(0f).duration = 500
            }
        }
    }

    private fun showEditProfileDialog(user: User) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_edit_profile, null)
        val dialog = AlertDialog.Builder(context).setView(dialogView).create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(android.graphics.Color.TRANSPARENT))
        dialog.setCancelable(true)

        val etName = dialogView.findViewById<TextInputLayout>(R.id.etEditName)
        val etNumber = dialogView.findViewById<TextInputLayout>(R.id.etEditNumber)

        etName.editText?.setText(user.username)
        etNumber.editText?.setText(user.number)

        dialogView.findViewById<ImageView>(R.id.btnCloseDialog).setOnClickListener { dialog.dismiss() }

        dialogView.findViewById<Button>(R.id.btnEditProfile).setOnClickListener {
            val name = etName.editText?.text.toString().trim()
            val number = etNumber.editText?.text.toString().trim()
            if (name.isNotEmpty() && number.isNotEmpty()) {
                val updatedUser: HashMap<String, Any> = hashMapOf(
                    "email" to user.email,
                    "username" to name,
                    "password" to user.password,
                    "number" to number,
                    "gender" to user.gender
                )
                viewModel.updateUser(updatedUser)
                dialog.dismiss()
                Toast.makeText(requireContext(), "Profile Updated", Toast.LENGTH_SHORT).show()
            } else {
                if (name.isEmpty()) etName.error = "Please enter your name"
                if (number.isEmpty()) etNumber.error = "Please enter your number"
                Toast.makeText(requireContext(), "Fill all fields", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}