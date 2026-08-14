package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import coil.load
import coil.transform.CircleCropTransformation
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.FefdyTeacherApplication.Companion.TAG
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.FefdyTeacherApplication.Companion.prefixurl
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivityProfileBinding
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream

class ProfileActivity : BaseActivity(), AlertDialogHelper.ClickListener {
    companion object {
        const val GALLERY_REQUEST_CODE = 100
        const val CAMERA_REQUEST_CODE = 200
        private const val REQUEST_PERMISSION_CODE = 1001
    }

    lateinit var activityProfileBinding: ActivityProfileBinding
    private var apiRepository = ApiRepository()
    lateinit var phnumberRequestBody: RequestBody
    lateinit var UserIdRequestBody: RequestBody
    lateinit var nameRequestBody: RequestBody
    lateinit var dobRequestBody: RequestBody
    lateinit var addressRequestBody: RequestBody
    lateinit var accesstokenRequestBody: RequestBody
 /*   private lateinit var sharedPreferencesHelper: SharedPreferencesHelper*/
    lateinit var deviceToken: String
    lateinit var context: Context
    private  lateinit var viewModel :MainViewModel

    @SuppressLint("SuspiciousIndentation")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityProfileBinding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(activityProfileBinding.root)
        applyInsetsToAppBar( activityProfileBinding.appBarLayout)

        apiRepository = ApiRepository()
        context = this
        viewModel = createViewModel()




        accesstokenRequestBody =
            GetSet.getAccessToken().toRequestBody("text/plain".toMediaTypeOrNull())
        Log.e(TAG, "onCreate::::::accesstokenRequestbody$accesstokenRequestBody")

        Log.e(TAG, "onCreate::::::::::"+ GetSet.getAccessToken() )

        deviceToken = PrefUtils.getString("devicetoken", "").toString()

        Log.e(TAG, "onCreate::::::::devcietoken$deviceToken")
        Log.e(TAG, "onCreate::::::::schoolname${GetSet.getSchoolName()}")


        if (GetSet.getUserid().isNotEmpty() && GetSet.getAccessToken().isNotEmpty()) {

            Log.e(TAG, "onCreate::::::useridddd" +GetSet.getUserid())
            Log.e(TAG, "onCreate::::::getaccess" +GetSet.getAccessToken())

            ProfileApi(GetSet.getUserid(), GetSet.getAccessToken())
            AlertDialogHelper.showAlertDialog(this)

        } else {
            Toast.makeText(this, "Some data is missing, Please contact principal", Toast.LENGTH_SHORT).show()
        }


        activityProfileBinding.schoolnameedit.setText(GetSet.getSchoolName())

        activityProfileBinding.backicon.setOnClickListener {
            FefdyTeacherApplication.preventMultiClick(activityProfileBinding.backicon)
            onBackPressed()
        }

        activityProfileBinding.deleteaccount.setOnClickListener {


            AlertDialog.Builder(this)
                .setTitle("Alert!")
                .setMessage("Are you sure you want to Delete Your Account?")
                .setPositiveButton("Delete") { dialog, which ->
                    if (isNetworkAvailable()) {
                        Log.e(TAG, "onCreate::::::if:::::")
                        if (GetSet.getUserid() != null && GetSet.getUserid().isNotEmpty() && GetSet.getAccessToken() != null && GetSet.getAccessToken().isNotEmpty()) {
                            accounDeletionApi(GetSet.getUserid(), GetSet.getAccessToken())
                        }
                    } else {
                        CallNetwork()
                    }

                }
                .setNegativeButton("Cancel") { dialog, which ->
                    Log.e("TAG", "Dialog cancelled")
                    dialog.dismiss()
                }
                .show()


        }


        UserIdRequestBody = GetSet.getUserid().toRequestBody("text/plain".toMediaTypeOrNull())


