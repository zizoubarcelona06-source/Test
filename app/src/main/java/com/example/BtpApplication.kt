package com.example

import android.app.Application
import com.example.core.security.GoogleAuthManager
import com.example.core.security.SessionManager
import com.example.core.sync.SyncCoordinator
import com.example.data.local.BtpDatabase
import com.example.data.remote.CloudSyncRepository
import com.example.data.repository.BtpRepository
import com.example.data.repository.ExtendedOperationsRepository
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class AppContainer(application: Application) {
    val database: BtpDatabase by lazy { BtpDatabase.getInstance(application) }

    val sessionManager: SessionManager by lazy { SessionManager(application) }

    private val isFirebaseAvailable: Boolean by lazy {
        try {
            FirebaseApp.getApps(application).isNotEmpty() ||
                FirebaseApp.initializeApp(application) != null
        } catch (_: Throwable) {
            false
        }
    }

    val firestore: FirebaseFirestore? by lazy {
        if (!isFirebaseAvailable) {
            null
        } else {
            try {
                val dbResId = application.resources.getIdentifier(
                    "firestore_database_id",
                    "string",
                    application.packageName
                )
                if (dbResId != 0) {
                    val dbId = application.getString(dbResId)
                    if (dbId.isNotBlank()) {
                        FirebaseFirestore.getInstance(dbId)
                    } else {
                        FirebaseFirestore.getInstance()
                    }
                } else {
                    FirebaseFirestore.getInstance()
                }
            } catch (_: Throwable) {
                try {
                    FirebaseFirestore.getInstance()
                } catch (_: Throwable) {
                    null
                }
            }
        }
    }

    val firebaseAuth: FirebaseAuth? by lazy {
        if (!isFirebaseAvailable) {
            null
        } else {
            try {
                Firebase.auth
            } catch (_: Throwable) {
                null
            }
        }
    }

    val googleAuthManager: GoogleAuthManager by lazy { GoogleAuthManager(application) }

    val cloudSyncRepository: CloudSyncRepository by lazy {
        CloudSyncRepository(
            firestore = firestore,
            auth = firebaseAuth,
            db = database,
            sessionManager = sessionManager
        )
    }

    val syncCoordinator: SyncCoordinator by lazy {
        SyncCoordinator(
            context = application,
            db = database,
            canSyncToCloud = { cloudSyncRepository.workspaceState.value.isCloudLinked },
            cloudPushHandler = { cloudSyncRepository.pushPendingOutboxToCloud() }
        )
    }

    val repository: BtpRepository by lazy {
        BtpRepository(database).also { repo ->
            repo.onOutboxChanged = {
                syncCoordinator.triggerAutoSync(force = false)
            }
            cloudSyncRepository.onActiveCompanyResolved = { companyId ->
                repo.setActiveCompanyId(companyId)
            }
        }
    }

    val extendedRepository: ExtendedOperationsRepository by lazy {
        ExtendedOperationsRepository(
            db = database,
            activeCompanyId = repository.activeCompanyId,
            onSyncRecord = { type, id, op, summary ->
                repository.recordSyncOperation(type, id, op, summary)
            }
        )
    }
}

class BtpApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
