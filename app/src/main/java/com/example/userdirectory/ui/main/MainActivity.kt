package com.example.userdirectory.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.userdirectory.R
import com.example.userdirectory.databinding.ActivityMainBinding
import com.example.userdirectory.ui.detail.DetailActivity
import com.example.userdirectory.viewmodel.UiState
import com.example.userdirectory.viewmodel.UserViewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val viewModel: UserViewModel by viewModels()

    private lateinit var adapter: UserAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupWindowInsets()
        setupRecyclerView()
        setupListeners()
        observeUiState()
    }

    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { view, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                view.paddingLeft,
                systemBars.top,
                view.paddingRight,
                systemBars.bottom
            )

            insets
        }
    }

    private fun setupRecyclerView() {

        adapter = UserAdapter { user ->

            val intent = Intent(
                this,
                DetailActivity::class.java
            )

            intent.putExtra(
                DetailActivity.EXTRA_USER,
                user
            )

            startActivity(intent)
        }

        binding.recyclerView.apply {

            layoutManager = LinearLayoutManager(
                this@MainActivity
            )

            adapter = this@MainActivity.adapter

            setHasFixedSize(true)
        }
    }

    private fun setupListeners() {

        binding.btnLoad.setOnClickListener {

            val input = binding.etLimit.text
                ?.toString()
                ?.trim()
                .orEmpty()

            val limit = input.toIntOrNull()

            when {

                input.isEmpty() -> {

                    binding.tilLimit.error =
                        getString(R.string.enter_limit)

                    binding.etLimit.requestFocus()
                }

                limit == null -> {

                    binding.tilLimit.error =
                        getString(R.string.invalid_limit)

                    binding.etLimit.requestFocus()
                }

                limit <= 0 -> {

                    binding.tilLimit.error =
                        getString(R.string.limit_greater_zero)

                    binding.etLimit.requestFocus()
                }

                else -> {

                    binding.tilLimit.error = null

                    viewModel.loadUsers(limit)
                }
            }
        }

        binding.etLimit.setOnFocusChangeListener { _, hasFocus ->

            if (hasFocus) {
                binding.tilLimit.error = null
            }
        }

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refreshUsers()
        }
    }

    private fun observeUiState() {

        lifecycleScope.launch {

            repeatOnLifecycle(Lifecycle.State.STARTED) {

                viewModel.uiState.collect { state ->

                    when (state) {

                        UiState.Idle -> {

                            hideLoading()
                        }

                        UiState.Loading -> {

                            showLoading()
                        }

                        is UiState.Success -> {

                            hideLoading()

                            binding.emptyView.visibility =
                                View.GONE

                            adapter.submitList(state.users)
                        }

                        UiState.Empty -> {

                            hideLoading()

                            adapter.submitList(emptyList())

                            binding.emptyView.visibility =
                                View.VISIBLE
                        }

                        UiState.NoInternet -> {

                            hideLoading()

                            showRetrySnackbar(
                                "No internet connection"
                            )
                        }

                        is UiState.Error -> {

                            hideLoading()

                            showRetrySnackbar(
                                state.message
                            )
                        }
                    }
                }
            }
        }
    }

    private fun showLoading() {

        binding.loadingLayout.visibility =
            View.VISIBLE

        binding.emptyView.visibility =
            View.GONE

        binding.swipeRefresh.isRefreshing =
            false
    }

    private fun hideLoading() {

        binding.loadingLayout.visibility =
            View.GONE

        binding.swipeRefresh.isRefreshing =
            false
    }

    private fun showRetrySnackbar(message: String) {

        Snackbar.make(
            binding.root,
            message,
            Snackbar.LENGTH_INDEFINITE
        )
            .setAction("Retry") {
                viewModel.refreshUsers()
            }
            .show()
    }
}