        activityProfileBinding.logoutImage.setOnClickListener {
            FefdyTeacherApplication.preventMultiClick(activityProfileBinding.logoutImage)
            AlertDialog.Builder(this)
                .setTitle("Alert!")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Logout") { dialog, which ->
                    if (isNetworkAvailable()) {

                        if (!GetSet.getUserid().isNullOrEmpty() && !GetSet.getAccessToken().isNullOrEmpty()) {
                            Log.e(TAG, "onCreate:::::devicetoken:::::iff$deviceToken::::::::::::userid:::${GetSet.getUserid()}")
                           logoutapi(GetSet.getUserid(), GetSet.getAccessToken())
                        }else{
                            Toast.makeText(this, "Some data is missing, Kindly contact admin", Toast.LENGTH_SHORT).show()

                        }
                    } else {
                        CallNetwork()
                    }
                }
                .setNegativeButton("Cancel") { dialog, which ->
                    Log.e(TAG, "Dialog cancelled")
                    dialog.dismiss()
                }
                .show()
        }

        activityProfileBinding.profileImage.setOnClickListener {
            FefdyTeacherApplication.preventMultiClick(activityProfileBinding.profileImage)
            showBottomSheetForGallery()   // no permission needed just to show options
        }

        SetButtonTouchAnimation(activityProfileBinding.logoutImage)

        activityProfileBinding.namelay.isEnabled = false
        activityProfileBinding.addressLay.isEnabled = false
        activityProfileBinding.phonenumberLayyy.isEnabled = false



        activityProfileBinding.editButton?.setOnClickListener {

            FefdyTeacherApplication.preventMultiClick(activityProfileBinding.editButton)
                if (activityProfileBinding.editButton!!.text == "Save") {
                    val updatedPhoneNumber =
                        activityProfileBinding.phonenumber.text.toString().trim()
                    val updatedAddress = activityProfileBinding.address.text.toString().trim()
                    Log.e(TAG, "onCreate:::::::::+++::::: $updatedPhoneNumber")
                    Log.e(TAG, "onCreate::::::::-----::::: $updatedAddress")
                    if (updatedPhoneNumber.isEmpty() || updatedPhoneNumber.length != 10 || !updatedPhoneNumber.all { it.isDigit() }) {
                        Log.e(TAG, "onCreate:::::::::222::::: ")
                        activityProfileBinding.phonenumber.error = "Please check your phone number"
                    } else if (updatedAddress.isEmpty() || updatedAddress.length <= 5) {
                        Log.e(TAG, "onCreate:::::::::1111::::: ")
                        activityProfileBinding.address.error = "Please check your address"
                    } else {
                        phnumberRequestBody =
                            updatedPhoneNumber.toRequestBody("text/plain".toMediaTypeOrNull())
                        addressRequestBody =
                            updatedAddress.toRequestBody("text/plain".toMediaTypeOrNull())

                        Log.e(TAG, "onCreate::::::::::userid::$UserIdRequestBody")
                        Log.e(TAG, "onCreate::::::::::phn::$phnumberRequestBody")
                        Log.e(TAG, "onCreate::::::::::add::$addressRequestBody")
                        Log.e(TAG, "onCreate::::::::::accesstoken::$accesstokenRequestBody")

                        if (phnumberRequestBody != null && addressRequestBody != null && UserIdRequestBody != null && dobRequestBody != null) {

                            Log.e(TAG, "onCreate::::::122222222222222222222222222"  )
                            EditProfile(
                                UserIdRequestBody,
                                phnumberRequestBody,
                                addressRequestBody,
                                null,
                                accesstokenRequestBody
                            )
                        } else {
                            Toast.makeText(
                                this,
                                "Some data is missing, Kindly contact admin",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        // After saving the changes, disable editing for the EditText fields again
                        activityProfileBinding.studentname.isEnabled = false
                        activityProfileBinding.phonenumber.isEnabled = false
                        activityProfileBinding.address.isEnabled = false

                        // Change the button text back to "Edit"
                        activityProfileBinding.editButton!!.text = "Edit"
                    }
                } else {
                    activityProfileBinding.phonenumber.isEnabled = true
                    activityProfileBinding.address.isEnabled = true
                    // Change the button text to indicate "Save"
                    activityProfileBinding.editButton!!.text = "Save"
                }




        }


    }

    private val requestCameraPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) captureFromCamera() else showPermissionAlertDialog()
    }

    private  fun accounDeletionApi(userid :String , token :String){

        viewModel.accountDeletion(userid, token )

            .observe(this, Observer { response ->
                if (response != null ) {

                    if (response.get("status").equals("error")) {
                        AlertDialogHelper.dismissAlertDialog()
                        AlertDialogHelper.showCustomAlertDialog(
                            this@ProfileActivity,
                            "Your account has used on another mobile, So we can't able to continue!",
                            this@ProfileActivity,
                            "", "Logout"
                        )

                    } else if (response.get("status").equals("false")) {

                        Toast.makeText(this@ProfileActivity, response.get("message"), Toast.LENGTH_SHORT).show()
                        AlertDialogHelper.dismissAlertDialog()

                    } else{

                        Toast.makeText(this@ProfileActivity, response.get("message"), Toast.LENGTH_SHORT).show()
                        val intent = Intent(this@ProfileActivity, LoginActivity::class.java)
                        intent.flags =
                            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()

                        ClearData.clearSessionAndNavigateToLogin(context,"Account deleted successfully!")

                        AlertDialogHelper.dismissAlertDialog()

                    }


                } else {
                    // Handle no response or error
                    Toast.makeText(this, "No response from server", Toast.LENGTH_SHORT).show()
                }
            })

    }



    private fun logoutapi(userid: String,accesstoken: String) {

        AlertDialogHelper.showAlertDialog(this)

        viewModel.logOut(userid, accesstoken ).observe(this, Observer { response ->
                if (response != null ) {

                    if (response.get("status").equals("error")) {
                        AlertDialogHelper.dismissAlertDialog()
                        AlertDialogHelper.showCustomAlertDialog(
                            this@ProfileActivity,
                            "Your account has used on another mobile, So we can't able to continue!",
                            this@ProfileActivity,
                            "", "Logout"
                        )

                    } else if (response.get("status").equals("false")) {

                        Toast.makeText(this@ProfileActivity, response.get("message"), Toast.LENGTH_SHORT).show()
                        AlertDialogHelper.dismissAlertDialog()

                    } else{

                        val intent = Intent(this@ProfileActivity, LoginActivity::class.java)
                        intent.flags =
                            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                        ClearData.clearSessionAndNavigateToLogin(context,Constants.LoggedOut)
                        AlertDialogHelper.dismissAlertDialog()

                    }
                } else {

                    Toast.makeText(this, "No response from server", Toast.LENGTH_SHORT).show()
                }
            })
    }



    private fun ProfileApi(userid: String, accesstoken: String) {
        Log.e(TAG, "ProfileApi:::::INNN" )
        CoroutineScope(Dispatchers.Main).launch {
            val result = apiRepository.profile(userid, accesstoken)
            Log.e(TAG, "ProfileApi:::::::::::::: $result")
            if (result != null) {
                result.let {
                    if (result.status == "true") {

                        Log.e(
                            TAG,
                            "ProfileApi:::::::profileImage" + prefixurl + result.profileimage
                        )
                        if (result.name != null && result.name.isNotEmpty()) {
                            Log.e(TAG, "ProfileApi::::::00:::::::: ${result.name}")

                            activityProfileBinding.studentname.setText(result.name)
                            nameRequestBody =
                                result.name.toRequestBody("text/plain".toMediaTypeOrNull())
                            Log.e(TAG, "ProfileApi::::::00:::::::: $nameRequestBody")
                        } else {
                            Log.e(TAG, "ProfileApi::::::00:::else:::::")
                            activityProfileBinding.studentname.setText("empty")
                            nameRequestBody =
                                "empty".toRequestBody("text/plain".toMediaTypeOrNull())
                        }

                        if (result.phonenumber != null && result.phonenumber.isNotEmpty()) {
                            Log.e(TAG, "ProfileApi::::::01:::::::: ${result.phonenumber}")

                            activityProfileBinding.phonenumber.setText(result.phonenumber)
                            phnumberRequestBody =
                                result.phonenumber.toRequestBody("text/plain".toMediaTypeOrNull())
                            Log.e(TAG, "ProfileApi::::::01:::::::: $phnumberRequestBody")
                        } else {
                            Log.e(TAG, "ProfileApi::::::01:::else:::::")
                            activityProfileBinding.phonenumber.setText("empty")
                            phnumberRequestBody =
                                "empty".toRequestBody("text/plain".toMediaTypeOrNull())
                        }

                        if (result.address != null && result.address.isNotEmpty()) {
                            activityProfileBinding.address.setText(result.address)
                            Log.e(TAG, "ProfileApi::::::::02:::::: $result.address")
                            addressRequestBody =
                                result.address.toRequestBody("text/plain".toMediaTypeOrNull())
                            Log.e(TAG, "ProfileApi::::::::02:::::: $addressRequestBody")

                        } else {
                            Log.e(TAG, "ProfileApi::::::::02::else:::: ")
                            activityProfileBinding.address.setText("empty")
                            addressRequestBody =
                                "empty".toRequestBody("text/plain".toMediaTypeOrNull())
                        }


                        if (result.dob != null && result.dob.isNotEmpty()) {
                            Log.e(TAG, "ProfileApi::::::::03:::::: ${result.dob}")
                            dobRequestBody =
                                result.dob.toRequestBody("text/plain".toMediaTypeOrNull())
                            Log.e(TAG, "ProfileApi::::::::03:::::: $dobRequestBody")
                        } else {
                            dobRequestBody = "empty".toRequestBody("text/plain".toMediaTypeOrNull())
                        }

                        if (result.profileimage != null && result.profileimage.isNotEmpty()) {
                            Log.e(TAG, "ProfileApi::::::::propic:::::: ${prefixurl+ result.profileimage}")

                            activityProfileBinding.profileImage.load(prefixurl + result.profileimage) {
                                crossfade(true)
                                placeholder(R.drawable.profile_pic)
                                transformations(CircleCropTransformation())
                            }
                        } else {
                            activityProfileBinding.profileImage.load(R.drawable.profile_pic) {
                                crossfade(true)
                                transformations(CircleCropTransformation())
                            }
                            Log.e(TAG, "ProfileApi:::::pimage:::else:::::: $result")
                        }
                        AlertDialogHelper.dismissAlertDialog()
                    } else if (result.status == "false") {
                        AlertDialogHelper.dismissAlertDialog()
                        Log.e(TAG, "ProfileApi:::::status:::false:::::: $result")
                        Toast.makeText(
                            this@ProfileActivity,
                            "status false, please contact admin",
                            Toast.LENGTH_SHORT
                        ).show()
                        Log.e(
                            ContentValues.TAG,
                            "fetchDataFromApi::::::::111111 Status is not true"
                        )
                    } else if (result.status == "error") {
                        Log.e(ContentValues.TAG, "loginApi:::::::error:::::: ${result.status}")
                        AlertDialogHelper.dismissAlertDialog()
                        AlertDialogHelper.showCustomAlertDialog(
                            this@ProfileActivity,
                            "Your account has used on another mobile, So we can't able to continue!",
                            this@ProfileActivity,
                            "","Logout"
                        )
                    } else {

                    }
                    // Handle successful response
                } ?: run {
                    // Handle error or null response
                }
            } else {
                Toast.makeText(this@ProfileActivity, "Something went wrong", Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }


//    private val requestPermissions =
//        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
//            Log.e(TAG, ":::::::::permisiions initial$permissions")
//            if (permissions.all { it.value }) {
//                Log.e(TAG, ":::::ifpermissions::::::$permissions")
//                // All permissions are granted, proceed with your logic
//                showBottomSheetForGallery()
//            } else {
//                Log.e(TAG, ":::::::else permisions::::::::::$permissions")
//                showPermissionAlertDialog()
//            }
//        }


    // keep your existing pickMedia launcher (the happy path)
    private val pickMedia = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) handlePickedImage(uri) else Log.e(TAG, "No image selected")
    }

    // NEW: fallback for devices without the system photo picker
    private val getContentLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { handlePickedImage(it) }
        }
    }

    // NEW: pick whichever this device can actually handle
    private fun openImagePicker() {
        // same action the PickVisualMedia contract uses (== MediaStore.ACTION_PICK_IMAGES)
        val pickImages = Intent("android.provider.action.PICK_IMAGES").apply { type = "image/*" }

        if (pickImages.resolveActivity(packageManager) != null) {
            // picker really exists here — safe to use the contract
            try {
                pickMedia.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
                return
            } catch (e: ActivityNotFoundException) {
                Log.e(TAG, "Photo picker launch failed, falling back: ${e.message}")
            }
        }

        // no photo picker — fall back to the classic document picker
        val getContent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "image/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        if (getContent.resolveActivity(packageManager) != null) {
            getContentLauncher.launch(getContent)
        } else {
            Toast.makeText(this, "No app available to pick an image", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handlePickedImage(uri: Uri) {
        try {
            val tempFile = File(cacheDir, "picked_image.jpg")
            contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempFile).use { output -> input.copyTo(output) }
            } ?: run {
                Toast.makeText(this, "Couldn't read the selected image", Toast.LENGTH_SHORT).show()
                return
            }

            val bitmap = BitmapFactory.decodeFile(tempFile.absolutePath)
            val rotatedBitmap = rotateBitmapFromExif(tempFile.absolutePath, bitmap)
            val compressedBitmap = compressImage(rotatedBitmap)
            val compressedFile = File(cacheDir, "compressed_image.jpg")
            saveBitmapToFile(compressedBitmap, compressedFile)

            val requestFile = RequestBody.create("image/*".toMediaTypeOrNull(), compressedFile)
            val imagePart = MultipartBody.Part.createFormData(
                "profileimage", compressedFile.name, requestFile
            )

            EditProfile(
                UserIdRequestBody, phnumberRequestBody, addressRequestBody,
                imagePart, accesstokenRequestBody
            )

            activityProfileBinding.profileImage.load(uri) {
                crossfade(true)
                transformations(CircleCropTransformation())
            }
        } catch (e: Exception) {
            Log.e(TAG, "handlePickedImage error: ${e.message}")
            Toast.makeText(this, "Something went wrong with the image", Toast.LENGTH_SHORT).show()
        }
    }


