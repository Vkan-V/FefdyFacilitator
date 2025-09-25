package com.VKANVSolutionsPrivatedLimited.FefdyTeachers




import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.view.GestureDetector
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.Toast
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.BottomSheetDialogBinding




class TopSheetDialog(context: Context) : Dialog(context) {


    private lateinit var gestureDetector: GestureDetector
    private lateinit var activitybinding: BottomSheetDialogBinding



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activitybinding = BottomSheetDialogBinding.inflate(layoutInflater)
        setContentView(activitybinding.root)


        // Initialize the GestureDetector
        gestureDetector = GestureDetector(context, GestureListener())


        // Set touch listener to the dialog's root view
        val rootView = findViewById<FrameLayout>(android.R.id.content)
        rootView?.setOnTouchListener { _, event -> gestureDetector.onTouchEvent(event) }




        // Existing click listeners with restriction check
        setOnClickWithAccessCheck(activitybinding.tamil) {
            openYouTube(Uri.parse("https://www.youtube.com/@FefdyTamil"))
        }
        setOnClickWithAccessCheck(activitybinding.hindi) {
            openYouTube(Uri.parse("https://www.youtube.com/@FEFDYHindi"))
        }
        setOnClickWithAccessCheck(activitybinding.telugu) {
            openYouTube(Uri.parse("https://www.youtube.com/@FEFDYTelugu"))
        }
        setOnClickWithAccessCheck(activitybinding.prime) {
            openYouTube(Uri.parse("https://www.youtube.com/@FefdyPrime_Channel"))
        }
        setOnClickWithAccessCheck(activitybinding.rythmes) {
            openYouTube(Uri.parse("https://www.youtube.com/@fefdy"))
        }


        setOnClickWithAccessCheck(activitybinding.fblay) {
            openApp("", "https://www.facebook.com/fefdy.edtech")
        }
        setOnClickWithAccessCheck(activitybinding.instalay) {
            openApp("", "https://www.instagram.com/fefdy_edtech")
        }
        setOnClickWithAccessCheck(activitybinding.whatsapplay) {
            openApp("", "https://whatsapp.com/channel/0029Va5WPgxF1YlZEMYvRS0Z")
        }

        setOnClickWithAccessCheck(activitybinding.linkedlay) {
            openApp("", "https://www.linkedin.com/products/vkan-v-solutions-pvt-ltd-fefdy/")
        }
        setOnClickWithAccessCheck(activitybinding.snaplay) {
            openApp("", "https://www.snapchat.com/add/fefdy_2022?sender_web_id=1134ee3a-3b91-4ab6-80d6-88ad6b314803&device_type=desktop&is_copy_url=true")
        }
        setOnClickWithAccessCheck(activitybinding.utubelay) {
            openApp("", "https://music.youtube.com/playlist?list=OLAK5uy_nvyPC4KCsCtpLEXnIeT-sEmV9ggLAQha0&feature=shared")
        }
        setOnClickWithAccessCheck(activitybinding.twitterlay) {
            openApp("", "https://twitter.com/Fefdy_edtech")
        }
        setOnClickWithAccessCheck(activitybinding.pinterestlay) {
            openApp("", "https://pin.it/5W2dgBQ")
        }

        setOnClickWithAccessCheck(activitybinding.threadlay) {
            openApp("", "https://www.threads.net/@fefdy_edtech")
        }
        setOnClickWithAccessCheck(activitybinding.spotifylay) {
            openApp("", "https://open.spotify.com/artist/63e4ycbdF2JUvjVP8Yp6JZ?si=njJds6l9STiE-ZgSVk7_3Q")
        }
        setOnClickWithAccessCheck(activitybinding.phnumber) {
            redirectToDialpad()
        }


        setOnClickWithAccessCheck(activitybinding.game1) {
            openApp(
                "com.VKANVSolutionsPrivatedLimited.FefdyPrekg",
                "https://play.google.com/store/apps/details?id=com.VKANVSolutionsPrivatedLimited.FefdyPrekg"
            )
        }
        setOnClickWithAccessCheck(activitybinding.game2) {
            openApp(
                "com.VKANVSolutionsPrivatedLimited.KidsGameToddlers46",
                "https://play.google.com/store/apps/details?id=com.VKANVSolutionsPrivatedLimited.KidsGameToddlers46"
            )
        }
        setOnClickWithAccessCheck(activitybinding.game3) {
            openApp(
                "com.VKANVSolutionsPrivatedLimited.FefdyLKG",
                "https://play.google.com/store/apps/details?id=com.VKANVSolutionsPrivatedLimited.FefdyLKG"
            )
        }
        setOnClickWithAccessCheck(activitybinding.website) {
            openApp(
                "", "https://fefdy.com"
            )
        }



        // Set dialog window attributes for sliding from the top
        window?.apply {
            setLayout(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setGravity(Gravity.TOP)
            attributes.windowAnimations =
                R.style.TopSheetAnimation // Define this style in styles.xml
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT)) // Make the window background transparent
        }
    }


    private fun setOnClickWithAccessCheck(view: View, action: () -> Unit) {
        view.setOnClickListener {
            action()
        }
    }



    private inner class GestureListener : GestureDetector.SimpleOnGestureListener() {
        private val SWIPE_THRESHOLD = 100
        private val SWIPE_VELOCITY_THRESHOLD = 100


        override fun onFling(
            e1: MotionEvent?,
            e2: MotionEvent,
            velocityX: Float,
            velocityY: Float
        ): Boolean {
            if (e1 == null || e2 == null) return false
            val diffY = e2.y - e1.y
            val diffX = e2.x - e1.x
            if (Math.abs(diffY) > Math.abs(diffX) && Math.abs(diffY) > SWIPE_THRESHOLD && Math.abs(
                    velocityY
                ) > SWIPE_VELOCITY_THRESHOLD
            ) {
                if (diffY < 0) {
                    // Swipe up
                    dismiss()
                    return true
                }
            }
            return false
        }
    }




    private fun openYouTube(uri: Uri) {
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage("com.google.android.youtube")
        }
        context.startActivity(intent)
        dismiss()
    }




    private fun openApp(packageName: String, url: String) {
        var intent: Intent
        try {
            // Check if the app is installed
            context.packageManager.getApplicationInfo(packageName, 0)
            // App is installed, launch it
            intent = context.packageManager.getLaunchIntentForPackage(packageName)
                ?: throw ActivityNotFoundException()
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            dismiss()
        } catch (e: PackageManager.NameNotFoundException) {
            // App is not installed, open the URL in a browser
            intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
            dismiss()
        } catch (e: Exception) {
            Toast.makeText(context, "App not found", Toast.LENGTH_SHORT).show()
        }
    }


    fun redirectToDialpad() {
        val intent = Intent(Intent.ACTION_DIAL)
        intent.data = Uri.parse("tel:${8939890347}")
        context.startActivity(intent)
        dismiss()
    }


}




