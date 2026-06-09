package ru.netology.nmedia.activity

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import ru.netology.nmedia.R
import ru.netology.nmedia.adapter.EventAdapter
import ru.netology.nmedia.databinding.FragmentEventsBinding
import ru.netology.nmedia.viewmodel.EventViewModel

@AndroidEntryPoint
class EventsFragment : Fragment(R.layout.fragment_events) {

    private val viewModel: EventViewModel by viewModels()
    private var _binding: FragmentEventsBinding? = null
    private val binding
        get() = _binding!!


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentEventsBinding.bind(view)
        binding.list.layoutManager = LinearLayoutManager(requireContext())

        viewModel.loadEvents()

        binding.fab.setOnClickListener {
            findNavController().navigate(R.id.action_eventsFragment_to_newEventFragment)
        }


    viewModel.events.observe(viewLifecycleOwner) { events ->
        binding.list.adapter = EventAdapter(
                    events = events,
                    onLike = { event ->
                        viewModel.likeEvent(event)
                    },
                    onParticipate = { event ->
                        viewModel.participateEvent(event)
                    },
                    onRemove = { event ->
                        viewModel.removeEvent(event)
                    },
                    onEdit = { event ->
                        findNavController().navigate(
                            R.id.action_eventsFragment_to_newEventFragment,
                            Bundle().apply {
                                putLong(NewEventFragment.ARG_ID, event.id)
                                putString(NewEventFragment.ARG_CONTENT, event.content)
                                putString(NewEventFragment.ARG_DATETIME, event.datetime)
                                putString(NewEventFragment.ARG_TYPE, event.type)
                            }
                        )
                    }
                )
            }
        viewModel.error.observe(viewLifecycleOwner) { message ->

                Toast.makeText(
                    requireContext(),
                    getString(message),
                    Toast.LENGTH_LONG
                ).show()
            }

        }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}