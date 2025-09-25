package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.R
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.ClassTeacher
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.Student
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivityNotificationBinding
import android.Manifest
import android.os.Build
import android.provider.Settings
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.FileItem
import com.google.gson.Gson
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.File

class StudentNotificationRequestActivity : BaseActivity(), AlertDialogHelper.ClickListener {

    private lateinit var binding: ActivityNotificationBinding
    lateinit var classTeacherList: List<ClassTeacher>
    private val TAG = "StudentNotificationRequestActivity"
    private val selectedStudentsList = mutableListOf<Student>()
    private lateinit var viewModel: MainViewModel
    val list: MutableList<String> = mutableListOf()
    val context: Context = this
    val selectedfileList = mutableListOf<FileItem>()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotificationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyInsetsToAppBar( binding.appBarLayout)


        viewModel = createViewModel()

        classTeacherList =
            intent.getParcelableArrayListExtra<ClassTeacher>("classteacherlist") ?: listOf()
        Log.e(TAG, "onCreate::::::::::listclas:::::$classTeacherList")

        setupClassSpinner(this, classTeacherList)


        binding.backicon.setOnClickListener {
            onBackPressed()
        }

        binding.submitBtn.setOnClickListener {
            val selectedStandard = binding.customSpinnerstandard.selectedItem as String
            val selectedSection = binding.customSpinnersection.selectedItem as String
            val linkText = binding.link.text
            val commentsText = binding.comments.text

            if (selectedStandard == "Standard") {
                Toast.makeText(this, "Please choose standard", Toast.LENGTH_SHORT).show()
            } else if (selectedSection == "Section") {
                Toast.makeText(this, "Please choose section", Toast.LENGTH_SHORT).show()
            } else if (selectedStudentsList.isEmpty()) {
                Toast.makeText(
                    this,
                    "There are no students selected for sending notifications!",
                    Toast.LENGTH_SHORT
                ).show()
            } else if (linkText.isEmpty()) {
                Toast.makeText(this, "Please fill title field", Toast.LENGTH_SHORT).show()
            } else if (commentsText.isEmpty()) {
                Toast.makeText(this, "Please fill message field", Toast.LENGTH_SHORT).show()
            } else {

                val imagePathData: List<File> = selectedfileList.map { it.file }

                val fileParts = imagePathData.map { file ->
                    if (file.exists()) {
                        Log.e(TAG, "File exists:::::11111111$file")
                        val requestBody =
                            RequestBody.create("multipart/form-data".toMediaTypeOrNull(), file)
                        MultipartBody.Part.createFormData("sentfiles[]", file.name, requestBody)
                    } else {
                        Log.e("TAG", "File does not exist: ${file.absolutePath}")
                        null
                    }
                }.filterNotNull()


                var listData = mutableListOf<String>()

                for (list in selectedStudentsList) {
                    listData.add(list.id.toString())
                }

                Log.e(TAG, "onCreate::::check::$listData")

                val gson = Gson() // Use Gson to convert list to JSON string
                val listDataJson = gson.toJson(listData) // Convert listData to JSON array string
                Log.e(TAG, "onCreate::::JSON::111:::::$listDataJson") // Should print: ["77"]

                Log.e(TAG, "onCreate::::::111$selectedStandard")
                Log.e(TAG, "onCreate::::::111$selectedSection")
                Log.e(TAG, "onCreate::::::111$linkText")
                Log.e(TAG, "onCreate::::::111$commentsText")
                Log.e(TAG, "onCreate::::::111$listData")
                Log.e(TAG, "onCreate::::::111$fileParts")

                studentNotificationRequest(selectedStandard,selectedSection,linkText.toString(), commentsText.toString(),listData,fileParts)

            }

        }








