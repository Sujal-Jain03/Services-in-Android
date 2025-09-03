package com.example.serviceapplication.data.repository

import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import com.example.serviceapplication.data.model.AppUsageInfo
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.getValue
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.Calendar

class AppUsageRepository(private val context: Context) {
    private val database = FirebaseDatabase.getInstance()
    private val usageEventsRef = database.getReference("usage_event")

    suspend fun logAppUsageEvent(packageName: String, startTime: Long, endTime: Long){
        try{
            val packageManager = context.packageManager
            val appName= try{
                val appInfo = packageManager.getApplicationInfo(packageName,0)
                packageManager.getApplicationLabel(appInfo).toString()
            }catch (e: PackageManager.NameNotFoundException){
                packageName
            }
            val duration = if(endTime>startTime) endTime-startTime else 0

            val appUsageEvent = AppUsageInfo(
                packageName = packageName,
                appName = appName,
                startTimeMillis = startTime,
                endTimeMillis = endTime,
                durationMillis = duration,
                userId = "user1"
            )

            usageEventsRef.child(appUsageEvent.id).setValue(appUsageEvent).await()

        }catch (e: Exception){
            Log.e("AppUsageRepository","Error logging app usage event",e)

        }
    }

    fun getTodayAppUsageEvents(): Flow<List<AppUsageInfo>> = callbackFlow {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY,0)
        calendar.set(Calendar.MINUTE,0)
        calendar.set(Calendar.SECOND,0)
        calendar.set(Calendar.MILLISECOND,0)
        val startOfDay = calendar.timeInMillis

        val listener = object: ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val events = mutableListOf<AppUsageInfo>()
                for (childSnapshot in snapshot.children) {
                    val event = childSnapshot.getValue<AppUsageInfo>()
                    event?.let {
                        if (it.startTimeMillis >= startOfDay) {
                            events.add(it)
                        }
                    }
                }
                trySend(events.sortedByDescending { it.startTimeMillis })
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("AppUsageRepository","Error getting app usage events",error.toException())
                trySend(emptyList())
            }

        }
        usageEventsRef.orderByChild("startTimeMillis").startAt(startOfDay.toDouble())
            .addValueEventListener(listener)

        awaitClose { usageEventsRef.removeEventListener(listener) }

    }
    fun getAppUsageEvents(packageName: String): Flow<List<AppUsageInfo>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val events = mutableListOf<AppUsageInfo>()
                for (childSnapshot in snapshot.children) {
                    val event = childSnapshot.getValue<AppUsageInfo>()
                    event?.let {
                        if (it.packageName == packageName) {
                            events.add(it)
                        }
                    }
                }
                trySend(events.sortedByDescending { it.startTimeMillis })
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("AppUsageRepository", "Error getting app usage events", error.toException())
                trySend(emptyList())
            }
        }

        usageEventsRef.orderByChild("packageName").equalTo(packageName)
            .addValueEventListener(listener)

        awaitClose { usageEventsRef.removeEventListener(listener) }
    }

}