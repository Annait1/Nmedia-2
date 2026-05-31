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
import ru.netology.nmedia.auth.AppAuth
import ru.netology.nmedia.viewmodel.JobViewModel


@AndroidEntryPoint
class UserProfileFragment : Fragment(R.layout.fragment_user_profile) {

    @Inject
    lateinit var jobApiService: JobApiService

    @Inject
    lateinit var appAuth: AppAuth

    private val jobViewModel: JobViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentUserProfileBinding.bind(view)

        val id = requireArguments().getLong("id")
        val login = requireArguments().getString("login").orEmpty()
        val name = requireArguments().getString("name").orEmpty()
        val avatar = requireArguments().getString("avatar")

        binding.name.text = name
        binding.login.text = "@$login"

        val myId = appAuth.authStateFlow.value.id
        binding.addJob.isVisible = id == myId

        binding.addJob.setOnClickListener {
            findNavController().navigate(
                R.id.action_userProfileFragment_to_newJobFragment
            )
        }

        if (avatar != null) {
            Glide.with(binding.avatar)
                .load("${BuildConfig.BASE_URL.removeSuffix("/api/")}/avatars/$avatar")
                .placeholder(R.drawable.ic_person_24)
                .error(R.drawable.ic_person_24)
                .circleCrop()
                .into(binding.avatar)
        } else {
            binding.avatar.setImageResource(R.drawable.ic_person_24)
        }

        val isMyProfile = id == jobViewModel.myId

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