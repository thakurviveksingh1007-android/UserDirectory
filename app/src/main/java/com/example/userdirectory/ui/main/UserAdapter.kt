package com.example.userdirectory.ui.main

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.app.OnUserLeaveHintProvider
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.userdirectory.R
import com.example.userdirectory.data.model.User
import com.example.userdirectory.databinding.ItemUserBinding

class UserAdapter(
    private val onUserClick: (User) -> Unit
) : ListAdapter<User, UserAdapter.UserViewHolder>(DiffCallback()) {
    override fun onCreateViewHolder(
        parent: ViewGroup, viewType: Int
    ): UserAdapter.UserViewHolder {
        val binding = ItemUserBinding.inflate(
            LayoutInflater.from(parent.context), parent,
            false
        )
        return UserViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: UserAdapter.UserViewHolder, position: Int
    ) {
        holder.bind(getItem(position))
    }

    inner class UserViewHolder(
        private val binding: ItemUserBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(user: User) {

            binding.tvName.text = user.fullName()
            binding.tvEmail.text = user.email ?: "N/A"
            binding.tvRole.text = user.role ?: "N/A"
            binding.tvAge.text = "Age: ${user.age ?: "N/A"}"

            Glide.with(binding.ivUser.context)
                .load(user.image)
                .placeholder(R.drawable.ic_person)
                .error(R.drawable.ic_person)
                .into(binding.ivUser)

            binding.root.setOnClickListener { onUserClick(user) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<User>() {
        override fun areItemsTheSame(
            oldItem: User,
            newItem: User
        ): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: User,
            newItem: User
        ): Boolean {
            return oldItem == newItem
        }
    }
}