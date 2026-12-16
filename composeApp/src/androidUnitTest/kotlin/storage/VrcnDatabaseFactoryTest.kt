package com.vrcn.app.storage

import android.content.Context
import com.vrcn.app.AndroidAppPlatform
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.koin.core.logger.EmptyLogger
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [24])
class VrcnDatabaseFactoryTest {
    private lateinit var context: Context

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.deleteDatabase(VRCN_DATABASE_NAME)
    }

    @After
    fun tearDown() {
        context.deleteDatabase(VRCN_DATABASE_NAME)
    }

    @Test
    fun androidSystemSqliteSupportsTheRoomDatabaseAtMinSdk() = runBlocking {
        val database = buildVrcnDatabase(
            platformVrcnDatabaseBuilder(AndroidAppPlatform(context, EmptyLogger())),
        )
        try {
            val dao = database.friendActivityDao()
            dao.insertGeneration(FriendActivityGenerationEntity("usr_test", generation = 3L))

            assertEquals(3L, dao.generation("usr_test"))
        } finally {
            database.close()
        }
    }
}
