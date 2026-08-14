package com.example.userdirectory.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class UserResponse(
    val users: List<User>? = emptyList(),
    val total: Int? = null,
    val skip: Int? = null,
    val limit: Int? = null
) : Parcelable

@Parcelize
data class User(
    val id: Int? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    val age: Int? = null,
    val gender: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val image: String? = null,
    val bloodGroup: String? = null,
    val university: String? = null,
    val address: Address? = null,
    val bank: Bank? = null,
    val company: Company? = null,
    val userAgent: String? = null,
    val role: String? = null,
    val username: String? = null
) : Parcelable {
    fun  fullName(): String {
        return listOfNotNull(firstName, lastName)
            .joinToString(" ")
            .ifBlank { "N/A" }
    }
}

@Parcelize
data class Address(
    val address: String? = null,
    val city: String? = null,
    val state: String? = null,
    val postalCode: String? = null,
    val country: String? = null,
    val coordinates: Coordinates? = null
) : Parcelable

@Parcelize
data class Coordinates(
    val lat: Double? = null,
    val lng: Double? = null
) : Parcelable

@Parcelize
data class Bank(
    val cardExpire: String? = null,
    val cardNumber: String? = null,
    val cardType: String? = null,
    val currency: String? = null,
    val iban: String? = null
) : Parcelable

@Parcelize
data class Company(
    val department: String? = null,
    val name: String? = null,
    val title: String? = null,
    val address: Address? = null
) : Parcelable
