package ru.netology.nmedia.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import ru.netology.nmedia.BuildConfig
import ru.netology.nmedia.R
import ru.netology.nmedia.databinding.CardPostBinding
import ru.netology.nmedia.dto.AttachmentType
import ru.netology.nmedia.dto.FeedItem
import ru.netology.nmedia.dto.Post
import ru.netology.nmedia.util.DateFormatter

private fun String.toImageUrl(): String =
    if (startsWith("http")) this
    else "${BuildConfig.BASE_URL.removeSuffix("/api/")}/media/$this"

interface OnInteractionListener {
    fun onLike(post: Post) {}
    fun onEdit(post: Post) {}
    fun onRemove(post: Post) {}
    fun onShare(post: Post) {}
    fun onImage(post: Post) {}
}

class PostsAdapter(
    private val onInteractionListener: OnInteractionListener,
) : PagingDataAdapter<FeedItem, RecyclerView.ViewHolder>(PostDiffCallback()) {

    override fun getItemViewType(position: Int): Int = R.layout.card_post

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val binding = CardPostBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PostViewHolder(binding, onInteractionListener)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val post = getItem(position) as? Post ?: return
        (holder as PostViewHolder).bind(post)
    }
}

class PostViewHolder(
    private val binding: CardPostBinding,
    private val onInteractionListener: OnInteractionListener,
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(post: Post) {
        binding.apply {


            Log.d("AVATAR_URL", "author=${post.author}, avatar=${post.authorAvatar}")





            author.text = post.author
            published.text = DateFormatter.format(post.published)
            content.text = post.content
            like.isChecked = post.likedByMe
            like.text = "${post.likeOwnerIds.size}"

            if (post.authorAvatar != null) {


                Log.d("AVATAR_URL", post.authorAvatar.toImageUrl())



                Glide.with(avatar)
                    .load(post.authorAvatar.toImageUrl())
                    .placeholder(R.drawable.ic_person_24)
                    .error(R.drawable.ic_person_24)
                    .timeout(10_000)
                    .circleCrop()
                    .into(avatar)
            } else {
                avatar.setImageResource(R.drawable.ic_person_24)
            }


            Log.d("POST_DEBUG", "attachment = ${post.attachment}")



            if (post.attachment != null && post.attachment.type == AttachmentType.IMAGE) {
                attachmentImage.visibility = View.VISIBLE

                val url = post.attachment.url.toImageUrl()


                Log.d("IMAGE_URL", url)


                Glide.with(attachmentImage)
                    .load(url)
                    .placeholder(R.drawable.ic_loading)
                    .error(R.drawable.ic_error)
                    .timeout(10_000)
                    .into(attachmentImage)

                attachmentImage.setOnClickListener {
                    onInteractionListener.onImage(post)
                }
            } else {
                attachmentImage.visibility = View.GONE
                Glide.with(attachmentImage).clear(attachmentImage)
            }

            menu.visibility = if (post.ownedByMe) View.VISIBLE else View.GONE
            menu.isEnabled = post.ownedByMe

            menu.setOnClickListener {
                PopupMenu(it.context, it).apply {
                    inflate(R.menu.options_post)
                    setOnMenuItemClickListener { item ->
                        when (item.itemId) {
                            R.id.remove -> {
                                onInteractionListener.onRemove(post)
                                true
                            }

                            R.id.edit -> {
                                onInteractionListener.onEdit(post)
                                true
                            }

                            else -> false
                        }
                    }
                }.show()
            }

            like.setOnClickListener {
                onInteractionListener.onLike(post)
            }

            share.setOnClickListener {
                onInteractionListener.onShare(post)
            }
        }
    }
}

class PostDiffCallback : DiffUtil.ItemCallback<FeedItem>() {
    override fun areItemsTheSame(oldItem: FeedItem, newItem: FeedItem): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: FeedItem, newItem: FeedItem): Boolean {
        return oldItem == newItem
    }
}
