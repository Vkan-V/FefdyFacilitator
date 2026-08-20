package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.Html
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.Observer
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.Batch
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.ClassTeacher
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.SubjectTeacher
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivityMainBinding
import com.bumptech.glide.Glide

class MainActivity : BaseActivity(), AlertDialogHelper.ClickListener {

    lateinit var activityMainBinding: ActivityMainBinding
    private var apiRepository = ApiRepository()
    private lateinit var viewModel: MainViewModel
    private val TAG = "MainActivity"
    private var subjectTeacherList: List<SubjectTeacher> = listOf()
    private var classTeacherList: List<ClassTeacher> = listOf()
    private var batchList: List<Batch> = listOf()

    var majorStandard: String = ""
    var majorSection: String = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activityMainBinding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(activityMainBinding.root)

        apiRepository = ApiRepository()
        viewModel = createViewModel()
        NotificationHelper.createNotificationChannel(this)

        applyInsetsToAppBar( activityMainBinding.appBarLayout)

        val IsWelcomeScreenOpen = PrefUtils.getBoolean("IsFirstTimeClosed", false)

        if (!IsWelcomeScreenOpen) {
            welcomeLottie()
        }

        Log.e(TAG, "onCreate:::::::::11" + intent.getStringExtra("from"))

        if (intent.getStringExtra("from").equals("leave")) {
            Log.e(TAG, "onCreate::::::leave")
            startActivity(Intent(this, NotificationActivity::class.java))
        } else if (intent.getStringExtra("from").equals("work")) {
            Log.e(TAG, "onCreate:::::workk")
            startActivity(Intent(this, YourTaskActivity::class.java))
        } else if (intent.getStringExtra("from").equals("chat")) {
            Log.e(TAG, "onCreate:::chat")
            Log.e(TAG, "onCreate:::chat" + intent.getStringExtra("studentid"))
            Log.e(TAG, "onCreate:::chat2222" + intent.getStringExtra("studentname"))

            val studentId = intent.getStringExtra("studentid")
            val studentName = intent.getStringExtra("studentname")

            val intent = Intent(this, StudentChatActivity::class.java)
            intent.putExtra("studentid", studentId)
            intent.putExtra("studentname", studentName)
            startActivity(intent)

        }



        initializeGetSetValues()

        if (isNetworkAvailable()) {
            adminApiCall()
        } else {
            Toast.makeText(this@MainActivity, Constants.NETWORKERROR, Toast.LENGTH_SHORT).show()
        }


        /*  activityMainBinding.ncfreports!!.setOnClickListener {
              val intent = Intent(this@MainActivity, StudentListActivity::class.java)
              startActivity(intent)
          }*/


        activityMainBinding.profile.setOnClickListener {
            val intent = Intent(this@MainActivity, ProfileActivity::class.java)
            startActivity(intent)
        }


        activityMainBinding.leaverequest.setOnClickListener {
            val intent = Intent(this@MainActivity, LeaveRequestActivity::class.java)
            startActivity(intent)
        }


        activityMainBinding.yourtasks.setOnClickListener {
            val intent = Intent(this@MainActivity, YourTaskActivity::class.java)
            startActivity(intent)
        }

        /*    activityMainBinding.studentnotification.setOnClickListener {
                val intent = Intent(this@MainActivity, StudentListActivity::class.java)
                intent.putParcelableArrayListExtra("classteacherlist", ArrayList(classTeacherList))
                startActivity(intent)
            }*/

        activityMainBinding.studentnotification.setOnClickListener {
//            val intent = Intent(this@MainActivity, StudentNotificationRequestActivity::class.java)
            val intent = Intent(this@MainActivity, NotificationHistoryActivity::class.java)
            intent.putParcelableArrayListExtra("classteacherlist", ArrayList(classTeacherList))
            startActivity(intent)
        }

         activityMainBinding.linearlayoutclassroom!!.setOnClickListener {
             val intent = Intent(this@MainActivity, ClassActivity::class.java)
             intent.putParcelableArrayListExtra("subjectteacherlist", ArrayList(subjectTeacherList))
             intent.putParcelableArrayListExtra("classteacherlist", ArrayList(classTeacherList))
             startActivity(intent)
         }

