package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.MessageItem
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ItemMessageLeftBinding
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ItemMessageRightBinding

class StudentChatAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val messages: MutableList<MessageItem> = mutableListOf()

    companion object {
        const val VIEW_TYPE_RIGHT = 1
        const val VIEW_TYPE_LEFT = 2
    }

    inner class RightViewHolder(val binding: ItemMessageRightBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(modelClass: MessageItem) {
            binding.messageText.text = modelClass.message
            binding.timeText.text = modelClass.sentTime
        }
    }

    inner class LeftViewHolder(val binding: ItemMessageLeftBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(modelClass: MessageItem) {
            binding.messageText.text = modelClass.message
            binding.timeText.text = modelClass.sentTime
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_RIGHT) {
            val binding = ItemMessageRightBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            RightViewHolder(binding)
        } else {
            val binding = ItemMessageLeftBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            LeftViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = messages[position]
        if (holder is RightViewHolder) {
            holder.bind(message)
        } else if (holder is LeftViewHolder) {
            holder.bind(message)
        }
    }

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].fromUsertype == "teacher") {
            VIEW_TYPE_RIGHT
        } else {
            VIEW_TYPE_LEFT
        }
    }

    override fun getItemCount(): Int = messages.size

    // Method to update the list of messages (called when you fetch new messages or update the list)
    fun updateMessages(newMessages: List<MessageItem>?) {
        if (newMessages.isNullOrEmpty()) {
            return // If the list is null or empty, we do nothing
        }

        // Use DiffUtil to update the list efficiently
        val diffCallback = MessageDiffCallback(messages, newMessages)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        messages.clear() // Clear the existing list
        messages.addAll(newMessages) // Add all the new messages
        diffResult.dispatchUpdatesTo(this) // Dispatch the updates to the adapter
    }

    fun getMessagesInRange(start: Int, end: Int): List<MessageItem> {
        return messages.subList(start, end + 1)
    }


    // Method to add a single message to the top of the list
    fun addMessage(message: MessageItem) {
        messages.add(message) // Add the new message at the end
        notifyItemInserted(messages.size - 1) // Notify the adapter about the new item
    }
}

class MessageDiffCallback(
    private val oldList: List<MessageItem>,
    private val newList: List<MessageItem>
) : DiffUtil.Callback() {

    override fun getOldListSize(): Int = oldList.size
    override fun getNewListSize(): Int = newList.size

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        // Compare based on unique identifier (e.g., message ID or position)
        return oldList[oldItemPosition].sentTime == newList[newItemPosition].sentTime
    }

    override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        // Compare the contents (message text, time, etc.)
        return oldList[oldItemPosition] == newList[newItemPosition]
    }
}
