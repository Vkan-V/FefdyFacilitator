package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.TimetableCustomBinding

class TimeTableAdapter(
    private val yourClassroomList: List<Yourclassroom>,
    private val otherClassroomList: List<Otherclassroom>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_YOUR_CLASSROOM = 0
        private const val TYPE_OTHER_CLASSROOM = 1
    }

    private val colors = listOf(
        R.color.color6,
        R.color.color7,
        R.color.color8,
        R.color.color9,
        R.color.color10,

    )

    private var displayYourClassroom = true

    inner class YourClassroomViewHolder(val binding: TimetableCustomBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Yourclassroom) {
            binding.period.text = item.period ?: ""
            binding.from.text = item.from ?: ""
            binding.to.text = item.to ?: ""
            binding.subject.text = item.subject ?: ""
            binding.teachername.text = item.teachername ?: ""

            val randomColor = colors.random()
            binding.cardview.setCardBackgroundColor(ContextCompat.getColor(binding.root.context, randomColor))
        }
    }

    inner class OtherClassroomViewHolder(val binding: TimetableCustomBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Otherclassroom) {
            binding.period.text = item.period ?: ""
            binding.from.text = item.from ?: ""
            binding.to.text = item.to ?: ""
            binding.subject.text = item.standard ?: ""
            binding.teachername.text = item.section ?: ""

            val randomColor = colors.random()
            binding.cardview.setCardBackgroundColor(ContextCompat.getColor(binding.root.context, randomColor))
        }
    }

    override fun getItemViewType(position: Int): Int {
        return if (displayYourClassroom) TYPE_YOUR_CLASSROOM else TYPE_OTHER_CLASSROOM
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val binding = TimetableCustomBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return if (viewType == TYPE_YOUR_CLASSROOM) {
            YourClassroomViewHolder(binding)
        } else {
            OtherClassroomViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            if (displayYourClassroom) {
                if (position >= 0 && position < yourClassroomList.size) {
                    (holder as YourClassroomViewHolder).bind(yourClassroomList[position])
                } else {
                    Log.e("TimeTableAdapter", "Invalid position: $position for yourClassroomList")
                }
            } else {
                val otherClassroomPosition = position
                if (otherClassroomPosition >= 0 && otherClassroomPosition < otherClassroomList.size) {
                    (holder as OtherClassroomViewHolder).bind(otherClassroomList[otherClassroomPosition])
                } else {
                    Log.e("TimeTableAdapter", "Invalid position: $position for otherClassroomList")
                }
            }
        } catch (e: IndexOutOfBoundsException) {
            Log.e("TimeTableAdapter", "IndexOutOfBoundsException: ${e.message}")
        } catch (e: Exception) {
            Log.e("TimeTableAdapter", "Exception:${e.message}")
        }
    }

    override fun getItemCount(): Int {
        return if (displayYourClassroom) yourClassroomList.size else otherClassroomList.size
    }

    fun setDisplayYourClassroom(displayYourClassroom: Boolean) {
        this.displayYourClassroom = displayYourClassroom
        notifyDataSetChanged()
    }
}