    /*    activityMainBinding.linearlayoutclassroom!!.setOnClickListener {
            val intent = Intent(this@MainActivity, VideoDurationActivity::class.java)
            intent.putParcelableArrayListExtra("classteacherlist", ArrayList(classTeacherList))
            intent.putParcelableArrayListExtra("subjectteacherlist", ArrayList(subjectTeacherList))
            startActivity(intent)
        }
*/

            activityMainBinding.notification.setOnClickListener {
                val intent = Intent(this@MainActivity, NotificationActivity::class.java)
                startActivity(intent)
            }

            activityMainBinding.attendanceIcon!!.setOnClickListener {
                val intent = Intent(this@MainActivity, AttendenceActivity::class.java)
                intent.putParcelableArrayListExtra("classteacherlist", ArrayList(classTeacherList))
                startActivity(intent)
            }


            activityMainBinding.facultyaccessment.setOnClickListener {
                val intent = Intent(this@MainActivity, FacultyAssessmentActivity::class.java)
                intent.putParcelableArrayListExtra("subjectteacherlist", ArrayList(subjectTeacherList))
                intent.putParcelableArrayListExtra("classteacherlist", ArrayList(classTeacherList))
                intent.putParcelableArrayListExtra("batches", ArrayList(batchList))
                startActivity(intent)

            }

            activityMainBinding.timetable.setOnClickListener {
                val intent = Intent(this@MainActivity, TimeTableActivity::class.java)
                intent.putParcelableArrayListExtra("classteacherlist", ArrayList(classTeacherList))
                startActivity(intent)
            }

            activityMainBinding.reports.setOnClickListener {
                val intent = Intent(this@MainActivity, ClassActivity::class.java)
                intent.putParcelableArrayListExtra("subjectteacherlist", ArrayList(subjectTeacherList))
                intent.putParcelableArrayListExtra("classteacherlist", ArrayList(classTeacherList))
                startActivity(intent)
            }

            activityMainBinding.logo.setOnClickListener {
                Log.e(ContentValues.TAG, "onCreate:::::logo:::::")
                val topSheet = TopSheetDialog(this)
                topSheet.show()
            }

            activityMainBinding.parentrequests?.setOnClickListener {
                val intent = Intent(this@MainActivity, StudentsChatsListActivity::class.java)
                startActivity(intent)
            }

