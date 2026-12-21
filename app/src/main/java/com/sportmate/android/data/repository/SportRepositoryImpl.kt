package com.sportmate.android.data.repository

import com.sportmate.android.data.mapper.toBo
import com.sportmate.android.data.remote.AuthenticatedRequestExecutor
import com.sportmate.android.data.remote.SportApiService
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.SessionState
import com.sportmate.android.domain.model.SportBo
import com.sportmate.android.domain.repository.SportRepository
import javax.inject.Inject
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class SportRepositoryImpl @Inject constructor(
    private val api: SportApiService,
    private val auth: AuthenticatedRequestExecutor,
) : SportRepository {
    private val mutex = Mutex()
    private var catalogue: List<SportBo>? = null

    override suspend fun getSports(): List<SportBo> = mutex.withLock {
        if (auth.session.value !is SessionState.Authenticated) {
            throw NetworkFailure(NetworkFailure.Kind.UNAUTHORIZED)
        }
        val cached = catalogue
        if (cached != null) return@withLock cached
        auth.readAuthenticated { authorization ->
            api.getSports(authorization).map { it.toBo() }
        }.also { catalogue = it }
    }
}
