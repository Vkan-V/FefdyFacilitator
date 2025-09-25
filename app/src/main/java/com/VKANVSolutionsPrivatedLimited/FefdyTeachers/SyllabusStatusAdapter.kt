package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.content.Context
import android.content.res.ColorStateList
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.SyllabusstatusCustomBinding

interface OnStatusChangeListener {
    fun onStatusChanged(syllabusStatusModel: SyllabusStatusModel, remarks : String)
}

class SyllabusStatusAdapter(val context: Context, val list: List<SyllabusStatusModel>): RecyclerView.Adapter<SyllabusStatusAdapter.ViewHolder>() {
    var statusChangeListener: OnStatusChangeListener? = null

    class ViewHolder(val binding: SyllabusstatusCustomBinding): RecyclerView.ViewHolder(binding.root) {
        fun bind(item: SyllabusStatusModel, context: Context, statusChangeListener: OnStatusChangeListener?, position: Int) {
            binding.chapter.text = item.chapter
            binding.status.text = item.status

            binding.status.setOnClickListener {

                val builder = AlertDialog.Builder(context)
                val inflater = LayoutInflater.from(context)
                val dialogView = inflater.inflate(R.layout.dialog_custom, null)
                builder.setView(dialogView)

                val radioCompleteButton = dialogView.findViewById<RadioButton>(R.id.radioComplete)
                val radioInCompleteButton = dialogView.findViewById<RadioButton>(R.id.radioInComplete)
                val feedbackField = dialogView.findViewById<EditText>(R.id.remarks)
                val submitButton = dialogView.findViewById<TextView>(R.id.submit)
                val radioGroup = dialogView.findViewById<RadioGroup>(R.id.gradeRadio)
                val chaptertext = dialogView.findViewById<TextView>(R.id.textMessage)

                // Create a ColorStateList
                val colorStateList = ColorStateList(
                    arrayOf(
                        intArrayOf(android.R.attr.state_checked), // checked
                        intArrayOf(-android.R.attr.state_checked) // unchecked
                    ),
                    intArrayOf(
                        ContextCompat.getColor(context, R.color.white), // checked color
                        ContextCompat.getColor(context, R.color.white) // unchecked color
                    )
                )

// Apply the ColorStateList to the RadioButtons
                radioCompleteButton.buttonTintList = colorStateList
                radioInCompleteButton.buttonTintList = colorStateList

                val dialog = builder.create()
                dialog.show()

                chaptertext.text = item.chapter?:""

                submitButton.setOnClickListener {
                    val selectedRadioButtonId = radioGroup.checkedRadioButtonId
                    val feedback = feedbackField.text.toString()

                    Log.e("TAG", "bind::::::::::::::$selectedRadioButtonId")
                    Log.e("TAG", "bind::::::::::::::$feedback")

                    when {
                        selectedRadioButtonId == -1 -> {
                            Toast.makeText(context, "Choose chapter status", Toast.LENGTH_SHORT).show()
                        }
                        feedback.isEmpty() -> {
                            Toast.makeText(context, "Fill remarks", Toast.LENGTH_SHORT).show()
                        }
                        else -> {
                            val newStatus = if (selectedRadioButtonId == R.id.radioComplete) "completed" else "pending"

                            Log.e("TAG", "bind:::::::::"+ newStatus )
                            item.status = newStatus
                            statusChangeListener?.onStatusChanged(item, feedback)
                            dialog.dismiss()
                        }
                    }
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SyllabusStatusAdapter.ViewHolder {
        val binding = SyllabusstatusCustomBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return ViewHolder(binding)

    }

    override fun onBindViewHolder(holder: SyllabusStatusAdapter.ViewHolder, position: Int) {
        val list = list[position]
        holder.bind(list, context, statusChangeListener, position)


    }

    override fun getItemCount(): Int {
        return list.size
    }
}