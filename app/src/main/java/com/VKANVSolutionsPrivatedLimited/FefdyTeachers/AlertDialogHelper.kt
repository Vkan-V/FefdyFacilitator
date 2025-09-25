package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat.startActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.airbnb.lottie.LottieAnimationView
import java.util.stream.LongStream


object AlertDialogHelper {


    fun showCustomAlertDialog(context: Context, content: String, clicklisterner: ClickListener, from: String, btn: String) {
        val dialogView =
            LayoutInflater.from(context).inflate(R.layout.custom_alert_dialog_layout, null)
        val builder = AlertDialog.Builder(context, R.style.ai_listernerDialogTheme)
        builder.setView(dialogView)
        builder.setCancelable(false)
        val alertDialog = builder.create()
        alertDialog.show()
        val textview = dialogView.findViewById<TextView>(R.id.textview)
        textview.text = content


        val btncontinue = dialogView.findViewById<TextView>(R.id.btncontinue)
        val btncancel = dialogView.findViewById<TextView>(R.id.btncancel)
        val planexpiredImage = dialogView.findViewById<ImageView>(R.id.planexpiredimage)

        if (from.equals("login")) {
            btncancel.visibility = View.VISIBLE
        } else {
            btncontinue.text = btn ?: "Continue"
            btncancel.visibility = View.GONE
        }

        if (from.equals("purchase")){
            planexpiredImage.visibility = View.VISIBLE
        }
        btncancel.setOnClickListener {
            alertDialog.dismiss() // Dismiss the dialog when the close button is clicked
        }
        btncontinue.setOnClickListener {
            clicklisterner.iscontinue(true)
            alertDialog.dismiss()
        }


    }


    fun interface ClickListener {
        fun iscontinue(choose: Boolean)
    }


    private var alertDialog: AlertDialog? = null
    private lateinit var lottie: LottieAnimationView


    fun showAlertDialog(context: Context) {
        dismissAlertDialog()
        val dialogView = LayoutInflater.from(context).inflate(R.layout.progressbar_dialog, null)
        val builder = AlertDialog.Builder(context, R.style.CustomDialogTheme)
        builder.setCancelable(false)
        builder.setView(dialogView)
        alertDialog = builder.create()
        alertDialog?.show()

        lottie = dialogView.findViewById(R.id.lottie_animation)
        lottie.post {
            lottie.playAnimation()
        }
    }

    fun dismissAlertDialog() {
        if (::lottie.isInitialized) {
            lottie.pauseAnimation()
        }
        alertDialog?.dismiss()
        alertDialog = null
    }








}