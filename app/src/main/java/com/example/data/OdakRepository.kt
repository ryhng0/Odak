package com.example.data

import android.content.Context
import com.example.R
import com.example.model.DailyJournalEntry
import com.example.model.GoalCategory
import com.example.model.GoalPeriod
import com.example.model.JournalMood
import com.example.model.StudyGoal
import com.example.model.StudySession
import com.example.model.StudyTask
import com.example.model.TaskPriority
import com.example.model.TimerMode
import com.example.model.UserSettings
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class OdakRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUserId: String? = null): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Firestore erişimi için Google girişi gerekli.")
        if (expectedUserId != null && uid != expectedUserId) {
            throw IllegalStateException("Aktif kullanıcı değişti; işlem iptal edildi.")
        }
        return uid
    }

    private fun settingsDoc(uid: String) =
        db.collection("users").document(uid).collection("profile").document("settings")

    private fun tasksCol(uid: String) =
        db.collection("users").document(uid).collection("tasks")

    private fun sessionsCol(uid: String) =
        db.collection("users").document(uid).collection("sessions")

    private fun goalsCol(uid: String) =
        db.collection("users").document(uid).collection("goals")

    private fun journalCol(uid: String) =
        db.collection("users").document(uid).collection("journalEntries")

    fun observeSettings(userId: String): Flow<UserSettings> = flow {
        require(userId.isNotBlank()) { "Kullanıcı kimliği boş olamaz." }
        val path = "users/$userId/profile/settings"
        emitAll(
            settingsDoc(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        UserSettings::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: UserSettings(userId = userId)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeTasks(userId: String): Flow<List<StudyTask>> = flow {
        require(userId.isNotBlank()) { "Kullanıcı kimliği boş olamaz." }
        val path = "users/$userId/tasks"
        emitAll(
            tasksCol(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StudyTask::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSessions(userId: String): Flow<List<StudySession>> = flow {
        require(userId.isNotBlank()) { "Kullanıcı kimliği boş olamaz." }
        val path = "users/$userId/sessions"
        emitAll(
            sessionsCol(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StudySession::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveSettings(
        userId: String,
        focusMinutes: Int,
        shortBreakMinutes: Int,
        longBreakMinutes: Int,
        dailyGoalMinutes: Int,
        darkMode: Boolean
    ): Result<Unit> {
        val docPath = "users/$userId/profile/settings"
        return try {
            val uid = requireUserId(userId)
            val safeFocus = focusMinutes.coerceIn(5, 120).toLong()
            val safeShort = shortBreakMinutes.coerceIn(1, 30).toLong()
            val safeLong = longBreakMinutes.coerceIn(5, 60).toLong()
            val safeGoal = dailyGoalMinutes.coerceIn(15, 720).toLong()

            val docRef = settingsDoc(uid)
            val exists = docRef.get().await().exists()
            if (exists) {
                docRef.update(
                    mapOf(
                        "focusMinutes" to safeFocus,
                        "shortBreakMinutes" to safeShort,
                        "longBreakMinutes" to safeLong,
                        "dailyGoalMinutes" to safeGoal,
                        "darkMode" to darkMode,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "focusMinutes" to safeFocus,
                        "shortBreakMinutes" to safeShort,
                        "longBreakMinutes" to safeLong,
                        "dailyGoalMinutes" to safeGoal,
                        "darkMode" to darkMode,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addTask(
        userId: String,
        title: String,
        subject: String,
        targetPomodoros: Int,
        priority: TaskPriority,
        dueDateKey: String?
    ): Result<Unit> {
        var docPath = "users/$userId/tasks"
        return try {
            val uid = requireUserId(userId)
            val cleanTitle = title.trim().take(120)
            require(cleanTitle.isNotEmpty()) { "Görev başlığı boş olamaz." }
            val cleanSubject = subject.trim().ifEmpty { "Genel" }.take(40)
            val cleanDue = dueDateKey?.trim()?.takeIf { Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$").matches(it) }

            val docRef = tasksCol(uid).document()
            docPath = docRef.path

            val payload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "title" to cleanTitle,
                "subject" to cleanSubject,
                "targetPomodoros" to targetPomodoros.coerceIn(1, 20).toLong(),
                "completedPomodoros" to 0L,
                "completed" to false,
                "priority" to priority.name,
                "dueDateKey" to cleanDue,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateTask(
        userId: String,
        taskId: String,
        title: String,
        subject: String,
        targetPomodoros: Int,
        priority: TaskPriority,
        dueDateKey: String?
    ): Result<Unit> {
        val docPath = "users/$userId/tasks/$taskId"
        return try {
            val uid = requireUserId(userId)
            require(taskId.isNotBlank()) { "Görev kimliği boş olamaz." }
            val cleanTitle = title.trim().take(120)
            require(cleanTitle.isNotEmpty()) { "Görev başlığı boş olamaz." }
            val cleanSubject = subject.trim().ifEmpty { "Genel" }.take(40)
            val cleanDue = dueDateKey?.trim()?.takeIf { Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$").matches(it) }

            val updates = mutableMapOf<String, Any>(
                "title" to cleanTitle,
                "subject" to cleanSubject,
                "targetPomodoros" to targetPomodoros.coerceIn(1, 20).toLong(),
                "priority" to priority.name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanDue != null) {
                updates["dueDateKey"] = cleanDue
            } else {
                updates["dueDateKey"] = FieldValue.delete()
            }

            tasksCol(uid).document(taskId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleTaskCompleted(
        userId: String,
        taskId: String,
        completed: Boolean
    ): Result<Unit> {
        val docPath = "users/$userId/tasks/$taskId"
        return try {
            val uid = requireUserId(userId)
            require(taskId.isNotBlank()) { "Görev kimliği boş olamaz." }
            tasksCol(uid).document(taskId).update(
                mapOf(
                    "completed" to completed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun incrementTaskPomodoro(
        userId: String,
        taskId: String,
        currentCompletedPomodoros: Long
    ): Result<Unit> {
        val docPath = "users/$userId/tasks/$taskId"
        return try {
            val uid = requireUserId(userId)
            val nextCount = (currentCompletedPomodoros + 1L).coerceAtMost(50L)
            tasksCol(uid).document(taskId).update(
                mapOf(
                    "completedPomodoros" to nextCount,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTask(userId: String, taskId: String): Result<Unit> {
        val docPath = "users/$userId/tasks/$taskId"
        return try {
            val uid = requireUserId(userId)
            require(taskId.isNotBlank()) { "Görev kimliği boş olamaz." }
            tasksCol(uid).document(taskId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addSession(
        userId: String,
        subject: String,
        taskId: String?,
        taskTitle: String?,
        durationMinutes: Int,
        mode: TimerMode,
        dateKey: String,
        weekKey: String,
        monthKey: String,
        hourOfDay: Int,
        note: String?
    ): Result<Unit> {
        var docPath = "users/$userId/sessions"
        return try {
            val uid = requireUserId(userId)
            val cleanSubject = subject.trim().ifEmpty { "Genel" }.take(40)
            val cleanTaskId = taskId?.trim()?.takeIf { it.isNotEmpty() && Regex("^[a-zA-Z0-9_\\-]+$").matches(it) }?.take(128)
            val cleanTaskTitle = taskTitle?.trim()?.takeIf { it.isNotEmpty() }?.take(120)
            val cleanNote = note?.trim()?.takeIf { it.isNotEmpty() }?.take(240)

            val docRef = sessionsCol(uid).document()
            docPath = docRef.path

            val payload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "subject" to cleanSubject,
                "taskId" to cleanTaskId,
                "taskTitle" to cleanTaskTitle,
                "durationMinutes" to durationMinutes.coerceIn(1, 240).toLong(),
                "mode" to mode.name,
                "dateKey" to dateKey,
                "weekKey" to weekKey,
                "monthKey" to monthKey,
                "hourOfDay" to hourOfDay.coerceIn(0, 23).toLong(),
                "note" to cleanNote,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateSession(
        userId: String,
        sessionId: String,
        subject: String,
        durationMinutes: Int,
        note: String?
    ): Result<Unit> {
        val docPath = "users/$userId/sessions/$sessionId"
        return try {
            val uid = requireUserId(userId)
            val cleanSubject = subject.trim().ifEmpty { "Genel" }.take(40)
            val cleanNote = note?.trim()?.takeIf { it.isNotEmpty() }?.take(240)

            val updates = mutableMapOf<String, Any>(
                "subject" to cleanSubject,
                "durationMinutes" to durationMinutes.coerceIn(1, 240).toLong(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanNote != null) {
                updates["note"] = cleanNote
            } else {
                updates["note"] = FieldValue.delete()
            }

            sessionsCol(uid).document(sessionId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSession(userId: String, sessionId: String): Result<Unit> {
        val docPath = "users/$userId/sessions/$sessionId"
        return try {
            val uid = requireUserId(userId)
            require(sessionId.isNotBlank()) { "Oturum kimliği boş olamaz." }
            sessionsCol(uid).document(sessionId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- Goals ---
    fun observeGoals(userId: String): Flow<List<StudyGoal>> = flow {
        require(userId.isNotBlank()) { "Kullanıcı kimliği boş olamaz." }
        val path = "users/$userId/goals"
        emitAll(
            goalsCol(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StudyGoal::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addGoal(
        userId: String,
        title: String,
        category: GoalCategory,
        period: GoalPeriod,
        targetValue: Int,
        unit: String,
        dueDateKey: String?
    ): Result<Unit> {
        var docPath = "users/$userId/goals"
        return try {
            val uid = requireUserId(userId)
            val cleanTitle = title.trim().take(120)
            require(cleanTitle.isNotEmpty()) { "Hedef başlığı boş olamaz." }
            val cleanUnit = unit.trim().ifEmpty { "adet" }.take(24)
            val safeTarget = targetValue.coerceIn(1, 10000).toLong()
            val cleanDue = dueDateKey?.trim()?.takeIf { Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$").matches(it) }

            val docRef = goalsCol(uid).document()
            docPath = docRef.path

            val payload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "title" to cleanTitle,
                "category" to category.name,
                "period" to period.name,
                "targetValue" to safeTarget,
                "currentValue" to 0L,
                "unit" to cleanUnit,
                "completed" to false,
                "dueDateKey" to cleanDue,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateGoal(
        userId: String,
        goalId: String,
        title: String,
        category: GoalCategory,
        period: GoalPeriod,
        targetValue: Int,
        currentValue: Int,
        unit: String,
        dueDateKey: String?
    ): Result<Unit> {
        val docPath = "users/$userId/goals/$goalId"
        return try {
            val uid = requireUserId(userId)
            val cleanTitle = title.trim().take(120)
            require(cleanTitle.isNotEmpty()) { "Hedef başlığı boş olamaz." }
            val cleanUnit = unit.trim().ifEmpty { "adet" }.take(24)
            val safeTarget = targetValue.coerceIn(1, 10000).toLong()
            val safeCurrent = currentValue.coerceIn(0, 10000).toLong()
            val cleanDue = dueDateKey?.trim()?.takeIf { Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$").matches(it) }

            val updates = mutableMapOf<String, Any>(
                "title" to cleanTitle,
                "category" to category.name,
                "period" to period.name,
                "targetValue" to safeTarget,
                "currentValue" to safeCurrent,
                "unit" to cleanUnit,
                "completed" to (safeCurrent >= safeTarget),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanDue != null) {
                updates["dueDateKey"] = cleanDue
            } else {
                updates["dueDateKey"] = FieldValue.delete()
            }

            goalsCol(uid).document(goalId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateGoalProgress(
        userId: String,
        goalId: String,
        newCurrentValue: Long,
        targetValue: Long
    ): Result<Unit> {
        val docPath = "users/$userId/goals/$goalId"
        return try {
            val uid = requireUserId(userId)
            val safeCurrent = newCurrentValue.coerceIn(0L, 10000L)
            goalsCol(uid).document(goalId).update(
                mapOf(
                    "currentValue" to safeCurrent,
                    "completed" to (safeCurrent >= targetValue),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteGoal(userId: String, goalId: String): Result<Unit> {
        val docPath = "users/$userId/goals/$goalId"
        return try {
            val uid = requireUserId(userId)
            goalsCol(uid).document(goalId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- Daily Emoji Journal ---
    fun observeJournalEntries(userId: String): Flow<List<DailyJournalEntry>> = flow {
        require(userId.isNotBlank()) { "Kullanıcı kimliği boş olamaz." }
        val path = "users/$userId/journalEntries"
        emitAll(
            journalCol(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        DailyJournalEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveJournalEntry(
        userId: String,
        dateKey: String,
        mood: JournalMood,
        tags: List<String>,
        note: String
    ): Result<Unit> {
        val docPath = "users/$userId/journalEntries/$dateKey"
        return try {
            val uid = requireUserId(userId)
            require(Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$").matches(dateKey)) {
                "Geçersiz tarih formatı."
            }
            val cleanTags = tags.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(8)
            val cleanNote = note.trim().take(1500)

            val docRef = journalCol(uid).document(dateKey)
            val exists = docRef.get().await().exists()
            if (exists) {
                docRef.update(
                    mapOf(
                        "mood" to mood.name,
                        "tags" to cleanTags,
                        "note" to cleanNote,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "dateKey" to dateKey,
                        "mood" to mood.name,
                        "tags" to cleanTags,
                        "note" to cleanNote,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteJournalEntry(userId: String, dateKey: String): Result<Unit> {
        val docPath = "users/$userId/journalEntries/$dateKey"
        return try {
            val uid = requireUserId(userId)
            journalCol(uid).document(dateKey).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
