package app.chickenguitar.android.manager.device

import android.content.Context
import app.chickenguitar.android.R
import app.chickenguitar.android.util.constants.Constants
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.Date

object DeviceManager {
    private const val MAX_DEVICES = 2

    suspend fun canRegisterOnThisDevice(deviceId: String): Boolean {
        return try {
            val deviceDoc = FirebaseFirestore.getInstance()
                .collection("device_trials")
                .document(deviceId)
                .get()
                .await()
            !deviceDoc.exists()
        } catch (e: Exception) {
            false
        }
    }

    suspend fun registerDeviceForUser(context: Context, userId: String, deviceId: String, deviceName: String): RegistrationResult {
        val db = FirebaseFirestore.getInstance()
        val userRef = db.collection("users").document(userId)

        return try {
            // mục đích: ngăn chặn đăng ký lại thiết bị đã bị vô hiệu hoá trước đó
            val canRegister = canRegisterOnThisDevice(deviceId)
            if (!canRegister) {
                return RegistrationResult.FAILURE(context.getString(R.string.device_already_registered))
            }
            val userDoc = userRef.get().await()

            // If user document doesn't exist, create it with this device
            if (!userDoc.exists()) {
                val newDevice = mapOf(
                    "deviceId" to deviceId,
                    "name" to deviceName,
                    "lastActive" to System.currentTimeMillis()
                )
                val userData = hashMapOf(
                    "devices" to listOf(newDevice)
                )
                userRef.set(userData, com.google.firebase.firestore.SetOptions.merge()).await()
                return RegistrationResult.SUCCESS
            }

            val devices = userDoc.get("devices") as? List<Map<String, Any>> ?: emptyList()
            val currentDeviceIds = devices.mapNotNull { it["deviceId"] as? String }

            // If device already exists, update lastActive
            if (currentDeviceIds.contains(deviceId)) {
                val updatedDevices = devices.map {
                    if (it["deviceId"] == deviceId) {
                        it.toMutableMap().apply {
                            this["lastActive"] = FieldValue.serverTimestamp()
                        }
                    } else it
                }
                userRef.update("devices", updatedDevices).await()
                return RegistrationResult.SUCCESS
            }

            // Check device limit
            if (currentDeviceIds.size >= MAX_DEVICES) {
                return RegistrationResult.DEVICE_LIMIT_REACHED(MAX_DEVICES)
            }

            // Add new device
            val newDevice = mapOf(
                "deviceId" to deviceId,
                "name" to deviceName,
                "lastActive" to System.currentTimeMillis()
            )

            val newDevicesList = devices + newDevice
            userRef.update("devices", newDevicesList).await()
            RegistrationResult.SUCCESS
        } catch (e: Exception) {
            RegistrationResult.FAILURE(e.message ?: context.getString(R.string.billing_error_unknown))
        }
    }

    suspend fun createNewUserWithDevice(context: Context, userId: String, email: String, deviceId: String, deviceName: String): RegistrationResult {
        val db = FirebaseFirestore.getInstance()
        val userRef = db.collection("users").document(userId)
        val deviceRef = db.collection("device_trials").document(deviceId)

        return try {
            val deviceDoc = deviceRef.get().await()
            if (deviceDoc.exists()) {
                return RegistrationResult.FAILURE(context.getString(R.string.device_already_registered))
            }
            // Tạo trial 7 ngày
            val trialExpiry =
                Timestamp(Date(System.currentTimeMillis() + Constants.PREMIUM_TRIAL_DAYS * 24 * 3600 * 1000))

            val userData = hashMapOf(
                "email" to email,
                "premiumExpiry" to trialExpiry,   // Quan trọng: lưu expiry
                "devices" to listOf(
                    mapOf(
                        "deviceId" to deviceId,
                        "name" to deviceName,
                        "lastActive" to System.currentTimeMillis()
                    )
                )
            )
            val deviceData = hashMapOf(
                "registeredEmail" to email,
                "status" to "registered"
            )

            val batch = db.batch()
            batch.set(userRef, userData)
            batch.set(deviceRef, deviceData)
            batch.commit().await()

            RegistrationResult.SUCCESS
        } catch (e: Exception) {
            RegistrationResult.FAILURE(e.message ?: "Unknown error")
        }
    }

    suspend fun isDeviceAuthorized(userId: String, deviceId: String): Boolean {
        return try {
            val userDoc = FirebaseFirestore.getInstance()
                .collection("users")
                .document(userId)
                .get()
                .await()
            val devices = userDoc.get("devices") as? List<Map<String, Any>> ?: emptyList()
            devices.any { it["deviceId"] == deviceId }
        } catch (e: Exception) {
            false
        }
    }
}

sealed class RegistrationResult {
    object SUCCESS : RegistrationResult()
    data class DEVICE_LIMIT_REACHED(val max: Int) : RegistrationResult()
    data class FAILURE(val message: String) : RegistrationResult()
}