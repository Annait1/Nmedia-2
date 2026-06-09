package ru.netology.nmedia.activity

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import ru.netology.nmedia.R
import ru.netology.nmedia.api.JobApiService
import ru.netology.nmedia.databinding.FragmentNewJobBinding
import ru.netology.nmedia.model.Job
import java.util.Calendar
import javax.inject.Inject

@AndroidEntryPoint
class NewJobFragment : Fragment(R.layout.fragment_new_job) {

    @Inject
    lateinit var jobApiService: JobApiService

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentNewJobBinding.bind(view)
        binding.start.setOnClickListener {
            showDatePicker(binding.start)
        }

        binding.finish.setOnClickListener {
            showDatePicker(binding.finish)
        }

        binding.save.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                jobApiService.saveMyJob(
                    Job(
                        id = 0,
                        name = binding.company.text.toString(),
                        position = binding.position.text.toString(),
                        start = "${binding.start.text}T00:00:00.000Z",
                        finish = binding.finish.text.toString().takeIf { it.isNotBlank() }

                            ?.let { "${it}T00:00:00.000Z" },
                        link = binding.link.text.toString().takeIf { it.isNotBlank() }
                    )
                )

                findNavController().popBackStack()
            }
        }
    }

    private fun showDatePicker(target: EditText) {
        val calendar = Calendar.getInstance()

        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                val date = "%04d-%02d-%02d".format(year, month + 1, day)
                target.setText(date)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }
}