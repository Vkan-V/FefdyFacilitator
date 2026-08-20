package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivityNotificationDetailBinding
import com.google.android.material.tabs.TabLayout

/**
 * Notification detail screen (matches the "Notification Details" screenshot):
 * notification card + Seen/Not Seen tabs with student name lists.
 *
 * Launched from NotificationHistoryActivity with EXTRA_NOTIFICATION_ID.
 */
class NotificationDetailActivity : BaseActivity(), AlertDialogHelper.ClickListener {

    lateinit var binding: ActivityNotificationDetailBinding
    private lateinit var viewModel: MainViewModel
    private val TAG = "NotificationDetailActivity"

    private var viewedStudents: List<String> = emptyList()
    private var unviewedStudents: List<String> = emptyList()
    private lateinit var studentAdapter: StudentStatusAdapter
    private var notificationId: Int = -1

    companion object {
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityNotificationDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyInsetsToAppBar(binding.appBarLayout)

        viewModel = createViewModel()

        binding.backicon.setOnClickListener {
            onBackPressed()
        }

        notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1)
        if (notificationId == -1) {
            Toast.makeText(this, "Missing notification id", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.swipeRefreshLayout.setColorSchemeResources(R.color.toolbar)
        binding.swipeRefreshLayout.setOnRefreshListener {
            loadDetail(notificationId)
        }

        studentAdapter = StudentStatusAdapter(emptyList())
        binding.studentListRecyclerView.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        binding.studentListRecyclerView.adapter = studentAdapter

        binding.statusTabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                val list = if (tab.position == 0) viewedStudents else unviewedStudents
                studentAdapter.updateList(list)
            }
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        loadDetail(notificationId)
    }

    private fun loadDetail(notificationId: Int) {
        if (!isNetworkAvailable()) {
            Toast.makeText(this, "Enable mobile network", Toast.LENGTH_SHORT).show()
            binding.swipeRefreshLayout.isRefreshing = false
            return
        }

        // Don't stack the AlertDialogHelper spinner on top of the swipe
        // indicator - only show it for the initial load.
        if (!binding.swipeRefreshLayout.isRefreshing) {
            AlertDialogHelper.showAlertDialog(this)
        }

        viewModel.getStudentList(GetSet.getAccessToken(), notificationId, "student")
            .observe(this, Observer { response ->
                AlertDialogHelper.dismissAlertDialog()
                binding.swipeRefreshLayout.isRefreshing = false

                if (response == null) {
                    Toast.makeText(this, "No response from server", Toast.LENGTH_SHORT).show()
                    return@Observer
                }

                Log.e(TAG, "loadDetail::::::::$response")

                when (response.status) {
                    "error" -> {
                        AlertDialogHelper.showCustomAlertDialog(
                            this@NotificationDetailActivity,
                            "Your account has used on another mobile, So we can't able to continue!",
                            this@NotificationDetailActivity,
                            "", "Logout"
                        )
                    }
                    "false" -> {
                        Toast.makeText(this, "False data", Toast.LENGTH_SHORT).show()
                    }
                    else -> bindDetail(response)
                }
            })
    }

    private fun bindDetail(response: StudentListResponse) {
        with(binding) {
            sendingTypeChip.visibility = if (response.sending_type.isNullOrEmpty()) View.GONE else View.VISIBLE
            sendingTypeChip.text = response.sending_type ?: ""
            titleTVDetail.text = response.title ?: ""
            messageTVDetail.text = response.message ?: ""
            standardTVDetail.text = response.standard ?: ""
            sectionTVDetail.text = "SECTION ${response.section ?: ""}"
            dateTVDetail.text = response.sent_date ?: ""
            timeTVDetail.text = response.sent_time ?: ""
        }

        viewedStudents = response.viewed_students ?: emptyList()
        unviewedStudents = response.unviewed_students ?: emptyList()

        val viewedCount = response.viewed_count ?: viewedStudents.size
        val unviewedCount = response.unviewed_count ?: unviewedStudents.size

        binding.statusTabLayout.removeAllTabs()
        binding.statusTabLayout.addTab(binding.statusTabLayout.newTab().setText("Seen($viewedCount)"))
        binding.statusTabLayout.addTab(binding.statusTabLayout.newTab().setText("Not Seen($unviewedCount)"))

        // Default to the first tab's list (Seen).
        studentAdapter.updateList(viewedStudents)
    }

    override fun onBackPressed() {
        super.onBackPressed()
    }

    override fun iscontinue(choose: Boolean) {
        ClearData.clearSessionAndNavigateToLogin(this, Constants.LoggedOut)
    }
}