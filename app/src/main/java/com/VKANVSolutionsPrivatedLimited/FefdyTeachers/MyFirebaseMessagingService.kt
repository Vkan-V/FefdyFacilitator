package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.google.gson.Gson
import java.util.Random

class MyFirebaseMessagingService : FirebaseMessagingService() {


    val TAG = "MyFirebaseMsgService"
    val CHANNEL_ID = "my_channel_01"

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM Token", token)
        Log.e("TAG", "onNewToken:::::::::::::::::fromfirebaseClasstoken:$token")

        PrefUtils.save("devicetoken",token)

     /*   val sharedPreferencesHelper = SharedPreferencesHelper(
            applicationContext
        )
        sharedPreferencesHelper.saveDeviceToken(token)*/
    }


    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        Log.e(TAG, "onMessageReceived::::::::1111111111$remoteMessage")
        Log.e(TAG, "onMessageReceived::::::::22222${Gson().toJson(remoteMessage)}")
        Log.e(TAG, "onMessageReceived::::::data"+ remoteMessage.data )

        if (remoteMessage.data.isNotEmpty()) {
            // Extract custom data from the message
            val value1 = remoteMessage.data["body"]
            val type = remoteMessage.data["type"]
            val title = remoteMessage.data["title"]
            val studentId = remoteMessage.data["studentid"]
            val studentName = remoteMessage.data["studentname"]

            val messageDataOpenState = remoteMessage.notification?.body
            val titleDataopenState = remoteMessage.notification?.title

            Log.e(TAG, "onMessageReceived:::::::notiifcation data"+ messageDataOpenState.toString() )
            Log.e(TAG, "onMessageReceived:::::::notiifcation data"+ titleDataopenState.toString() )
            Log.e(TAG, "onMessageReceived:::::::studentId::$studentId")
            Log.e(TAG, "onMessageReceived:::::::value1::$value1")
            Log.e(TAG, "onMessageReceived:::::::type::$type")
            Log.e(TAG, "onMessageReceived:::::::title::$title")
            Log.e(TAG, "onMessageReceived:::::::stuName::$studentName")

            if (type.equals("leave") || type.equals("chat")){
                Log.e(TAG, "onMessageReceived::::leaveandChat" )
                buildNotification(messageDataOpenState, titleDataopenState , type,studentId,studentName)
            } else if (type.equals("work")){
                Log.e(TAG, "onMessageReceived::::work" )
                buildNotificationFortask(messageDataOpenState,titleDataopenState, type)
            } else if (type.equals("admin")){
                buildNotification(messageDataOpenState, titleDataopenState , type,"","")
            }


            Log.e(TAG, "onMessageReceived::::::::::value 1"+ value1 )
            Log.e(TAG, "onMessageReceived::::::::::value 2"+ type )
            Log.e(TAG, "onMessageReceived::::::::::value 3"+ title )
            Log.e(TAG, "Data payload:::::33333" + remoteMessage.data)

            if (value1 != null && title != null) {
                Log.e(TAG, "onMessageReceived:::::::::::::::value 1111 if" )
            }
        }
        if (remoteMessage.notification != null) {
            Log.e(TAG, "Notification body::::::444444" + remoteMessage.notification!!.body)
            val messageDataOpenState =remoteMessage.notification!!.body
            val titleDataopenState = remoteMessage.notification!!.title
            Log.e(TAG, "onMessageReceived:::::::::::: second notification$messageDataOpenState")
            Log.e(TAG, "onMessageReceived::::::::::::second notification$titleDataopenState")

        }
    }

    private fun buildNotification(message: String?, title: String?, type :String?, studentId :String? , studentName :String?) {
        Log.e(TAG, "buildNotification::::::::::entry")
        val CHANNEL_ID = "my_channel_01" // The id of the channel.
        val `when` = System.currentTimeMillis()
        val name: CharSequence = "my channel" // The user-visible name of the channel.
        var importance = 0
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            importance = NotificationManager.IMPORTANCE_HIGH
        }
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager


      /*  val notificationIntent = Intent(this, NotificationActivity::class.java)*/

        // Determine the target activity based on the type
        val notificationIntent = when (type) {
            "leave" -> Intent(this, NotificationActivity::class.java)
            "chat" -> Intent(this, StudentChatActivity::class.java)
            else -> Intent(this, MainActivity::class.java)
        }
        notificationIntent.putExtra("myfirebase",type)
        notificationIntent.putExtra("studentid", studentId)
        notificationIntent.putExtra("studentname", studentName)
        val uniqueInt = (System.currentTimeMillis() and 0xfffffff).toInt()

        // Set intent so it does not start a new activity
        notificationIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP


        // Create a PendingIntent with FLAG_IMMUTABLE flag
        val intent = PendingIntent.getActivity(
            this,
            0,
            notificationIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )


        val mBuilder = NotificationCompat.Builder(this, CHANNEL_ID)
        val bitmap = BitmapFactory.decodeResource(applicationContext.resources, R.drawable.teacher_icon)
        val random = Random()
        val m = random.nextInt(9999 - 1000) + 1000


        val notification: Notification

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mChannel = NotificationChannel(CHANNEL_ID, name, importance)
            notification = mBuilder.setContentIntent(intent)
                .setStyle(NotificationCompat.BigTextStyle().bigText("message"))
                .setLargeIcon(bitmap)
                .setSmallIcon(R.drawable.teacher_icon)
                .setContentTitle(title)
                .setContentText(message)
                .setWhen(`when`)
                .setChannelId(CHANNEL_ID)
                .build()


            notificationManager.createNotificationChannel(mChannel)
        } else {
            notification = mBuilder.setLargeIcon(bitmap)
                .setSmallIcon(R.drawable.teacher_icon)
                .setContentTitle(title)
                .setStyle(NotificationCompat.BigTextStyle().bigText("message"))
                .setWhen(`when`)
                .setContentText(message)
                .setContentIntent(intent)
                .build()
        }

        notification.flags = notification.flags or android.app.Notification.FLAG_AUTO_CANCEL
        // Play default notification sound

        notification.defaults = notification.defaults or  android.app.Notification.DEFAULT_SOUND
        // Vibrate if vibrate is enabled

        notification.defaults = notification.defaults or  android.app.Notification.DEFAULT_VIBRATE
        notificationManager.notify(m, notification)
    }



    private fun buildNotificationFortask(message: String?, title: String?, type :String?) {
        Log.e(TAG, "buildNotification::::::::::entry")
        val CHANNEL_ID = "my_channel_01" // The id of the channel.
        val `when` = System.currentTimeMillis()
        val name: CharSequence = "my channel" // The user-visible name of the channel.
        var importance = 0
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            importance = NotificationManager.IMPORTANCE_HIGH
        }
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notificationIntent = Intent(this, YourTaskActivity::class.java)
        notificationIntent.putExtra("myfirebase",type)
        val uniqueInt = (System.currentTimeMillis() and 0xfffffff).toInt()

        // Set intent so it does not start a new activity
        notificationIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP


        // Create a PendingIntent with FLAG_IMMUTABLE flag
        val intent = PendingIntent.getActivity(
            this,
            0,
            notificationIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )


        val mBuilder = NotificationCompat.Builder(this, CHANNEL_ID)
        val bitmap = BitmapFactory.decodeResource(applicationContext.resources, R.drawable.teacher_icon)
        val random = Random()
        val m = random.nextInt(9999 - 1000) + 1000


        val notification: Notification

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mChannel = NotificationChannel(CHANNEL_ID, name, importance)
            notification = mBuilder.setContentIntent(intent)
                .setStyle(NotificationCompat.BigTextStyle().bigText("message"))
                .setLargeIcon(bitmap)
                .setSmallIcon(R.drawable.teacher_icon)
                .setContentTitle(title)
                .setContentText(message)
                .setWhen(`when`)
                .setChannelId(CHANNEL_ID)
                .build()


            notificationManager.createNotificationChannel(mChannel)
        } else {
            notification = mBuilder.setLargeIcon(bitmap)
                .setSmallIcon(R.drawable.teacher_icon)
                .setContentTitle(title)
                .setStyle(NotificationCompat.BigTextStyle().bigText("message"))
                .setWhen(`when`)
                .setContentText(message)
                .setContentIntent(intent)
                .build()
        }

        notification.flags = notification.flags or android.app.Notification.FLAG_AUTO_CANCEL
        // Play default notification sound

        notification.defaults = notification.defaults or  android.app.Notification.DEFAULT_SOUND
        // Vibrate if vibrate is enabled

        notification.defaults = notification.defaults or  android.app.Notification.DEFAULT_VIBRATE
        notificationManager.notify(m, notification)
    }


}


