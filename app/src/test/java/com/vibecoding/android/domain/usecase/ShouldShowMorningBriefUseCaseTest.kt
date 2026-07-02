package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.repository.MorningBriefPreferences
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ShouldShowMorningBriefUseCaseTest {

    private val fakePreferences = FakeMorningBriefPreferences()
    private val shouldShow = ShouldShowMorningBriefUseCase(fakePreferences)
    private val markShown = MarkMorningBriefShownUseCase(fakePreferences)

    @Test
    fun `brief should show when not yet shown today`() = runTest {
        fakePreferences.shownToday = false

        assertTrue(shouldShow())
    }

    @Test
    fun `brief should not show when already shown today`() = runTest {
        fakePreferences.shownToday = true

        assertFalse(shouldShow())
    }

    @Test
    fun `marking shown hides brief for rest of day`() = runTest {
        fakePreferences.shownToday = false

        assertTrue(shouldShow())

        markShown()

        assertFalse(shouldShow())
    }

    private class FakeMorningBriefPreferences : MorningBriefPreferences {
        var shownToday = false

        override suspend fun isBriefShownToday(): Boolean = shownToday

        override suspend fun markBriefShownToday() {
            shownToday = true
        }
    }
}
