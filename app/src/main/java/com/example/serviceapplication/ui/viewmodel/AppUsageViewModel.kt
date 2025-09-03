package com.example.serviceapplication.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import com.example.serviceapplication.data.model.AppUsageSummary
import com.example.serviceapplication.data.repository.AppUsageRepository
import com.example.serviceapplication.services.AppTrackerServices
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AppUsageViewModel(application: Application): AndroidViewModel(application) {
    private val repository = AppUsageRepository(application)
    private val _isPermissionGranted = MutableLiveData<Boolean>()
    val isPermissionGranted: LiveData<Boolean> = _isPermissionGranted

    val isServiceRunning : LiveData<Boolean>  = AppTrackerServices.isRunning
    val todayEvents = repository.getTodayAppUsageEvents().asLiveData()
    fun setPermissionGranted(isGranted: Boolean){
        _isPermissionGranted.value=isGranted
    }
    val appUsageSummary = repository.getTodayAppUsageEvents()
        .map{events->
            events.groupBy{it.packageName}
                .map{(packageName,appEvents)->
                    val appName = appEvents.firstOrNull()?.appName?:packageName
                    val totalDuration = appEvents.sumOf { it.durationMillis }
                    val count = appEvents.size
                    val lastUsed = appEvents.maxOfOrNull { it.endTimeMillis }?:0

                    AppUsageSummary(packageName,appName,totalDuration,count,lastUsed)
                }
                .sortedByDescending { it.totalDurationMillis }
        }
        .asLiveData()

    // Converts milliseconds to "HH:mm:ss" format
    fun formatDuration(durationMillis: Long): String {
        val seconds = (durationMillis/1000)%60
        val minutes  = (durationMillis/(1000*60))%60
        val hours = durationMillis/(1000*60*60)
        return when {
            hours > 0 -> String.format("%d h %d min", hours, minutes)
            minutes > 0 -> String.format("%d min %d sec", minutes, seconds)
            else -> String.format("%d sec", seconds)
        }
    }
    // Converts milliseconds to formatted date string (e.g., "yyyy-MM-dd HH:mm:ss")
    fun formatDateTime(timeStamp: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
        return sdf.format(Date(timeStamp))
    }


}