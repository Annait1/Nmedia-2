package ru.netology.nmedia.activity

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import ru.netology.nmedia.R
import ru.netology.nmedia.adapter.UserAdapter
import ru.netology.nmedia.api.UserApiService
import ru.netology.nmedia.databinding.FragmentUsersBinding
import javax.inject.Inject
import androidx.core.os.bundleOf
import androidx.navigation.fragment.findNavController
@AndroidEntryPoint
class UsersFragment : Fragment(R.layout.fragment_users) {

    @Inject
    lateinit var userApiService: UserApiService

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val binding = FragmentUsersBinding.bind(view)

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val users = userApiService.getAll()
                binding.list.adapter = UserAdapter(users) { user ->
                    findNavController().navigate(
                        R.id.action_usersFragment_to_userProfileFragment,
                        bundleOf(
                            "id" to user.id,
                            "login" to user.login,
                            "name" to user.name,
                            "avatar" to user.avatar
                        )
                    )
                }
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.users_load_error),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}