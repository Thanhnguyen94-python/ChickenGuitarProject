package app.chickenguitar.android.activity

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.Date
import com.google.firebase.Timestamp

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

    suspend fun registerDeviceForUser(userId: String, deviceId: String, deviceName: String): RegistrationResult {
        val db = FirebaseFirestore.getInstance()
        val userRef = db.collection("users").document(userId)

        return try {
            val userDoc = userRef.get().await()
            if (!userDoc.exists()) {
                return RegistrationResult.FAILURE("User document not found")
            }

            val devices = userDoc.get("devices") as? List<Map<String, Any>> ?: emptyList()
            val currentDeviceIds = devices.mapNotNull { it["deviceId"] as? String }

            // Kiểm tra nếu thiết bị đã tồn tại
            if (currentDeviceIds.contains(deviceId)) {
                // Cập nhật lastActive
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

            // Kiểm tra giới hạn
            if (currentDeviceIds.size >= MAX_DEVICES) {
                return RegistrationResult.DEVICE_LIMIT_REACHED(MAX_DEVICES)
            }

            // Thêm thiết bị mới
            val newDevice = mapOf(
                "deviceId" to deviceId,
                "name" to deviceName,
                "lastActive" to System.currentTimeMillis()
            )

            // Khi cập nhật lastActive cho thiết bị cũ
            val updatedDevices = devices.map {
                if (it["deviceId"] == deviceId) {
                    it.toMutableMap().apply {
                        this["lastActive"] = System.currentTimeMillis()
                    }
                } else it
            }
            val newDevicesList = devices + newDevice
            userRef.update("devices", newDevicesList).await()
            RegistrationResult.SUCCESS
        } catch (e: Exception) {
            RegistrationResult.FAILURE(e.message ?: "Unknown error")
        }
    }

    suspend fun createNewUserWithDevice(userId: String, email: String, deviceId: String, deviceName: String): RegistrationResult {
        val db = FirebaseFirestore.getInstance()
        val userRef = db.collection("users").document(userId)
        val deviceRef = db.collection("device_trials").document(deviceId)

        return try {
            val deviceDoc = deviceRef.get().await()
            if (deviceDoc.exists()) {
                return RegistrationResult.FAILURE("Thiết bị này đã được sử dụng để đăng ký dùng thử trước đây.")
            }

            // Tạo trial 30 ngày
            val trialExpiry = com.google.firebase.Timestamp(Date(System.currentTimeMillis() + 30L * 24 * 3600 * 1000))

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