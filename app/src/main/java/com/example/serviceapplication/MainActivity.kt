package com.example.serviceapplication

import android.app.AppOpsManager
import android.os.Bundle
import android.content.Context
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.serviceapplication.services.AppTrackerServices
import com.example.serviceapplication.ui.screen.AppTrackerScreen


import com.example.serviceapplication.ui.theme.ServiceApplicationTheme
import com.example.serviceapplication.ui.viewmodel.AppUsageViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: AppUsageViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        checkForPermission()
        setContent {
            ServiceApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color= MaterialTheme.colorScheme.primary
                ) {
                    AppTrackerScreen(viewModel)
                }
            }
        }
    }
    private fun checkForPermission(){
        val granted = hasUsageStatsPermission(this)
        viewModel.setPermissionGranted(granted)
    }
    private fun hasUsageStatsPermission(context:Context): Boolean{
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if(android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q){
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(), context.packageName
            )
        }else{
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),context.packageName
            )


        }
        return mode == AppOpsManager.MODE_ALLOWED

    }
    override fun onResume(){
        super.onResume()
        checkForAccessibilityPermission()

        Log.d("MainActivity", "onResume: checking accessibility permission")
    }

    private fun checkForAccessibilityPermission(){
        val accessibilityEnabled = isAccessibilityServiceEnabled()
        Log.d("MainActiviy","Permission check result :${accessibilityEnabled}")
        viewModel.setPermissionGranted(accessibilityEnabled)
    }

    private fun isAccessibilityServiceEnabled(): Boolean{
        val serviceName = packageName + "/" + AppUsageViewModel::class.java.canonicalName
        val accessibilityEnabled = try{
            Settings.Secure.getInt(contentResolver, Settings.Secure.ACCESSIBILITY_ENABLED)
        }catch (e: Settings.SettingNotFoundException){
            Log.d("MainActivity","Error finding accessibility settings",e)
            0
        }
        Log.d("MainActivity","Accessibility enabled: $accessibilityEnabled")

        if(accessibilityEnabled == 1){
            val settingValue = Settings.Secure.getString(
                contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            )?:return false

            Log.d("MainActivity","Enabled services: $settingValue")
            Log.d("MainActivity","Looking for services ${serviceName}")

            return settingValue.split(":").contains(serviceName)
        }
        return false
    }
}

