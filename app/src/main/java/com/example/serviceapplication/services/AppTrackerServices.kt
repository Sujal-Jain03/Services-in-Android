package com.example.serviceapplication.services

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.serviceapplication.data.repository.AppUsageRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppTrackerServices: AccessibilityService() {
    private val TAG = "AppTrackerServices"
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var repository: AppUsageRepository
    private var currentPackage:String?=null
    private var currentStartTime:Long=0
    companion object{
        private val _isRunning = MutableLiveData<Boolean>()
        val isRunning: LiveData<Boolean> = _isRunning
    }

    override fun onCreate() {
        super.onCreate()
        repository = AppUsageRepository(applicationContext)
        _isRunning.postValue(true)
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        val info = AccessibilityServiceInfo()
        info.eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
        info.feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
        info.notificationTimeout = 100

        this.serviceInfo = info
        Log.d(TAG, "Accessibility service connected")

    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event?.let{
            if(event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED){
                val packageName = event.packageName?.toString()

                if (packageName!=null && packageName!=currentPackage){
                    val timestamp = System.currentTimeMillis()

                    if (currentPackage!=null && currentStartTime>0){
                        logAppUsage(currentPackage!!,currentStartTime,timestamp)
                    }
                    currentPackage = packageName
                    currentStartTime = timestamp

                    logAppOpen(packageName,timestamp)

                }
            }
        }
    }
    private fun logAppUsage(packageName: String, startTime: Long, endTime: Long){
        serviceScope.launch{
            repository.logAppUsageEvent(packageName,startTime,endTime)

        }
    }

    private fun logAppOpen(packageName: String,timeStamp:Long){
        serviceScope.launch {
            repository.logAppUsageEvent(packageName,timeStamp,timeStamp)
        }
    }

    override fun onInterrupt() {
        Log.d(TAG, "Accessibility service interrupted")
    }

    override fun onDestroy() {
        super.onDestroy()
        _isRunning.postValue(false)
    }
}