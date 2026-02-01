package edu.snhu.cs360_project_madison_sumner.Infrastructure;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.telephony.SmsManager;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class SmsHandler {
    private static final int SMS_PERMISSION_CODE = 100;
    private final Activity activity;

    public SmsHandler(Activity activity)
    {
        this.activity = activity;
    }

    public SmsHandler checkSmsPermissions()
    {
        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    activity,
                    new String[]{Manifest.permission.SEND_SMS},
                    SMS_PERMISSION_CODE
            );
        } else {
            Toast.makeText(activity, "SMS permission already granted.", Toast.LENGTH_SHORT).show();
        }

        return this;
    }

    public void sendSMS(String phoneNumber, String message) {
        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.SEND_SMS)
                == PackageManager.PERMISSION_GRANTED) {

            try {
                SmsManager smsManager = SmsManager.getDefault();
                smsManager.sendTextMessage(phoneNumber, null, message, null, null);
                Toast.makeText(activity, "Message sent successfully!", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(activity, "Failed to send message.", Toast.LENGTH_SHORT).show();
            }

        } else {
            Toast.makeText(activity, "Permission not granted. Cannot send SMS.", Toast.LENGTH_SHORT).show();
            checkSmsPermissions(); // Optional: prompt again
        }
    }

    public void handlePermissionResult(int requestCode, @NonNull int[] grantResults) {
        if (requestCode == SMS_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(activity, "Permission granted! SMS notifications enabled.", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(activity, "Permission denied. SMS notifications disabled.", Toast.LENGTH_LONG).show();
            }
        }
    }

}
