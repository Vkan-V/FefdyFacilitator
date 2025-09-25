package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.ClassTeacher
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.SubjectTeacher
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivityClassBinding

class ClassActivity : BaseActivity() {


   lateinit var activityClassBinding: ActivityClassBinding
   private var list: List<SubjectTeacher> = listOf()
   private val TAG ="ClassActivity"


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityClassBinding = ActivityClassBinding.inflate(layoutInflater)
        setContentView(activityClassBinding.root)
        applyInsetsToAppBar( activityClassBinding.appBarLayout)



        val  subjectTeacherList = intent.getParcelableArrayListExtra<SubjectTeacher>("subjectteacherlist") ?: listOf()
        Log.e(TAG, "onCreate::::::subjectTeacherList::$subjectTeacherList")

        val  classteacherlist = intent.getParcelableArrayListExtra<ClassTeacher>("classteacherlist") ?: listOf()
        Log.e(TAG, "onCreate::::::classteacherlist::$classteacherlist")




      /*  activityClassBinding.subjectforumRecyclerview.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)
        activityClassBinding.subjectforumRecyclerview.adapter = subjectAdapter
*/
        activityClassBinding.classwisereport.setOnClickListener {

            val intent = Intent(this@ClassActivity, ClassWiseActivity::class.java)
            intent.putParcelableArrayListExtra("classteacherlist", ArrayList(classteacherlist))
            startActivity(intent)
        }

        activityClassBinding.subjectwisemarkreport.setOnClickListener {

            val intent = Intent(this@ClassActivity, SubjectWiseActivity::class.java)
            intent.putParcelableArrayListExtra("subjectteacherlist", ArrayList(subjectTeacherList))
            startActivity(intent)

        }

        activityClassBinding.learningReportTV.setOnClickListener {

            val intent = Intent(this@ClassActivity, VideoDurationActivity::class.java)
            intent.putParcelableArrayListExtra("classteacherlist", ArrayList(classteacherlist))
            intent.putParcelableArrayListExtra("subjectteacherlist", ArrayList(subjectTeacherList))
            startActivity(intent)
        }

        activityClassBinding.backicon.setOnClickListener {
            onBackPressed()
        }



    }




    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }

}