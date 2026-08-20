package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ItemNotificationHistoryBinding

class NotificationHistoryAdapter(
    private val items: List<NotificationHistoryItem>,
    private val onItemClick: (NotificationHistoryItem) -> Unit,
    private val onAttachmentClick: (List<String>) -> Unit
) : RecyclerView.Adapter<NotificationHistoryAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemNotificationHistoryBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemNotificationHistoryBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        with(holder.binding) {
            sendingTypeChip.visibility = if (item.sending_type.isNullOrEmpty()) android.view.View.GONE else android.view.View.VISIBLE
            sendingTypeChip.text = item.sending_type
            titleTV.text = item.title
            messageTV.text = item.message
            standardTV.text = item.standard
            sectionTV.text = "SECTION ${item.section}"
            dateTV.text = item.sent_date
            timeTV.text = item.sent_time
            val fileUrls = item.file_url
            attachmentIcon.visibility =
                if (fileUrls.isNullOrEmpty()) android.view.View.GONE else android.view.View.VISIBLE
            attachmentIcon.setOnClickListener {
                if (!fileUrls.isNullOrEmpty()) onAttachmentClick(fileUrls)
            }

            root.setOnClickListener { onItemClick(item) }
        }
    }

    override fun getItemCount(): Int = items.size
}