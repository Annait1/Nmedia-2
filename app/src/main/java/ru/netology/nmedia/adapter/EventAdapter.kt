package ru.netology.nmedia.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ru.netology.nmedia.R
import ru.netology.nmedia.databinding.CardEventBinding
import ru.netology.nmedia.model.Event
import ru.netology.nmedia.util.DateFormatter
import androidx.appcompat.widget.PopupMenu

class EventAdapter(
    private val events: List<Event>,
    private val onLike: (Event) -> Unit,
    private val onParticipate: (Event) -> Unit,
    private val onRemove: (Event) -> Unit,
    private val onEdit: (Event) -> Unit,
) : RecyclerView.Adapter<EventAdapter.EventViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val binding = CardEventBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return EventViewHolder(binding, onLike, onParticipate, onRemove, onEdit)
    }

    override fun getItemCount(): Int = events.size

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        holder.bind(events[position])
    }

    class EventViewHolder(
        private val binding: CardEventBinding,
        private val onLike: (Event) -> Unit,
        private val onParticipate: (Event) -> Unit,
        private val onRemove: (Event) -> Unit,
        private val onEdit: (Event) -> Unit,

    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(event: Event) {
            binding.author.text = event.author
            binding.published.text = DateFormatter.format(event.published)
            binding.content.text = event.content

            binding.eventDate.text = binding.root.context.getString(
                R.string.event_date_format,
                DateFormatter.format(event.datetime)
            )

            binding.eventType.text = binding.root.context.getString(
                R.string.event_type_format,
                event.type
            )

            binding.like.text = event.likeOwnerIds.size.toString()
            binding.like.isChecked = event.likedByMe

            binding.participate.text = event.participantsIds.size.toString()
            binding.participate.isChecked = event.participatedByMe

            binding.like.setOnClickListener {
                onLike(event)
            }

            binding.participate.setOnClickListener {
                onParticipate(event)
            }

            binding.menu.setOnClickListener {
                PopupMenu(it.context, it).apply {
                    inflate(R.menu.options_post)
                    setOnMenuItemClickListener { item ->
                        when (item.itemId) {
                            R.id.remove -> {
                                onRemove(event)
                                true
                            }

                            R.id.edit -> {
                                onEdit(event)
                                true
                            }

                            else -> false
                        }
                    }
                }.show()
            }
        }
    }
}