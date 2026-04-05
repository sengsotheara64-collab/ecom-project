package com.ecomerce.ui.payment

import android.Manifest
import android.app.AlertDialog
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.TaskStackBuilder
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.airbnb.lottie.LottieAnimationView
import com.ecomerce.R
import com.ecomerce.databinding.FragmentPaymentBinding
import com.ecomerce.ui.MainActivity
import com.ecomerce.ui.shopping_cart.ShoppingCartViewModel
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.*

@AndroidEntryPoint
class PaymentFragment : Fragment() {

    private var _binding: FragmentPaymentBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PaymentViewModel by viewModels()
    private val cartViewModel: ShoppingCartViewModel by viewModels()

    private val formatter = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())

    private val CHANNEL_ID = "order_channel"
    private val CHANNEL_NAME = "Orders"
    private val NOTIF_ID = 1

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentPaymentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        super.onViewCreated(view, savedInstanceState)

        observeCart()

        binding.btnPlaceOrder.setOnClickListener {

            val address = binding.etAddress.text.toString()
            val phone = binding.etPhone.text.toString()

            if (address.isEmpty()) {
                binding.addressInputLayout.error = "Please enter delivery address"
                return@setOnClickListener
            } else {
                binding.addressInputLayout.error = null
            }

            if (phone.isEmpty()) {
                binding.phoneInputLayout.error = "Please enter phone number"
                return@setOnClickListener
            } else {
                binding.phoneInputLayout.error = null
            }

            completeOrder(address, phone)

        }

    }

    private fun observeCart() {

        cartViewModel.basketList.observe(viewLifecycleOwner) { list ->

            var total = 0

            list.forEach {
                total += it.price * it.piece
            }

            binding.tvTotalPrice.text = "$$total"
        }

    }

    private fun completeOrder(address: String, phone: String) {

        cartViewModel.basketList.value?.forEach {

            val newStock = it.stock - it.piece

            val order = hashMapOf<Any, Any>(

                "id" to it.id,
                "productName" to it.productName,
                "price" to it.price,
                "brand" to it.brand,
                "picUrl" to it.picUrl,
                "description" to it.description,
                "piece" to it.piece,
                "rate" to it.rate,
                "stock" to it.stock,
                "address" to address,
                "phone" to phone,
                "paymentType" to "Cash On Delivery",
                "order_status" to "Preparing",
                "order_time" to formatter.format(Date())

            )

            viewModel.reduceStock(it.id, newStock)
            viewModel.deleteFromBasket(it.productName)
            viewModel.addToOrders(it.productName, order)

        }

        showSuccessDialog()
        sendNotification()

    }

    private fun showSuccessDialog() {

        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.payment_done_dialog, null)

        val builder = AlertDialog.Builder(requireContext())
        builder.setView(dialogView)

        val dialog = builder.create()

        val animation =
            dialogView.findViewById<LottieAnimationView>(R.id.paymentCompletedAnim)

        val button =
            dialogView.findViewById<Button>(R.id.btnPaymentCompleted)

        animation.playAnimation()

        button.setOnClickListener {

            findNavController().navigate(R.id.main_graph)
            dialog.dismiss()

        }

        dialog.show()

    }

    private fun sendNotification() {

        createNotificationChannel()

        val intent = Intent(requireContext(), MainActivity::class.java)

        val pendingIntent = TaskStackBuilder.create(requireContext()).run {

            addNextIntentWithParentStack(intent)

            getPendingIntent(
                0,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

        }

        val notification = NotificationCompat.Builder(requireContext(), CHANNEL_ID)
            .setContentTitle("Order placed successfully")
            .setContentText("Your order will arrive soon")
            .setSmallIcon(R.drawable.ic_logo_24)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        NotificationManagerCompat.from(requireContext())
            .notify(NOTIF_ID, notification)

    }

    private fun createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            )

            channel.enableLights(true)
            channel.lightColor = Color.GREEN

            val manager = requireContext()
                .getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            manager.createNotificationChannel(channel)

        }

    }

    override fun onDestroyView() {

        super.onDestroyView()
        _binding = null

    }

}