package com.VKANVSolutionsPrivatedLimited.FefdyTeachers


import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.PopupMenu
import android.widget.Toast
import androidx.core.content.IntentCompat
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.ClassTeacher
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ActivityNotificationHistoryBinding
import java.util.Calendar

/**
 * Notification history list screen (matches the "Notification" screenshot):
 * month dropdown filter + list of notification cards. Tapping a card opens
 * NotificationDetailActivity with the notification_id.
 *
 * The "Add new Notification" entry point (NotificationDialogFragment, built
 * separately) should live wherever you decide to trigger it from - e.g. an
 * FAB or toolbar action on this screen.
 */
class NotificationHistoryActivity : BaseActivity(), AlertDialogHelper.ClickListener {

    lateinit var binding: ActivityNotificationHistoryBinding
    private lateinit var viewModel: MainViewModel
    private val TAG = "NotificationHistoryActivity"
    private var isFirstResume = true

    private var classTeacherList: ArrayList<ClassTeacher> = arrayListOf()

    private val monthNames = arrayOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    private var selectedMonthId = Calendar.getInstance().get(Calendar.MONTH) + 1 // Jan = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityNotificationHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyInsetsToAppBar(binding.appBarLayout)

        viewModel = createViewModel()

        binding.backicon.setOnClickListener {
            onBackPressed()
        }

        binding.monthTV.text = monthNames[selectedMonthId - 1]

        binding.monthDropdown.setOnClickListener {
            showMonthPicker()
        }

        // in onCreate, right after binding is set:
        classTeacherList = IntentCompat.getParcelableArrayListExtra(
            intent, "classteacherlist", ClassTeacher::class.java
        ) ?: arrayListOf()

        binding.newNotifyLay.setOnClickListener {
            val intent = Intent(this, StudentNotificationRequestActivity::class.java)
            intent.putParcelableArrayListExtra("classteacherlist", classTeacherList)
            startActivity(intent)
        }


        binding.swipeRefreshLayout.setColorSchemeResources(R.color.toolbar)
        binding.swipeRefreshLayout.setOnRefreshListener {
            loadHistory(selectedMonthId)
        }

        loadHistory(selectedMonthId)
    }

    private fun showMonthPicker() {
        val popup = PopupMenu(this, binding.monthDropdown)
        monthNames.forEachIndexed { index, name ->
            popup.menu.add(0, index, index, name)
        }
        popup.setOnMenuItemClickListener { menuItem ->
            selectedMonthId = menuItem.itemId + 1
            binding.monthTV.text = monthNames[selectedMonthId - 1]
            loadHistory(selectedMonthId)
            true
        }
        popup.show()
    }

    private fun loadHistory(monthId: Int) {
        if (!isNetworkAvailable()) {
            Toast.makeText(this, "Enable mobile network", Toast.LENGTH_SHORT).show()
            binding.swipeRefreshLayout.isRefreshing = false
            return
        }

        // Don't stack the AlertDialogHelper spinner on top of the swipe
        // indicator - only show it for the initial load / month change.
        if (!binding.swipeRefreshLayout.isRefreshing) {
            AlertDialogHelper.showAlertDialog(this)
        }

        viewModel.notificationHistoryList(GetSet.getAccessToken(), monthId)
            .observe(this, Observer { response ->
                AlertDialogHelper.dismissAlertDialog()
                binding.swipeRefreshLayout.isRefreshing = false

                if (response == null) {
                    Toast.makeText(this, "No response from server", Toast.LENGTH_SHORT).show()
                    return@Observer
                }

                Log.e(TAG, "loadHistory::::::::$response")

                when (response.status) {
                    "error" -> {
                        AlertDialogHelper.showCustomAlertDialog(
                            this@NotificationHistoryActivity,
                            "Your account has used on another mobile, So we can't able to continue!",
                            this@NotificationHistoryActivity,
                            "", "Logout"
                        )
                    }
                    "false" -> {
                        Toast.makeText(this, "False data", Toast.LENGTH_SHORT).show()
                    }
                    else -> {
                        val list = response.notification_list
                        if (list.isNullOrEmpty()) {
                            binding.emptyStateTV.visibility = View.VISIBLE
                            binding.historyRecyclerView.visibility = View.GONE
                        } else {
                            binding.emptyStateTV.visibility = View.GONE
                            binding.historyRecyclerView.visibility = View.VISIBLE
                            binding.historyRecyclerView.layoutManager =
                                LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
                            binding.historyRecyclerView.adapter =
                                NotificationHistoryAdapter(
                                    items = list,
                                    onItemClick = { item ->
                                        val intent = Intent(this, NotificationDetailActivity::class.java)
                                        intent.putExtra(NotificationDetailActivity.EXTRA_NOTIFICATION_ID, item.notification_id)
                                        startActivity(intent)
                                    },
                                    onAttachmentClick = { fileUrls ->
                                        AttachmentPreviewDialog(this, fileUrls).show()
                                    }
                                )
                        }
                    }
                }
            })
    }

    override fun onBackPressed() {
        super.onBackPressed()
    }

    override fun onResume() {
        super.onResume()
        if (isFirstResume) {
            isFirstResume = false
        } else {
            loadHistory(selectedMonthId)
        }
    }

    override fun iscontinue(choose: Boolean) {
        ClearData.clearSessionAndNavigateToLogin(this, Constants.LoggedOut)
    }
}