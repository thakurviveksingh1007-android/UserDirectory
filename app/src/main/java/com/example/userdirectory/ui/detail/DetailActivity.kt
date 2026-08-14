package com.example.userdirectory.ui.detail

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.userdirectory.R
import com.example.userdirectory.data.model.Address
import com.example.userdirectory.data.model.User
import com.example.userdirectory.databinding.ActivityDetailBinding

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding

    private var user: User? = null

    companion object {
        const val EXTRA_USER = "extra_user"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        user = intent.getParcelableExtra(EXTRA_USER)

        if (user == null) {
            finish()
            return
        }

        setupUser(user!!)
        setupListeners(user!!)
    }

    private fun setupUser(user: User) {
        Glide.with(this)
            .load(user.image)
            .placeholder(R.drawable.ic_person)
            .error(R.drawable.ic_person)
            .into(binding.ivUser)

        binding.tvName.text = user.fullName()

        binding.tvBasicInfo.text = buildString {
            append(user.gender ?: "N/A")
            append("  •  ")
            append(user.age ?: "N/A")
            append("  •  ")
            append(user.bloodGroup ?: "N/A")
        }

        binding.tvUsername.text =
            "@${user.username ?: "N/A"}"

        binding.tvRole.text =
            user.role ?: "N/A"

        binding.tvPhone.text =
            user.phone ?: "N/A"

        binding.tvEmail.text =
            user.email ?: "N/A"

        binding.tvAddress.text =
            formatAddress(user.address)

        binding.tvUniversity.text =
            user.university ?: "N/A"

        binding.tvCardType.text =
            user.bank?.cardType ?: "N/A"

        binding.tvCardNumber.text =
            maskCardNumber(user.bank?.cardNumber)

        binding.tvExpiry.text =
            user.bank?.cardExpire ?: "N/A"

        binding.tvCurrency.text =
            user.bank?.currency ?: "N/A"

        binding.tvIban.text =
            user.bank?.iban ?: "N/A"

        binding.tvCompanyName.text =
            user.company?.name ?: "N/A"

        binding.tvCompanyTitle.text =
            user.company?.title ?: "N/A"

        binding.tvDepartment.text =
            user.company?.department ?: "N/A"

        binding.tvCompanyAddress.text =
            formatAddress(user.company?.address)

        binding.tvUserAgent.text =
            user.userAgent ?: "N/A"
    }


    private fun setupListeners(user: User) {

        binding.btnCall.setOnClickListener {

            val phone = user.phone

            if (!phone.isNullOrBlank()) {

                val intent = Intent(
                    Intent.ACTION_DIAL,
                    Uri.parse("tel:${Uri.encode(phone)}")
                )

                safelyStartActivity(intent)

            } else {
                showToast("Phone number not available")
            }
        }

        binding.btnEmail.setOnClickListener {

            val email = user.email

            if (!email.isNullOrBlank()) {

                val intent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse(
                        "mailto:${Uri.encode(email)}"
                    )
                }

                safelyStartActivity(intent)

            } else {
                showToast("Email address not available")
            }
        }


        binding.btnMap.setOnClickListener {
            openMap(user.address)
        }


        binding.btnCompanyMap.setOnClickListener {
            openMap(user.company?.address)
        }
    }


    private fun openMap(address: Address?) {

        if (address == null) {
            showToast("Address not available")
            return
        }

        val coordinates = address.coordinates

        val latitude = coordinates?.lat
        val longitude = coordinates?.lng

        if (latitude == null || longitude == null) {
            showToast("Location coordinates not available")
            return
        }

        val geoUri = Uri.parse(
            "geo:$latitude,$longitude?q=$latitude,$longitude"
        )

        val intent = Intent(
            Intent.ACTION_VIEW,
            geoUri
        )

        safelyStartActivity(intent)
    }


    private fun formatAddress(address: Address?): String {

        if (address == null) {
            return "N/A"
        }

        return listOfNotNull(
            address.address,
            address.city,
            address.state,
            address.postalCode,
            address.country
        )
            .filter { it.isNotBlank() }
            .joinToString(", ")
            .ifBlank { "N/A" }
    }


    private fun maskCardNumber(cardNumber: String?): String {

        if (cardNumber.isNullOrBlank()) {
            return "N/A"
        }

        val cleanNumber = cardNumber
            .replace(" ", "")
            .replace("-", "")

        return when {
            cleanNumber.length >= 4 -> {
                "**** **** **** ${cleanNumber.takeLast(4)}"
            }

            else -> {
                "****"
            }
        }
    }


    private fun safelyStartActivity(intent: Intent) {

        try {

            startActivity(intent)

        } catch (e: ActivityNotFoundException) {

            showToast("No suitable application found")
        }
    }


    private fun showToast(message: String) {

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}