//    private fun getMediaPermission() {
//        val permissionArray = when {
//            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU -> {
//                Log.e(TAG, "getMediaPermission:::11" )
//                arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.CAMERA)
//            }
//            else -> {
//                Log.e(TAG, "getMediaPermission:::22" )
//                arrayOf(Manifest.permission.CAMERA)
//            }
//        }
//        requestPermissions.launch(permissionArray)
//    }

/*
    private fun getMediaPermission() {
        val permissionArray = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                Log.e(TAG, "openGalleryNew::::::111111")
                // For Android 13 (API level 33) or higher
                arrayOf(
                    Manifest.permission.READ_MEDIA_IMAGES,
                    Manifest.permission.READ_MEDIA_VIDEO,
                    Manifest.permission.CAMERA
                )
            }

            Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> {
                Log.e(TAG, "openGalleryNew::::::22222")
                // For Android 14 (API level 34) or higher
                arrayOf(
                    Manifest.permission.READ_MEDIA_IMAGES,
                    Manifest.permission.READ_MEDIA_VIDEO,
                    Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED,
                    Manifest.permission.CAMERA
                )
            }

            else -> {
                Log.e(TAG, "openGalleryNew::::::333333")
                // For Android versions below 13
                arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.CAMERA)
            }
        }
        requestPermissions.launch(permissionArray)
    }
*/

    private fun showPermissionAlertDialog() {
        val alertDialogBuilder = androidx.appcompat.app.AlertDialog.Builder(this)
        alertDialogBuilder.apply {
            setMessage("Enable Storage Permissions For Better Experience!")
            setPositiveButton("Yes") { dialog, which ->

                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                val uri = Uri.fromParts("package", packageName, null)
                intent.data = uri
                startActivity(intent)
            }
        }
        val alertDialog = alertDialogBuilder.create()
        alertDialog.show()
    }


    private fun showBottomSheetForGallery() {
        val bottomSheetView =
            LayoutInflater.from(this).inflate(com.VKANVSolutionsPrivatedLimited.FefdyTeachers.R.layout.bottom_sheet_options, null)
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(bottomSheetView)

        val btnCamera = bottomSheetView.findViewById<LinearLayout>(com.VKANVSolutionsPrivatedLimited.FefdyTeachers.R.id.cameraLay)
        val btnGallery =
            bottomSheetView.findViewById<LinearLayout>(com.VKANVSolutionsPrivatedLimited.FefdyTeachers.R.id.GalleryLay)

        // in showBottomSheetForGallery(), for the camera button:
        btnCamera.setOnClickListener {
            dialog.dismiss()
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
                captureFromCamera()
            } else {
                requestCameraPermission.launch(Manifest.permission.CAMERA)
            }
        }

        btnGallery.setOnClickListener {
            dialog.dismiss()
            openImagePicker()
        }

        dialog.show()
    }


    private fun startGalleryIntent() {
        Log.e("TAG", "openGallery:::::::::::opengalleryMethod")
        val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(galleryIntent, GALLERY_REQUEST_CODE)
    }


    private fun captureFromCamera() {
        Log.e("TAG", "openGallery:::::::::::openCameraMethod")
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        startActivityForResult(intent, CAMERA_REQUEST_CODE)
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)


        if (requestCode == GALLERY_REQUEST_CODE && resultCode == Activity.RESULT_OK && data != null) {
            val selectedImageUri: Uri? = data.data

            selectedImageUri?.let { uri ->
                // Get the actual file path from the content resolver
                val filePath = getFilePathFromUri(uri)

                Log.e(TAG, "onActivityResult::::::::filepath$filePath")
                if (filePath != null) {
                    val file = File(filePath)
                    if (file.exists()) {
                        Log.e(TAG, "onActivityResult:::::fileexists$file")

                        // Decode and rotate the bitmap based on Exif orientation
                        val bitmap = BitmapFactory.decodeFile(filePath)
                        val rotatedBitmap = rotateBitmapFromExif(filePath, bitmap)

                        // Compress the rotated bitmap
                        val compressedBitmap = compressImage(rotatedBitmap)

                        // Create a file from the compressed bitmap
                        val compressedFile = File(cacheDir, "compressed_image.jpg")
                        saveBitmapToFile(compressedBitmap, compressedFile)

                        // File exists, proceed with uploading
                        // Convert the file to a request body and create a multipart body part
                        val requestFile =
                            RequestBody.create("image/*".toMediaTypeOrNull(), compressedFile)

                        val imagePart = MultipartBody.Part.createFormData(
                            "profileimage",
                            compressedFile.name,
                            requestFile
                        )

                        Log.e(TAG, "onActivityResult:::::::reqfile:::$requestFile")
                        Log.e(TAG, "onActivityResult::::imgpart::::::$imagePart")

                        if (phnumberRequestBody != null && addressRequestBody != null && UserIdRequestBody != null && dobRequestBody != null && imagePart != null) {
                            EditProfile(
                                UserIdRequestBody,
                                phnumberRequestBody,
                                addressRequestBody,
                                imagePart,
                                accesstokenRequestBody
                            )
                        } else {
                            Toast.makeText(
                                this,
                                "Some data is missing, Kindly contact admin",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        // Load the selected image into the profile image view using Glide
                        Glide.with(this)
                            .load(selectedImageUri)
                            .into(activityProfileBinding.profileImage as ImageView)

                    } else {
                        // File does not exist, handle the error
                        Log.e("TAG", "Selected file does not exist")
                        Toast.makeText(this, "Selected file does not exist", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    // Failed to get file path, handle the error
                    Log.e("TAG", "Failed to get file path from URI")
                    Toast.makeText(
                        this,
                        "Failed to get file path from URI",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        } else if (requestCode == CAMERA_REQUEST_CODE && resultCode == RESULT_OK) {
            // Extract the image data directly from the intent extras
            val imageBitmap = data?.extras?.get("data") as? Bitmap

            // Convert the Bitmap to a Uri
            val selectedImageUri = imageBitmap?.let { bitmap ->
                ImageHelper.bitmapToUri(contentResolver, bitmap)
            }

            selectedImageUri?.let { uri ->
                // Get the actual file path from the content resolver
                val filePath = getFilePathFromUri(uri)

                Log.e(TAG, "onActivityResult::::::::filepath$filePath")
                if (filePath != null) {
                    val file = File(filePath)
                    if (file.exists()) {
                        Log.e(TAG, "onActivityResult:::::file exists")

                        // Convert the file to a request body and create a multipart body part
                        val requestFile = RequestBody.create("image/*".toMediaTypeOrNull(), file)
                        val imagePart = MultipartBody.Part.createFormData(
                            "profileimage",
                            file.name,
                            requestFile
                        )


                        Log.e(TAG, "onActivityResult::::::addressCamera$addressRequestBody")

                        if (phnumberRequestBody != null && addressRequestBody != null && UserIdRequestBody != null && dobRequestBody != null && imagePart != null) {
                            EditProfile(
                                UserIdRequestBody,
                                phnumberRequestBody,
                                addressRequestBody,
                                imagePart,
                                accesstokenRequestBody
                            )
                        } else {
                            Toast.makeText(
                                this,
                                "Some data is missing, Kindly contact admin",
                                Toast.LENGTH_SHORT
                            ).show()
                        }


                        // Load the captured image into the profile image view using Glide
                        Glide.with(this)
                            .load(uri)
                            .into(activityProfileBinding.profileImage as ImageView)
                    } else {
                        // File does not exist, handle the error
                        Log.e("TAG", "Selected file does not exist")
                        Toast.makeText(this, "Selected file does not exist", Toast.LENGTH_SHORT)
                            .show()
                    }
                } else {
                    // Failed to get file path, handle the error
                    Log.e("TAG", "Failed to get file path from URI")
                    Toast.makeText(this, "Failed to get file path from URI", Toast.LENGTH_SHORT)
                        .show()
                }
            }

        }

    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        Log.e(TAG, "onRequestPermissionsResult::::::initial")
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == Companion.REQUEST_PERMISSION_CODE) {
            Log.e(TAG, "onRequestPermissionsResult:::::::::1111111")

            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.e(TAG, "onRequestPermissionsResult:::::::::22222")

                startGalleryIntent()
            } else {
                Log.e(TAG, "onRequestPermissionsResult:::::::::3333333")
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show()
            }
        }

    }

    // Function to save the bitmap to a file
    fun saveBitmapToFile(bitmap: Bitmap, file: File) {
        try {
            val outputStream: OutputStream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
            outputStream.flush()
            outputStream.close()
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }


    // Function to decode and rotate the bitmap based on Exif orientation
    fun rotateBitmapFromExif(filePath: String, bitmap: Bitmap): Bitmap {
        val ei = ExifInterface(filePath)
        val orientation = ei.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_UNDEFINED
        )
        return when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> rotateBitmapByAngle(bitmap, 90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> rotateBitmapByAngle(bitmap, 180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> rotateBitmapByAngle(bitmap, 270f)
            else -> bitmap
        }
    }

    // Function to rotate the bitmap by a specified angle
    fun rotateBitmapByAngle(bitmap: Bitmap, angle: Float): Bitmap {
        val matrix = Matrix()
        matrix.postRotate(angle)
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }


    private fun getFilePathFromUri(uri: Uri): String? {
        val projection = arrayOf(MediaStore.Images.Media.DATA)
        val cursor = contentResolver.query(uri, projection, null, null, null)
        val filePath: String? = cursor?.use { cursor ->
            val columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
            cursor.moveToFirst()
            cursor.getString(columnIndex)
        }
        cursor?.close()
        return filePath

    }

    private fun compressImage(bitmap: Bitmap, quality: Int = 80): Bitmap {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
        val byteArray = outputStream.toByteArray()
        return BitmapFactory.decodeByteArray(byteArray, 0, byteArray.size)
    }


    fun SetButtonTouchAnimation(button: ImageView) {
        button.setOnTouchListener { view, motionEvent ->
            when (motionEvent.action) {
                MotionEvent.ACTION_DOWN -> {
                    // Button pressed animation (e.g., scale down and reduce elevation)
                    view.animate()
                        .scaleX(0.5f)
                        .scaleY(0.5f)
                        .translationZ(2f)
                        .setDuration(50)
                        .start()

                }

                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    // Button released animation (e.g., return to normal scale and elevation)
                    view.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .translationZ(4f)
                        .setDuration(50)
                        .start()
                    view.performClick()
                }
            }
            true
        }
    }


    private fun EditProfile(userid: RequestBody, phonenumber: RequestBody, address: RequestBody, imagePart: MultipartBody.Part?, accesstoken: RequestBody) {
        AlertDialogHelper.showAlertDialog(this)
        Log.e(ContentValues.TAG, "fetchDataFromApi:::::::::::::username +$userid")
        Log.e(ContentValues.TAG, "fetchDataFromApi:::::::::::::username +$imagePart")
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val result =
                    apiRepository.EditProfile(userid, phonenumber, address, imagePart, accesstoken)

                Log.e(TAG, "EditProfile::::::::::result::$result")
                if (result!!.status.equals("true")) {
                    Log.e(TAG, "EditProfile:::::::::::result$result")
                    Log.e(TAG, "EditProfile::::::::::status${result.status}")
                    Log.e(TAG, "EditProfile::::::::::message${result.message}")
                    Toast.makeText(this@ProfileActivity, result.message, Toast.LENGTH_SHORT).show()
                    AlertDialogHelper.dismissAlertDialog()
                } else if (result.status.equals("False", ignoreCase = false)) {

                    Log.e(TAG, "EditProfile::::::::false")
                    Toast.makeText(this@ProfileActivity, result.message, Toast.LENGTH_SHORT).show()
                    AlertDialogHelper.dismissAlertDialog()
                } else if (result.status.equals("error")) {

                    Log.e(TAG, "EditProfile::::::::error")


                    AlertDialogHelper.dismissAlertDialog()
                    AlertDialogHelper.showCustomAlertDialog(
                        this@ProfileActivity,
                        "Your account has used on another mobile, So we can't able to continue!",
                        this@ProfileActivity,
                        "","Logout"
                    )

                }
            } catch (e: HttpException) {
                // Handle HTTP exceptions
                val errorBody = e.response()?.errorBody()?.string()
                Log.e(TAG, "HTTP Exception::::::::::$errorBody")
                // Handle error based on errorBody
            } catch (e: Throwable) {
                // Handle other exceptions
                Log.e(TAG, "Throwable::::::::::::::${e.message}")
                // Handle error
            }
        }
    }


    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }

    override fun iscontinue(choose: Boolean) {

        Log.e(TAG, "iscontinue:::::::$choose")
        ClearData.clearSessionAndNavigateToLogin(context, Constants.LoggedOut)

    }
}