package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.content.Context
import android.graphics.Typeface
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.Student


class StudentSelectionAdapter(
    private val context: Context,
    private val students: List<Student>,
    private val selectedStudentsList: MutableList<Student>
) : RecyclerView.Adapter<StudentSelectionAdapter.StudentViewHolder>() {

    private val selectedStudents = mutableSetOf<Student>()

    init {
        // Pre-select the previously selected students
        selectedStudents.addAll(selectedStudentsList)
    }

    inner class StudentViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val studentNameTextView: TextView = view.findViewById(R.id.studentNameTextView)
        val checkBox: CheckBox = view.findViewById(R.id.checkBox)
        val linearlaystudent: LinearLayout = view.findViewById(R.id.linearlaystudent)

        fun bind(student: Student) {
            studentNameTextView.text = student.name

            // Remove the listener before setting the state to avoid unwanted triggers
            checkBox.setOnCheckedChangeListener(null)
            checkBox.isChecked = selectedStudents.contains(student)

            // Update CheckBox color based on the checked state
            updateCheckBoxColor(checkBox, checkBox.isChecked)

            if (student.id == -1) { // "All Students" logic
                studentNameTextView.setTypeface(null, Typeface.BOLD)
                studentNameTextView.setTextColor(ContextCompat.getColor(context, R.color.black))

                checkBox.setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        // Select all students
                        selectedStudents.clear()
                        selectedStudents.addAll(students)
                    } else {
                        // Deselect all students
                        selectedStudents.clear()
                    }
                    notifyDataSetChanged() // Update all items
                }
            } else { // Individual student logic
                checkBox.setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        selectedStudents.add(student)
                    } else {
                        selectedStudents.remove(student)
                    }
                    updateCheckBoxColor(checkBox, isChecked)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_student_selection, parent, false)
        return StudentViewHolder(view)
    }

    override fun onBindViewHolder(holder: StudentViewHolder, position: Int) {
        val student = students[position]
        holder.bind(student)
    }

    override fun getItemCount(): Int = students.size

    fun getSelectedStudents(): List<Student> = selectedStudents.toList()

    private fun updateCheckBoxColor(checkBox: CheckBox, isChecked: Boolean) {
        if (isChecked) {
            checkBox.buttonTintList = ContextCompat.getColorStateList(context, R.color.dark_green)
        } else {
            checkBox.buttonTintList = null // Default color
        }
    }
}


