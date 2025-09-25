package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.Batch
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.ClassTeacher
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.SubjectTeacher
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivityFacultyAssessmentBinding

class FacultyAssessmentActivity : BaseActivity() {

    private lateinit var binding: ActivityFacultyAssessmentBinding
    private var TAG = "FacultyAssessmentActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFacultyAssessmentBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyInsetsToAppBar( binding.appBarLayout)


        binding.backicon.setOnClickListener {
            onBackPressed()
        }

        val  subjectTeacherList = intent.getParcelableArrayListExtra<SubjectTeacher>("subjectteacherlist") ?: listOf()
        Log.e(TAG, "onCreate::::::subjectTeacherList::$subjectTeacherList")

        val  classteacherlist = intent.getParcelableArrayListExtra<ClassTeacher>("classteacherlist") ?: listOf()
        Log.e(TAG, "onCreate::::::classteacherlist::$classteacherlist")

        val  batcheslist = intent.getParcelableArrayListExtra<Batch>("batches") ?: listOf()
        Log.e(TAG, "onCreate::::::batches::$classteacherlist")

        binding.syllabusstatus.setOnClickListener {
            val intent = Intent(this@FacultyAssessmentActivity, SyllabusStatusActivity::class.java)
            intent.putParcelableArrayListExtra("subjectteacherlist", ArrayList(subjectTeacherList))
            intent.putParcelableArrayListExtra("classteacherlist", ArrayList(classteacherlist))
            intent.putParcelableArrayListExtra("batches", ArrayList(batcheslist))
            startActivity(intent)
        }



    }

    override fun onBackPressed() {
        super.onBackPressed()
        // Handle any additional back press logic here if needed
    }
}
