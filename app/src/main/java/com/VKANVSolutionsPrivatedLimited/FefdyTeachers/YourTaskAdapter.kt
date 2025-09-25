package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.YourtaskAdapterBinding


interface OnClickEvent {
    fun OnTaskStatusChanged(task: TaskModel)
}

class YourTaskAdapter(private val context: Context, val imgurl:List<TaskModel>, private val OnClickEventListener : OnClickEvent): RecyclerView.Adapter<YourTaskAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: YourtaskAdapterBinding) : RecyclerView.ViewHolder(binding.root) {


        fun bind(urllist:TaskModel){


            binding.textviewtasks.text = urllist.taskname ?: ""

            // Set checkbox state based on task status
            binding.checkbox.isChecked = urllist.taskstatus == "Completed"

            binding.checkbox.setOnClickListener {
                if (urllist.taskstatus == "complete") {
                    Toast.makeText(context, "Task is already completed and cannot be unchecked.", Toast.LENGTH_SHORT).show()
                    binding.checkbox.isChecked = true
                } else {
                    showCustomDialog(urllist, binding.checkbox)
                }
            }


        }



    }

    private fun showCustomDialog(task: TaskModel, checkbox: CheckBox) {


        Log.e("TAG", "showCustomDialog:::::::$task")
        Log.e("TAG", "showCustomDialog:::checkbox::::$checkbox")
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_custom, null)

        val remarks = dialogView.findViewById<EditText>(R.id.remarks)
        val submitButton = dialogView.findViewById<TextView>(R.id.submit)

        val radioComplete: RadioButton = dialogView.findViewById(R.id.radioComplete)
        val radioInComplete: RadioButton = dialogView.findViewById(R.id.radioInComplete)
        val radioGroup: RadioGroup = dialogView.findViewById(R.id.gradeRadio)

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

        radioComplete.buttonTintList = colorStateList
        radioInComplete.buttonTintList = colorStateList


        // Add a listener to the RadioGroup to enable the submit button when a radio button is selected
        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            submitButton.isEnabled = checkedId != -1 // Enable the submit button if a radio button is selected
        }


        val dialog = AlertDialog.Builder(context)
            .setView(dialogView)
            .setCancelable(true)
            .setOnCancelListener {
                // If the dialog is cancelled (clicked outside), uncheck the checkbox

                if (task.taskstatus.equals("Completed")){
                    checkbox.isChecked = true
                } else{
                    checkbox.isChecked = false
                }

            }
            .create()

        submitButton.setOnClickListener {

            val remarkstext = remarks.text.toString()
            val selectedRadioButtonId = radioGroup.checkedRadioButtonId

            val selectedRadioButtonText = if (selectedRadioButtonId != -1) {
                val selectedRadioButton = dialogView.findViewById<RadioButton>(selectedRadioButtonId)
                selectedRadioButton.text.toString()
            } else {
                null

            }


            Log.e("TAG", "showCustomDialog:::::::::log"+ selectedRadioButtonText )

            if ( selectedRadioButtonText != null){

                Log.e("TAG", "showCustomDialog::::::::::$selectedRadioButtonText")
                Log.e("TAG", "showCustomDialog::::::::::$remarkstext")


                if (selectedRadioButtonText.equals("Complete")){
                    Log.e("TAG", "showCustomDialog:::::11" )
                    task.taskstatus = "completed"
                    dialog.dismiss()
                    checkbox.isChecked = true
                    Toast.makeText(context, "Task marked as complete.", Toast.LENGTH_SHORT).show()
                    task.remarks = remarkstext
                    OnClickEventListener.OnTaskStatusChanged(task)
                } else if (selectedRadioButtonText.equals("Incomplete")) {
                    Log.e("TAG", "showCustomDialog:::::22" )
                    checkbox.isChecked = false
                    task.taskstatus = selectedRadioButtonText.toString()
                    dialog.dismiss()
                    task.remarks = remarkstext
                    OnClickEventListener.OnTaskStatusChanged(task)
                    Toast.makeText(context, "Task marked as incomplete.", Toast.LENGTH_SHORT).show()
                }

            } else{
                Log.e("TAG", "showCustomDialog:::::33" )
                Toast.makeText(context, "Choose task status", Toast.LENGTH_SHORT).show()

            }


        }

        dialog.show()
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): YourTaskAdapter.ViewHolder {
        val binding = YourtaskAdapterBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return ViewHolder(binding)
    }


    override fun onBindViewHolder(holder: YourTaskAdapter.ViewHolder, position: Int) {
        val imageurl = imgurl[position]
        Log.e("TAG", "onBindViewHolder::::::+++++:::::$imageurl")
        holder.bind(imageurl)


    }


    override fun getItemCount(): Int {
        return imgurl.size
    }


}
