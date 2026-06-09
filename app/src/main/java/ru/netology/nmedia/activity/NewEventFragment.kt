package ru.netology.nmedia.activity

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import ru.netology.nmedia.api.EventApiService
import ru.netology.nmedia.model.Event
import java.util.Calendar
import javax.inject.Inject
import ru.netology.nmedia.R
import ru.netology.nmedia.databinding.FragmentNewEventBinding
import ru.netology.nmedia.dto.EventRequest

@AndroidEntryPoint
class NewEventFragment : Fragment(R.layout.fragment_new_event) {
    companion object {
        const val ARG_ID = "ARG_ID"
        const val ARG_CONTENT = "ARG_CONTENT"
        const val ARG_DATETIME = "ARG_DATETIME"
        const val ARG_TYPE = "ARG_TYPE"
    }
    @Inject
    lateinit var eventApiService: EventApiService

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentNewEventBinding.bind(view)
        val eventId = arguments?.getLong(ARG_ID) ?: 0L
        val eventContent = arguments?.getString(ARG_CONTENT)
        val eventDatetime = arguments?.getString(ARG_DATETIME)
        val eventType = arguments?.getString(ARG_TYPE)

        binding.content.setText(eventContent.orEmpty())

        if (eventDatetime != null) {
            binding.date.setText(eventDatetime.substringBefore("T"))
        }

        binding.online.isChecked = eventType != "OFFLINE"

        binding.date.setOnClickListener {
            showDatePicker(binding.date)
        }

        binding.save.setOnClickListener {

            if (binding.content.text.isNullOrBlank()) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.event_empty_content),
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (binding.date.text.isNullOrBlank()) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.event_empty_date),
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    eventApiService.save(
                        EventRequest(
                            id = eventId,
                            content = binding.content.text.toString(),
                            datetime = "${binding.date.text}T00:00:00.000Z",
                            type = if (binding.online.isChecked) "ONLINE" else "OFFLINE",
                        )
                    )

                    findNavController().popBackStack()

                } catch (e: Exception) {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.event_save_error),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun showDatePicker(target: EditText) {
        val calendar = Calendar.getInstance()

        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                target.setText("%04d-%02d-%02d".format(year, month + 1, day))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }
}