            Log.e(TAG, "onCreate::::::userid::" + GetSet.getUserid())
            Log.e(TAG, "onCreate::::::accesstoken::" + GetSet.getAccessToken())


        }

    private fun getVersionCode(): Long {
        return try {
            val pInfo = packageManager.getPackageInfo(packageName, 0)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                pInfo.longVersionCode // For Android 9 (Pie) and above
            } else {
                pInfo.versionCode.toLong() // Deprecated in API 28+
            }
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
            -1 // Return -1 in case of an error
        }
    }


        private val requestPermissions =
            registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
                Log.e(FefdyTeacherApplication.TAG, ":::::::::permissionslist$permissions")
                if (permissions.all { it.value }) {
                    Log.e(ContentValues.TAG, "permissionif:::::::::::$permissions")
                } else {
                    Log.e(ContentValues.TAG, "permissionelse:::::::::$permissions")
                    showPermissionAlertDialog()
                    Toast.makeText(
                        this,
                        "Permissions required for receiving push notifications!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

        private fun showPermissionAlertDialog() {
            val alertDialogBuilder = AlertDialog.Builder(this)
            alertDialogBuilder.apply {
                setMessage("Enable Notification Permissions so you don't miss updates from Fefdy!")
                setPositiveButton("Yes") { dialog, which ->
                    // Redirect to app settings to enable permissions
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    val uri = Uri.fromParts("package", packageName, null)
                    intent.data = uri
                    startActivity(intent)
                }
            }
            val alertDialog = alertDialogBuilder.create()
            alertDialog.show()
        }


        private fun postNotificaitionPermsission() {
            val permissionArray = when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                    Log.e(ContentValues.TAG, "postNotificaitionPermsission::::::111111")
                    // For Android 13 (API level 33) or higher
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS)
                }

                Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> {
                    Log.e(ContentValues.TAG, "postNotificaitionPermsission:::::::222222")
                    // For Android 14 (API level 34) or higher
                    arrayOf(
                        android.Manifest.permission.POST_NOTIFICATIONS
                    )
                }

                else -> {
                    Log.e(ContentValues.TAG, "postNotificaitionPermsission:::::::::333333")
                    // For Android versions below 13
                    arrayOf()
                }
            }
            requestPermissions.launch(permissionArray)
        }


        private fun welcomeLottie() {


            // Inflate the overlay layout
            val inflater = LayoutInflater.from(this)
            val overlayView = inflater.inflate(R.layout.overlay_layout, null)

            // Get the root view of the entire activity, usually the root of the content view
            val rootView = window.decorView.findViewById<ViewGroup>(android.R.id.content)

            // Create layout parameters to cover the entire screen
            val overlayLayoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )

            // Add the overlay view to the root view
            rootView.addView(overlayView, overlayLayoutParams)

            // Set up the welcome message with HTML content
            val welcomeMessage = overlayView.findViewById<TextView>(R.id.welcomeMessage)

            val message =
                "Welcome to our app <font color='#FF0000'>${GetSet.getName()}</font><br>Greetings from <font color='#FF0000'>${GetSet.getSchoolName()}</font><br>We're excited to have you with us!"
            welcomeMessage.text = Html.fromHtml(message)

            // Handle continue button click to remove overlay
            val continueButton = overlayView.findViewById<ImageView>(R.id.continueButton)
            continueButton.setOnClickListener {
                rootView.removeView(overlayView)
                PrefUtils.save("IsFirstTimeClosed", true)
                postNotificaitionPermsission()
            }
        }


        fun adminApiCall() {
            AlertDialogHelper.showAlertDialog(this)

            try {
                if (!GetSet.getUserid().isNullOrEmpty() && !GetSet.getAccessToken()
                        .isNullOrEmpty()
                ) {

                    viewModel.adminData(GetSet.getUserid(), GetSet.getAccessToken())
                        .observe(this, Observer { response ->

                            Log.e(TAG, "onCreate::::::::MainActivityResponse::Initial::$response")

                            if (response != null) {
                                Log.e(
                                    TAG,
                                    "onCreate::::::::MainActivityResponse::nullcheck::$response"
                                )
                                if (response.status == "error") {
                                    AlertDialogHelper.dismissAlertDialog()
                                    AlertDialogHelper.showCustomAlertDialog(
                                        this@MainActivity,
                                        "Your account has used on another mobile, So we can't able to continue!",
                                        this@MainActivity,
                                        "", "Logout"
                                    )

                                } else if (response.status == "false") {
                                    AlertDialogHelper.dismissAlertDialog()

                                } else {
                                    Log.e(
                                        TAG,
                                        "onCreate::::::::MainActivityResponse::else::trueresponse::$response"
                                    )


                                    AlertDialogHelper.dismissAlertDialog()
                                    Log.e(
                                        TAG,
                                        "onCreate::::::::::::::schoollogo:::" + FefdyTeacherApplication.prefixurl + response.school_details.school_logo
                                    )

                                    activityMainBinding.teachernametext.text =
                                        "Welcome " + response.name + " !"


                                    if (response.school_details.school_logo.isNullOrEmpty()) {
                                        activityMainBinding.logo.setImageResource(R.drawable.fefdy_logo_toolbar)
                                        activityMainBinding.linearlayoutforschl.visibility =
                                            View.GONE
                                        Log.e(TAG, "adminApiCall::::if:::::")
                                    } else {
                                        Log.e(TAG, "adminApiCall::::else:::::")
//                                    activityMainBinding.logo.setImageResource(R.drawable.fefdylogo_new)
                                        activityMainBinding.linearlayoutforschl.visibility =
                                            View.VISIBLE
                                        Glide.with(this)
                                            .load(FefdyTeacherApplication.prefixurl + response.school_details.school_logo)
                                            .into(activityMainBinding.schoollogo)
                                    }



                                    activityMainBinding.requestCountBadge?.setText(response.chatcount)



                                    batchList = response.batches ?: emptyList()
                                    classTeacherList = response.classteacher ?: emptyList()
                                    subjectTeacherList = response.subjectteacher ?: emptyList()


                                    // Create a list to store the concatenated data
                                    val concatenatedList = mutableListOf<String>()

                                    // Loop through the data to create concatenated strings
                                    for (teacher in subjectTeacherList) {
                                        for (section in teacher.sections) {
                                            val concatenatedString =
                                                "${teacher.standard} ${section.section}"
                                            concatenatedList.add(concatenatedString)
                                        }
                                    }

                                    //setupAdapter(concatenatedList)


                                    Log.e(
                                        TAG,
                                        "adminApiCall:::::::otherclassromms$concatenatedList"
                                    )
                                    Log.e(
                                        TAG,
                                        "adminApiCall::classTeacherList:::::$classTeacherList"
                                    )

                                    if (classTeacherList.isNotEmpty()) {
                                        val firstClassTeacher = classTeacherList[0]
                                        majorStandard = firstClassTeacher.standard
                                        GetSet.setMajorStandard(majorStandard)
                                        majorSection =
                                            if (firstClassTeacher.sections.isNotEmpty()) {
                                                firstClassTeacher.sections[0]
                                            } else ({
                                                null
                                            }).toString()
                                    }

                                    activityMainBinding.classroomtext.text =
                                        "Your class " + majorStandard + "-" + majorSection + " is waiting for you!"


                                }
                            } else {
                                AlertDialogHelper.dismissAlertDialog()
                                Toast.makeText(this, "No response from server", Toast.LENGTH_SHORT)
                                    .show()
                            }

                        })


                } else {
                    Log.e(TAG, "adminApiCall::::::::::getset null or empty")
                }

            } catch (e: Exception) {
                Log.e(TAG, "adminApiCall: Exception occurred", e)
                AlertDialogHelper.dismissAlertDialog()
                Toast.makeText(this, "An error occurred. Please try again.", Toast.LENGTH_SHORT)
                    .show()
            }

        }


        /*    private fun setupAdapter(dataList: List<String>) {
                // Check if the list is empty
                if (dataList.isEmpty()) {
                    // Show the "No data found" message
                    activityMainBinding.noDataTextView.visibility = View.VISIBLE
                    activityMainBinding.subjectrecyclerview.visibility = View.GONE
                } else {
                    // Hide the "No data found" message and show the RecyclerView
                    activityMainBinding.noDataTextView.visibility = View.GONE
                    activityMainBinding.subjectrecyclerview.visibility = View.VISIBLE

                    // Set up the RecyclerView and adapter
                    val adapter = StandardAdapter(this, dataList)
                    activityMainBinding.subjectrecyclerview.layoutManager =
                        LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
                    activityMainBinding.subjectrecyclerview.adapter = adapter
                }
            }*/


        fun initializeGetSetValues() {
            val userid = PrefUtils.getString("userid", "")
            val accesstoken = PrefUtils.getString("token", "")
            val name = PrefUtils.getString("name", "") ?: ""
            val schoolname = PrefUtils.getString("schoolname", "") ?: ""

            if (!userid.isNullOrEmpty() && !accesstoken.isNullOrEmpty() && !name.isNullOrEmpty() && !schoolname.isNullOrEmpty()) {
                Log.e(TAG, "initializeGetSetValues::::::iff")
                GetSet.setUserid(userid)
                GetSet.setAccessToken(accesstoken)
                GetSet.setName(name)
                GetSet.setSchoolName(schoolname)

            } else {
                Log.e(TAG, "userid or accesstoken is null or empty")
            }
        }

        override fun iscontinue(choose: Boolean) {
            ClearData.clearSessionAndNavigateToLogin(this, Constants.LoggedOut)
        }

    }
