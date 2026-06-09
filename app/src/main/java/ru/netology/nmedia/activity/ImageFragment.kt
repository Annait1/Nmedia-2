package ru.netology.nmedia.activity

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import ru.netology.nmedia.databinding.FragmentImageBinding

class ImageFragment : Fragment() {

    companion object {
        const val ARG_URL = "ARG_URL"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val binding = FragmentImageBinding.inflate(inflater, container, false)

        val url = requireArguments().getString(ARG_URL) ?: ""

        Glide.with(binding.image)
            .load(url)
            .into(binding.image)

        return binding.root
    }
}
