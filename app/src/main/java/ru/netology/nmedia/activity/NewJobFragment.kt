package ru.netology.nmedia.activity

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject
import ru.netology.nmedia.R
import ru.netology.nmedia.api.JobApiService
import ru.netology.nmedia.model.Job
import android.app.DatePickerDialog
import java.util.Calendar

@AndroidEntryPoint
class NewJobFragment : Fragment(R.layout.fragment_new_job) {

    @Inject
    lateinit var jobApiService: JobApiService

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val company = view.findViewById<EditText>(R.id.company)
        val position = view.findViewById<EditText>(R.id.position)
        val link = view.findViewById<EditText>(R.id.link)
        val start = view.findViewById<EditText>(R.id.start)
        val finish = view.findViewById<EditText>(R.id.finish)
        start.setOnClickListener {
            showDatePicker(start)
        }

        finish.setOnClickListener {
            showDatePicker(finish)
        }
        val save = view.findViewById<Button>(R.id.save)

        save.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                jobApiService.saveMyJob(
                    Job(
                        id = 0,
                        name = company.text.toString(),
                        position = position.text.toString(),
                        start = "${start.text}T00:00:00.000Z",
                        finish = finish.text.toString().takeIf { it.isNotBlank() }

                            ?.let { "${it}T00:00:00.000Z" },
                        link = link.text.toString().takeIf { it.isNotBlank() }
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