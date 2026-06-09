package ru.netology.nmedia.activity

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import ru.netology.nmedia.R
import ru.netology.nmedia.databinding.FragmentUserProfileBinding
import androidx.lifecycle.lifecycleScope
import ru.netology.nmedia.adapter.JobAdapter
import ru.netology.nmedia.api.JobApiService
import javax.inject.Inject
import kotlinx.coroutines.launch
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import ru.netology.nmedia.BuildConfig
import ru.netology.nmedia.api.UserApiService
import ru.netology.nmedia.auth.AppAuth
import ru.netology.nmedia.viewmodel.JobViewModel


@AndroidEntryPoint
class UserProfileFragment : Fragment(R.layout.fragment_user_profile) {
    companion object {
        const val ARG_ID = "ARG_ID"
    }

    @Inject
    lateinit var appAuth: AppAuth

    @Inject
    lateinit var userApiService: UserApiService

    private val jobViewModel: JobViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentUserProfileBinding.bind(view)

        val id = requireArguments().getLong(ARG_ID)
        viewLifecycleOwner.lifecycleScope.launch {
            val user = userApiService
                .getAll()
                .find { it.id == id }

            binding.name.text = user?.name.orEmpty()
            binding.login.text = user?.login?.let { "@$it" }.orEmpty()

            if (user?.avatar != null) {
                Glide.with(binding.avatar)
                    .load("${BuildConfig.BASE_URL.removeSuffix("/api/")}/avatars/${user.avatar}")
                    .placeholder(R.drawable.ic_person_24)
                    .error(R.drawable.ic_person_24)
                    .circleCrop()
                    .into(binding.avatar)
            } else {
                binding.avatar.setImageResource(R.drawable.ic_person_24)
            }
        }

        val myId = appAuth.authStateFlow.value.id
        val isMyProfile = id == myId

        binding.addJob.isVisible = isMyProfile


        binding.addJob.setOnClickListener {
            findNavController().navigate(
                R.id.action_userProfileFragment_to_newJobFragment
            )
        }


        jobViewModel.jobs.observe(viewLifecycleOwner) { jobs ->
            binding.jobs.adapter = JobAdapter(
                jobs = jobs,
                onRemove = if (isMyProfile) {
                    { job ->
                        jobViewModel.removeJob(job.id, id)
                    }
                } else {
                    null
                }
            )

            binding.emptyJobs.isVisible = jobs.isEmpty()
        }

        jobViewModel.loadJobs(id)
    }
}