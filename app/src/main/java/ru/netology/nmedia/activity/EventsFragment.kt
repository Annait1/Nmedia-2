package ru.netology.nmedia.activity

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import ru.netology.nmedia.R
import ru.netology.nmedia.adapter.EventAdapter
import ru.netology.nmedia.api.EventApiService
import ru.netology.nmedia.databinding.FragmentEventsBinding
import javax.inject.Inject
import android.util.Log
import androidx.core.os.bundleOf
import ru.netology.nmedia.model.Event
import androidx.navigation.fragment.findNavController

@AndroidEntryPoint
class EventsFragment : Fragment(R.layout.fragment_events) {

    @Inject
    lateinit var eventApiService: EventApiService

    private lateinit var binding: FragmentEventsBinding
    private var events: List<Event> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding = FragmentEventsBinding.bind(view)
        binding.list.layoutManager = LinearLayoutManager(requireContext())

        loadEvents()

        binding.fab.setOnClickListener {
            findNavController().navigate(R.id.action_eventsFragment_to_newEventFragment)
        }
    }

    private fun loadEvents() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                events = eventApiService.getAll()
                binding.list.adapter = EventAdapter(
                    events = events,
                    onLike = { event ->
                        likeEvent(event)
                    },
                    onParticipate = { event ->
                        participateEvent(event)
                    },
                    onRemove = { event ->
                        removeEvent(event)
                    },
                    onEdit = { event ->
                        findNavController().navigate(
                            R.id.action_eventsFragment_to_newEventFragment,
                            bundleOf(
                                "id" to event.id,
                                "content" to event.content,
                                "datetime" to event.datetime,
                                "type" to event.type
                            )
                        )
                    }
                )
            } catch (e: Exception) {
                Log.e("EventsFragment", "Error loading events", e)

                Toast.makeText(
                    requireContext(),
                    e.message ?: getString(R.string.events_load_error),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
    private fun likeEvent(event: Event) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                if (event.likedByMe) {
                    eventApiService.dislikeById(event.id)
                } else {
                    eventApiService.likeById(event.id)
                }

                loadEvents()
            } catch (e: Exception) {
                Log.e("EventsFragment", "Error like event", e)

                Toast.makeText(
                    requireContext(),
                    getString(R.string.event_like_error),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun participateEvent(event: Event) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                if (event.participatedByMe) {
                    eventApiService.unParticipateById(event.id)
                } else {
                    eventApiService.participateById(event.id)
                }

                loadEvents()
            } catch (e: Exception) {
                Log.e("EventsFragment", "Error participate event", e)

                Toast.makeText(
                    requireContext(),
                    getString(R.string.event_participate_error),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
    private fun removeEvent(event: Event) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                eventApiService.removeById(event.id)

                loadEvents()
            } catch (e: Exception) {
                Log.e("EventsFragment", "Error remove event", e)

                Toast.makeText(
                    requireContext(),
                    getString(R.string.event_remove_error),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}