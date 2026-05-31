package ru.netology.nmedia.adapter

import android.R.attr.onClick
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ru.netology.nmedia.databinding.CardUserBinding
import ru.netology.nmedia.model.User
import com.bumptech.glide.Glide
import ru.netology.nmedia.BuildConfig
import ru.netology.nmedia.R
class UserAdapter(
    private val users: List<User>,
    private val onClick: (User) -> Unit,
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val binding = CardUserBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return UserViewHolder(binding, onClick)
    }

    override fun getItemCount(): Int = users.size

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        holder.bind(users[position])
    }

    class UserViewHolder(
        private val binding: CardUserBinding,
        private val onClick: (User) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(user: User) {
            binding.name.text = user.name
            binding.login.text = "@${user.login}"

            println("USER AVATAR = ${user.avatar}")

            if (user.avatar != null) {
                Glide.with(binding.avatar)
                    .load("${BuildConfig.BASE_URL}avatars/${user.avatar}")
                    .placeholder(R.drawable.ic_loading)
                    .error(R.drawable.ic_person_24)
                    .circleCrop()
                    .into(binding.avatar)
            } else {
                binding.avatar.setImageResource(R.drawable.ic_person_24)
            }
            binding.container.setOnClickListener {
                Log.d("USER_CLICK", "clicked ${user.id}")
                onClick(user)
            }
        }
    }
}