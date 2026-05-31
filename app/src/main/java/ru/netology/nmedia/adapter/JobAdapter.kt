package ru.netology.nmedia.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import ru.netology.nmedia.databinding.CardJobBinding
import ru.netology.nmedia.model.Job
import ru.netology.nmedia.util.DateFormatter

class JobAdapter(
    private val jobs: List<Job>,
    private val onRemove: ((Job) -> Unit)? = null,
) : RecyclerView.Adapter<JobAdapter.JobViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JobViewHolder {
        val binding = CardJobBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return JobViewHolder(binding, onRemove)
    }

    override fun getItemCount(): Int = jobs.size

    override fun onBindViewHolder(holder: JobViewHolder, position: Int) {
        holder.bind(jobs[position])
    }

    class JobViewHolder(
        private val binding: CardJobBinding,
        private val onRemove: ((Job) -> Unit)?,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(job: Job) {
            binding.company.text = job.name
            binding.position.text = job.position

            val finish = job.finish?.let { DateFormatter.format(it) } ?: "Present"
            binding.period.text = "${DateFormatter.format(job.start)} - $finish"

            binding.remove.isVisible = onRemove != null
            binding.remove.setOnClickListener {
                onRemove?.invoke(job)
            }
        }
    }
}