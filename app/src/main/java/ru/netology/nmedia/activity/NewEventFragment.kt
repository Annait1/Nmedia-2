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
import ru.netology.nmedia.dto.EventRequest

@AndroidEntryPoint
class NewEventFragment : Fragment(R.layout.fragment_new_event) {

    @Inject
    lateinit var eventApiService: EventApiService

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val content = view.findViewById<EditText>(R.id.content)
        val online = view.findViewById<RadioButton>(R.id.online)
        val date = view.findViewById<EditText>(R.id.date)
        val save = view.findViewById<Button>(R.id.save)
        val eventId = arguments?.getLong("id") ?: 0L
        val eventContent = arguments?.getString("content")
        val eventDatetime = arguments?.getString("datetime")
        val eventType = arguments?.getString("type")

        content.setText(eventContent.orEmpty())

        if (eventDatetime != null) {
            date.setText(eventDatetime.substringBefore("T"))
        }

        online.isChecked = eventType != "OFFLINE"

        date.setOnClickListener {
            showDatePicker(date)
        }

        save.setOnClickListener {

            if (content.text.isNullOrBlank()) {
                Toast.makeText(
                    requireContext(),
                    "Введите текст события",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (date.text.isNullOrBlank()) {
                Toast.makeText(
                    requireContext(),
                    "Выберите дату",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    eventApiService.save(
                        EventRequest(
                            id = eventId,
                            content = content.text.toString(),
                            datetime = "${date.text}T00:00:00.000Z",
                            type = if (online.isChecked) "ONLINE" else "OFFLINE",
                        )
                    )

                    findNavController().popBackStack()

                } catch (e: Exception) {
                    Log.e("NEW_EVENT", "create event error", e)

                    Toast.makeText(
                        requireContext(),
                        "Не удалось создать событие",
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