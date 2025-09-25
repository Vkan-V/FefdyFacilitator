package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.MarkAsReadRequest
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.MessageItem
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivityStudentChatBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class StudentChatActivity : BaseActivity(), AlertDialogHelper.ClickListener {

    lateinit var activityStudentChatBinding: ActivityStudentChatBinding
    private var apiRepository = ApiRepository()
    private lateinit var parentChatAdapter: StudentChatAdapter
    var studentId: String = ""
    val TAG = "StudentChatActivity"

    private lateinit var viewModel: MainViewModel


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityStudentChatBinding = ActivityStudentChatBinding.inflate(layoutInflater)
        setContentView(activityStudentChatBinding.root)
        apiRepository = ApiRepository()

        viewModel = createViewModel()

        WindowCompat.setDecorFitsSystemWindows(window, false)
        applyInsetsToAppBar(activityStudentChatBinding.appBarLayout)

        ViewCompat.setOnApplyWindowInsetsListener(activityStudentChatBinding.parentlay) { view, insets ->
            val imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime())
            val navBarInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            // Push up your message bar when keyboard shows
            view.setPadding(
                0,
                0,
                0,
                maxOf(imeInsets.bottom, navBarInsets.bottom)
            )

            insets
        }

        studentId = intent.getStringExtra("studentid").toString()
        val studentName = intent.getStringExtra("studentname").toString()

        activityStudentChatBinding.titleTV.setText(studentName)


        Log.e("TAG", "onCreate:::::1212:::$studentId")
        Log.e("TAG", "onCreate:::::1212:::$studentName")
        Log.e("TAG", "onCreate:::::access:::${GetSet.getAccessToken()}")

        activityStudentChatBinding.recyclerView.addOnScrollListener(object :
            RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val layoutManager = recyclerView.layoutManager as LinearLayoutManager

                // Check if the user has scrolled to the top
                if (layoutManager.findFirstVisibleItemPosition() == 0) {
//                    loadMoreChats() // Fetch older messages
                }

                // Calculate how many items fit on one screen
                val recyclerViewHeight = recyclerView.measuredHeight
                val firstVisibleItemView = layoutManager.findViewByPosition(0)
                val itemHeight = firstVisibleItemView?.measuredHeight ?: 0

                if (itemHeight > 0) {
                    val itemsPerScreen = recyclerViewHeight / itemHeight
                    Log.e(TAG, "onScrolled::::$itemsPerScreen")
                }
            }
        })


        val layoutManager = LinearLayoutManager(this).apply {
            orientation = LinearLayoutManager.VERTICAL
            stackFromEnd = true
        }

        parentChatAdapter = StudentChatAdapter()
        activityStudentChatBinding.recyclerView.layoutManager = layoutManager
        activityStudentChatBinding.recyclerView.adapter = parentChatAdapter

        activityStudentChatBinding.backicon.setOnClickListener {
            finish()
        }


        if (!GetSet.getAccessToken().isNullOrEmpty() && !studentId.isNullOrEmpty()) {
            Log.e("TAG", "onCreate::::::::::!111")
            getChatsApi(studentId)
        }


        Log.e("TAG", "onCreate::::::11" + getCurrentFormattedDateTime())


        activityStudentChatBinding.sendBtn.setOnClickListener {
            val message = activityStudentChatBinding.edittext.text.toString()

            if (!message.isNullOrEmpty()) {
                sendMessageApi(message, studentId)
                activityStudentChatBinding.edittext.setText("")
            } else {
                Toast.makeText(this, "Enter message", Toast.LENGTH_SHORT).show()
            }

        }

    }


    fun getChatsApi(studentId: String) {

        Log.e("TAG", "getChatsApi::::::$studentId")

        try {

            AlertDialogHelper.showAlertDialog(this)
            if (!GetSet.getAccessToken().isNullOrEmpty()) {
                viewModel.getChats(GetSet.getAccessToken(), studentId)
                    .observe(this, Observer { response ->

                        Log.e(TAG, "onCreate::::::::MainActivityResponse::Initial::$response")

                        if (response != null) {
                            Log.e(TAG, "onCreate::::::::MainActivityResponse::nullcheck::$response")

                            when (response.status) {
                                "error" -> {
                                    AlertDialogHelper.dismissAlertDialog()
                                    AlertDialogHelper.showCustomAlertDialog(
                                        this@StudentChatActivity,
                                        "Your account has been used on another mobile, so we can't continue!",
                                        this@StudentChatActivity,
                                        "", "Logout"
                                    )
                                }
                                "false" -> {
                                    AlertDialogHelper.dismissAlertDialog()
                                }

                                else -> {
                                    AlertDialogHelper.dismissAlertDialog()

                                    // Assuming modelClass.messagelist contains the list of messages
                                    // Pass the result to the adapter

                                    Log.e(TAG, "getChatsApi::::count::"+ response.messagelist.size )

                                    parentChatAdapter.updateMessages(response.messagelist)
                                    activityStudentChatBinding.recyclerView.scrollToPosition(response.messagelist.size - 1)

                                    val messageIds: MutableList<String> = response.messagelist
                                        .filter { it.readStatus == "0" }
                                        .map { it.messageId }
                                        .toMutableList()

                                    Log.e(TAG, "getChatsApi:::::Ids::::$messageIds")
                                    Log.e(TAG, "getChatsApi:::::Ids::::${messageIds.size}")

                                    if (!messageIds.isNullOrEmpty()) {
                                        Log.e(TAG, "getChatsApi::::111111" )
                                        val markAsReadRequest = MarkAsReadRequest(GetSet.getAccessToken(), messageIds)
                                        markAsReadApi(markAsReadRequest)
                                    }
                                }
                            }
                        } else {
                            AlertDialogHelper.dismissAlertDialog()
                            Toast.makeText(this, "No response from server", Toast.LENGTH_SHORT)
                                .show()
                        }
                    })
            } else {
                Log.e(TAG, "adminApiCall::::::::::getset null or empty")
                AlertDialogHelper.dismissAlertDialog()
                Toast.makeText(this, "User ID or Access Token is missing", Toast.LENGTH_SHORT)
                    .show()
            }

        } catch (e: NullPointerException) {

            Log.e(TAG, "adminApiCall:::NullPointerException occurred", e)
            AlertDialogHelper.dismissAlertDialog()
            Toast.makeText(
                this,
                "Unexpected error occurred...Please try again.",
                Toast.LENGTH_SHORT
            ).show()

        } catch (e: NoSuchElementException) {
            // Handle NoSuchElementException
            Log.e(TAG, "adminApiCall:::NoSuchElementException occurred", e)
            AlertDialogHelper.dismissAlertDialog()
            Toast.makeText(
                this,
                "Required element not found. Please try again.",
                Toast.LENGTH_SHORT
            ).show()

        } catch (e: IOException) {
            // Handle network-related issues (e.g., no internet connection)
            Log.e(TAG, "adminApiCall:::IOException occurred", e)
            AlertDialogHelper.dismissAlertDialog()
            Toast.makeText(
                this,
                "Network error..Please check your internet connection.",
                Toast.LENGTH_SHORT
            ).show()

        } catch (e: Exception) {
            // Handle any other unexpected exceptions
            Log.e(TAG, "adminApiCall: Exception occurred", e)
            AlertDialogHelper.dismissAlertDialog()
            Toast.makeText(this, "An error occurred. Please try again.", Toast.LENGTH_SHORT).show()
        }
    }


    fun markAsReadApi(markAsReadRequest: MarkAsReadRequest) {

        Log.e("TAG", "markAsReadApi::::::$studentId")

        try {

            AlertDialogHelper.showAlertDialog(this)
            if (!GetSet.getAccessToken().isNullOrEmpty()) {
                viewModel.markAsRead(markAsReadRequest).observe(this, Observer { response ->

                    Log.e(TAG, "onCreate::::::::MainActivityResponse::Initial::$response")

                    if (response != null) {
                        Log.e(TAG, "onCreate::::::::MainActivityResponse::nullcheck::$response")

                        when (response.get("status")) {
                            "error" -> {
                                AlertDialogHelper.dismissAlertDialog()
                                AlertDialogHelper.showCustomAlertDialog(
                                    this@StudentChatActivity,
                                    "Your account has been used on another mobile, so we can't continue!",
                                    this@StudentChatActivity,
                                    "", "Logout"
                                )
                            }

                            "false" -> {
                                AlertDialogHelper.dismissAlertDialog()
                            }

                            else -> {
                                AlertDialogHelper.dismissAlertDialog()
                            }
                        }
                    } else {
                        AlertDialogHelper.dismissAlertDialog()
                        Toast.makeText(this, "No response from server", Toast.LENGTH_SHORT).show()
                    }
                })
            } else {
                Log.e(TAG, "adminApiCall::::::::::getset null or empty")
                AlertDialogHelper.dismissAlertDialog()
                Toast.makeText(this, "User ID or Access Token is missing", Toast.LENGTH_SHORT)
                    .show()
            }

        } catch (e: NullPointerException) {

            Log.e(TAG, "adminApiCall:::NullPointerException occurred", e)
            AlertDialogHelper.dismissAlertDialog()
            Toast.makeText(
                this,
                "Unexpected error occurred...Please try again.",
                Toast.LENGTH_SHORT
            ).show()

        } catch (e: NoSuchElementException) {
            // Handle NoSuchElementException
            Log.e(TAG, "adminApiCall:::NoSuchElementException occurred", e)
            AlertDialogHelper.dismissAlertDialog()
            Toast.makeText(
                this,
                "Required element not found. Please try again.",
                Toast.LENGTH_SHORT
            ).show()

        } catch (e: IOException) {
            // Handle network-related issues (e.g., no internet connection)
            Log.e(TAG, "adminApiCall:::IOException occurred", e)
            AlertDialogHelper.dismissAlertDialog()
            Toast.makeText(
                this,
                "Network error..Please check your internet connection.",
                Toast.LENGTH_SHORT
            ).show()

        } catch (e: Exception) {
            // Handle any other unexpected exceptions
            Log.e(TAG, "adminApiCall: Exception occurred", e)
            AlertDialogHelper.dismissAlertDialog()
            Toast.makeText(this, "An error occurred. Please try again.", Toast.LENGTH_SHORT).show()
        }
    }


    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        // Handle the intent data
        intent?.let {
            val userId = it.getStringExtra("studentid") // Extract user ID or other required data
            if (userId != null) {

                Log.e(TAG, "onNewIntent:::::111111$userId")
                // Trigger API call to fetch updated chat data
                getChatsApi(userId)
            }
        }
    }


    fun sendMessageApi(message: String, studentId: String) {

        try {

            if (!GetSet.getAccessToken().isNullOrEmpty()) {
                viewModel.sendChat(GetSet.getAccessToken(), studentId, message)
                    .observe(this, Observer { response ->

                        Log.e(TAG, "onCreate::::::::MainActivityResponse::Initial::$response")

                        if (response != null) {
                            Log.e(TAG, "onCreate::::::::MainActivityResponse::nullcheck::$response")

                            when (response.status) {
                                "error" -> {
                                    AlertDialogHelper.showCustomAlertDialog(
                                        this@StudentChatActivity,
                                        "Your account has been used on another mobile, so we can't continue!",
                                        this@StudentChatActivity,
                                        "", "Logout"
                                    )
                                }

                                "false" -> {

                                }

                                else -> {

                                    // Assuming modelClass.messagelist contains the list of messages
                                    // Pass the result to the adapter
                                    parentChatAdapter.updateMessages(response.messagelist)

                                    // Scroll to the last message
                                    activityStudentChatBinding.recyclerView.scrollToPosition(
                                        response.messagelist.size - 1
                                    )


                                }
                            }
                        } else {
                            Toast.makeText(
                                this@StudentChatActivity,
                                "No response from server",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    })
            } else {
                Log.e(TAG, "adminApiCall::::::::::getset null or empty")
                Toast.makeText(
                    this@StudentChatActivity,
                    "User ID or Access Token is missing",
                    Toast.LENGTH_SHORT
                ).show()
            }

        } catch (e: NullPointerException) {

            Log.e(TAG, "adminApiCall: NullPointerException occurred", e)
            Toast.makeText(
                this@StudentChatActivity,
                "Unexpected error occurred. Please try again.",
                Toast.LENGTH_SHORT
            ).show()

        } catch (e: NoSuchElementException) {
            // Handle NoSuchElementException
            Log.e(TAG, "adminApiCall: NoSuchElementException occurred", e)
            Toast.makeText(
                this@StudentChatActivity,
                "Required element not found. Please try again.",
                Toast.LENGTH_SHORT
            ).show()

        } catch (e: IOException) {
            // Handle network-related issues (e.g., no internet connection)
            Log.e(TAG, "adminApiCall: IOException occurred", e)
            Toast.makeText(
                this@StudentChatActivity,
                "Network error. Please check your internet connection.",
                Toast.LENGTH_SHORT
            ).show()

        } catch (e: Exception) {
            // Handle any other unexpected exceptions
            Log.e(TAG, "adminApiCall: Exception occurred", e)
            Toast.makeText(
                this@StudentChatActivity,
                "An error occurred. Please try again.",
                Toast.LENGTH_SHORT
            ).show()
        }

    }

    fun getCurrentFormattedDateTime(): String {
        val dateFormat = SimpleDateFormat("hh:mm a dd-MM-yy", Locale.getDefault())
        val currentDateTime = Calendar.getInstance().time
        return dateFormat.format(currentDateTime)
    }


    override fun iscontinue(choose: Boolean) {
        ClearData.clearSessionAndNavigateToLogin(this, "Logged out successfully!")
    }


}