        binding.attachments.setOnClickListener {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {

                Log.e(TAG, "onCreate::::11111")
                requestPermissions.launch(
                    arrayOf(
                        Manifest.permission.READ_MEDIA_IMAGES,
                        Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
                    )
                )
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

                Log.e(TAG, "onCreate::::2222222")
                requestPermissions.launch(
                    arrayOf(
                        Manifest.permission.READ_MEDIA_IMAGES
                    )
                )
            } else {

                Log.e(TAG, "onCreate::::3333333")
                requestPermissions.launch(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE))
            }
        }

    }

    private val requestPermissions =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            val allPermissionsGranted = permissions.values.all { it }

            Log.e(TAG, ":::::11111::$allPermissionsGranted")
            Log.e(TAG, ":::::222222::$permissions")

            if (allPermissionsGranted) {
                openFilePicker()
            } else {
                PermissionAlertDialog()
            }
        }



    private fun PermissionAlertDialog() {
        val builder: AlertDialog.Builder = AlertDialog.Builder(context)
        builder
            .setMessage("Grant Storage Permission Access for Seamless File Sharing!")
            .setPositiveButton("Continue") { dialog, which ->

                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                val uri = Uri.fromParts("package", packageName, null)
                intent.data = uri
                startActivity(intent)
            }
        val dialog: AlertDialog = builder.create()
        dialog.show()
    }


    private val filePickerLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data: Intent? = result.data
                Log.e(TAG, ":::::::::::data:::::::$data")

                // Check for multiple selection (ClipData) or single selection (data?.data)
                data?.let { intentData ->
                    val clipData = intentData.clipData
                    if (clipData != null) {
                        for (i in 0 until clipData.itemCount) {
                            val uri = clipData.getItemAt(i).uri
                            processUri(uri)
                        }
                    } else {
                        Log.e(TAG, ":::::::::::else:::::::${intentData.data}")
                        val uri = intentData.data
                        uri?.let { processUri(it) }
                    }

                }
            }
        }



    private fun processUri(uri: Uri) {
        val (file, mimeType) = getFileFromUri(uri)
        file?.let { tempFile ->
            val fileSizeInMB = tempFile.length() / (1024.0 * 1024.0) // Convert bytes to MB

            if (fileSizeInMB > 2.0) {
                val message = "The selected file exceeds the 2 MB size limit. Please choose a smaller file."
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                return
            }

            Log.e(TAG, "File Path: ${tempFile.absolutePath}")
            Log.e(TAG, "MIME Type: $mimeType")

            selectedfileList.add(FileItem(tempFile, mimeType ?: ""))

            // Set up RecyclerView adapter with the updated fileList
            val attachmentsAdapter = AttachmentsAdapter(selectedfileList, this)
            binding.recyclerViewImage.layoutManager =
                LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
            binding.recyclerViewImage.adapter = attachmentsAdapter
        }
    }


    private fun cleanUpTempFiles() {
        val tempDir = cacheDir
        if (tempDir.exists() && tempDir.isDirectory) {
            tempDir.listFiles()?.forEach { file ->
                if (file.name.startsWith("temp_file")) {
                    val deleted = file.delete()
                    if (deleted) {
                        Log.d(TAG, "Deleted temporary file: ${file.name}")
                    } else {
                        Log.e(TAG, "Failed to delete temporary file: ${file.name}")
                    }
                }
            }
        }
    }



    private fun getFileFromUri(uri: Uri): Pair<File?, String?> {
        return try {
            val mimeType = contentResolver.getType(uri) // Get the MIME type
            val inputStream = contentResolver.openInputStream(uri)

            // Determine the file extension based on the MIME type
            val extension = when (mimeType) {
                "image/jpeg" -> ".jpg"
                "image/png" -> ".png"
                "application/pdf" -> ".pdf"
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document" -> ".docx"
                else -> ""
            }

            // Generate a unique identifier for the file
            val uniqueId = System.currentTimeMillis() // or use UUID.randomUUID().toString()

            // Create a temp file with the correct extension and unique identifier
            val tempFileName = "temp_file${uniqueId}${extension}"
            val file = File(cacheDir, tempFileName)

            inputStream?.use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            Pair(file, mimeType) // Return file and MIME type
        } catch (e: Exception) {
            e.printStackTrace()
            Pair(null, null)
        }
    }


    private fun openFilePicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "*/*"
            addCategory(Intent.CATEGORY_OPENABLE)
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        }
        filePickerLauncher.launch(Intent.createChooser(intent, "Select a File"))
    }

    private fun setupClassSpinner(context: Context, classDetails: List<ClassTeacher>) {
        val classNames =
            classDetails.map { it.standard }.toMutableList().apply { add(0, "Standard") }

        val classAdapter = ArrayAdapter(context, R.layout.simple_spinner_item, classNames)
        classAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.customSpinnerstandard.adapter = classAdapter

        binding.customSpinnerstandard.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    if (position > 0) {
                        val selectedClass = classDetails[position - 1]
                        setupSectionSpinner(context, selectedClass.sections)
                    } else {
                        setupSectionSpinner(context, emptyList())
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {

                }
            }
    }

    private fun setupSectionSpinner(context: Context, sections: List<String>) {
        val sectionAdapter = ArrayAdapter(
            context,
            R.layout.simple_spinner_item,
            sections.toMutableList().apply { add(0, "Section") })
        sectionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.customSpinnersection.adapter = sectionAdapter



        binding.customSpinnersection.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {

                    val selectedClass = binding.customSpinnerstandard.selectedItem as String
                    val selectedSection = binding.customSpinnersection.selectedItem as String

                    if (selectedClass != "Standard" && selectedSection != "Section") {
                        studentList(selectedClass, selectedSection, GetSet.getAccessToken())
                    }

                }

                override fun onNothingSelected(parent: AdapterView<*>?) {

                }
            }

    }


    private fun setupStudentsSpinner(context: Context, sections: List<Student>) {
        binding.customSpinnerstudentText.setOnClickListener {
            showStudentSelectionDialog(context, sections)
        }
        binding.customSpinnerstudentText.text = "Select student"
    }


    private fun showStudentSelectionDialog(context: Context, students: List<Student>) {

        val dialogView = LayoutInflater.from(context).inflate(
            com.VKANVSolutionsPrivatedLimited.FefdyTeachers.R.layout.dialog_student_selection,
            null
        )

        val dialog = AlertDialog.Builder(context)
            .setView(dialogView)
            .create()

        val recyclerView =
            dialogView.findViewById<RecyclerView>(com.VKANVSolutionsPrivatedLimited.FefdyTeachers.R.id.studentRecyclerViewone)
        recyclerView.layoutManager = LinearLayoutManager(context)

        val noStudentsTextView =
            dialogView.findViewById<TextView>(com.VKANVSolutionsPrivatedLimited.FefdyTeachers.R.id.tvNoStudentsFound)

        // Add "All Students" option at the top of the list
        val allStudentsOption = Student(id = -1, name = "All Students", standard = "", section = "")
        val studentsWithAllOption = mutableListOf(allStudentsOption).apply { addAll(students) }

        Log.e(TAG, "showStudentSelectionDialog:::::$studentsWithAllOption")

        // Create and set the adapter with the updated student list
        val studentSelectionAdapter =
            StudentSelectionAdapter(context, studentsWithAllOption, selectedStudentsList)
        recyclerView.adapter = studentSelectionAdapter

        if (students.isEmpty()) {
            noStudentsTextView.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            noStudentsTextView.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }

        dialogView.findViewById<Button>(com.VKANVSolutionsPrivatedLimited.FefdyTeachers.R.id.btnDone)
            .setOnClickListener {

                val selectedStudents = studentSelectionAdapter.getSelectedStudents()

                // Check if "All Students" is selected
                if (selectedStudents.any { it.id == -1 }) {
                    // If "All Students" is selected, add all student names to the spinner
                    binding.customSpinnerstudentText.text = "All Students"
                    selectedStudentsList.clear()
                    selectedStudentsList.addAll(students) // Add all students to the selected list

                    Log.e(TAG, "showStudentSelectionDialog::::::11$selectedStudentsList")
                    Log.e(TAG, "showStudentSelectionDialog::::::222$students")
                } else {
                    // Otherwise, add only selected students
                    val selectedNames = selectedStudents.joinToString(", ") { it.name }
                    binding.customSpinnerstudentText.text = if (selectedNames.isNotEmpty()) {
                        selectedNames
                    } else {
                        "Select student"
                    }

                    selectedStudentsList.clear()
                    selectedStudentsList.addAll(selectedStudents)
                }

                dialog.dismiss()
            }

        dialog.show()
    }

    // Handle Permission Result
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1001) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openFilePicker()
            } else {
                openFilePicker()
                // Toast.makeText(this, "Storage permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }


    private fun studentNotificationRequest(standard: String, section: String, title: String, message: String,  student: List<String> , sendfiles: List<MultipartBody.Part>) {

        Log.e(TAG, "studentNotificationRequest:::::acces::"+ GetSet.getAccessToken() )


        val gson = Gson()
        val studentJson = gson.toJson(student)
        Log.e(TAG, "studentNotificationRequest:::::$studentJson")

        val studentBody = RequestBody.create("application/json".toMediaTypeOrNull(), studentJson)
        val token = RequestBody.create("text/plain".toMediaTypeOrNull(), GetSet.getAccessToken())
        val standardBody = RequestBody.create("text/plain".toMediaTypeOrNull(), standard)
        val sectionBody = RequestBody.create("text/plain".toMediaTypeOrNull(), section)
        val titleBody = RequestBody.create("text/plain".toMediaTypeOrNull(), title)
        val messageBody = RequestBody.create("text/plain".toMediaTypeOrNull(), message)
      /*  val studentBody =
            RequestBody.create("text/plain".toMediaTypeOrNull(), student.joinToString(","))*/

        Log.e(TAG, "studentNotificationRequest::::::1111::::::::::::$token")
        Log.e(TAG, "studentNotificationRequest::::::2222::::::::::::$standardBody")
        Log.e(TAG, "studentNotificationRequest::::::3333::::::::::::$sectionBody")
        Log.e(TAG, "studentNotificationRequest::::::4444::::::::::::$titleBody")
        Log.e(TAG, "studentNotificationRequest::::::5555::::::::::::$messageBody")
        Log.e(TAG, "studentNotificationRequest::::::6666::::::::::::$studentBody")
        Log.e(TAG, "studentNotificationRequest::::::7777::::::::::::$sendfiles")

        AlertDialogHelper.showAlertDialog(this)
        viewModel.studentNotificationRequest(token, standardBody, sectionBody, titleBody, messageBody, studentBody, sendfiles)
            .observe(this, Observer { response ->

                Log.e(TAG, "studentNotificationRequest::::activity::::$response")

                Log.e(TAG, "response::studentNotificationRequest:::Activity$response")
                if (response != null) {
                                        if (response.status.equals("error")) {
                                            AlertDialogHelper.dismissAlertDialog()
                                            AlertDialogHelper.showCustomAlertDialog(
                                                this@StudentNotificationRequestActivity,
                                                "Your account has used on another mobile, So we can't able to continue!",
                                                this@StudentNotificationRequestActivity,
                                                "", "Logout"
                                            )

                                        } else if (response.status.equals("false")) {
                                            AlertDialogHelper.dismissAlertDialog()
                                            Toast.makeText(this, response.message, Toast.LENGTH_SHORT).show()

                                        } else{

                                            AlertDialogHelper.dismissAlertDialog()
                                            successfullySentdialog()

                                        }

                } else {
                    AlertDialogHelper.dismissAlertDialog()
                    Toast.makeText(this, "No response from server", Toast.LENGTH_SHORT).show()
                }
            })

    }

    private fun studentList(standard: String, section: String, accesstoken: String) {

        selectedStudentsList.clear()
        AlertDialogHelper.showAlertDialog(this)

        Log.e(TAG, "studentList::::::::1111$standard")
        Log.e(TAG, "studentList::::::::1111$section")
        Log.e(TAG, "studentList::::::::1111$accesstoken")

        viewModel.studentList(standard, section, accesstoken)
            .observe(this, Observer { response ->
                if (response != null) {
                    Log.e("TAG", "onCreate::::::::studentList::response:::$response")

                    if (response.status == "error") {

                        AlertDialogHelper.dismissAlertDialog()
                        AlertDialogHelper.showCustomAlertDialog(
                            this@StudentNotificationRequestActivity,
                            "Your account has used on another mobile, So we can't able to continue!",
                            this@StudentNotificationRequestActivity,
                            "", "Logout"
                        )

                    } else if (response.status == "false") {
                        AlertDialogHelper.dismissAlertDialog()
                        Toast.makeText(this, "False data", Toast.LENGTH_SHORT).show()
                    } else {

                        AlertDialogHelper.dismissAlertDialog()
                        if (response.studentlist.isEmpty()) {
                            setupStudentsSpinner(this, listOf())
                        } else {
                            setupStudentsSpinner(this, response.studentlist)
                        }
                    }
                } else {
                    AlertDialogHelper.dismissAlertDialog()
                    Toast.makeText(this, "No response from server", Toast.LENGTH_SHORT).show()
                }


            })
    }


    fun successfullySentdialog(){

        // Show success dialog
        AlertDialog.Builder(this)
            .setTitle("Success")
            .setMessage("Notification sent successfully")
            .setCancelable(false)
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
                finish() // Finish the activity
            }
            .show()
    }



    override fun onDestroy() {
        super.onDestroy()

        Log.e(TAG, "onDestroy::::::1111" )
       // Toast.makeText(this,"On Destroyed",Toast.LENGTH_SHORT).show()
        cleanUpTempFiles()
    }




    override fun onBackPressed() {
        super.onBackPressed()
    }

    override fun iscontinue(choose: Boolean) {
        ClearData.clearSessionAndNavigateToLogin(this, Constants.LoggedOut)
    }


}
