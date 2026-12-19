package com.google.samples.apps.nowinandroid.homework.tests

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.google.samples.apps.nowinandroid.MainActivity
import com.google.samples.apps.nowinandroid.core.rules.GrantPostNotificationsPermissionRule
import com.google.samples.apps.nowinandroid.homework.rules.DeviceRule
import com.google.samples.apps.nowinandroid.homework.screens.Bookmarks
import com.google.samples.apps.nowinandroid.homework.screens.Feed
import com.google.samples.apps.nowinandroid.homework.screens.Interests
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Rule
import org.junit.Test

@HiltAndroidTest
class ReadingTest {
    @get:Rule(order = 0) val hilt = HiltAndroidRule(this)
    @get:Rule(order = 1) val notifications = GrantPostNotificationsPermissionRule()
    @get:Rule(order = 2) val compose = createAndroidComposeRule<MainActivity>()
    @get:Rule(order = 3) val device = DeviceRule()

    private val interests = Interests(compose)
    private val feed = Feed(compose)
    private val bookmarks = Bookmarks(compose)

    @Test
    fun choosingTopicUnlocksFeed() {
        interests.assertContinueDisabled()
        interests.chooseTopic()
        interests.assertContinueEnabled()
        interests.finish()
        feed.assertArticleVisible()
    }

    private fun saveFromFeed() {
        interests.chooseTopic()
        interests.finish()
        feed.assertArticleVisible()
        feed.saveArticle()
    }

    @Test
    fun savedArticleAppearsInBookmarks() {
        saveFromFeed()
        feed.openBookmarks()
        bookmarks.assertSaved()
        device.screenshot()
    }

    @Test
    fun removingLastBookmarkShowsEmptyState() {
        saveFromFeed()
        feed.openBookmarks()
        bookmarks.assertSaved()
        bookmarks.removeArticle()
        bookmarks.assertEmpty()
    }

    @Test
    fun bookmarkSurvivesHome() {
        saveFromFeed()
        device.backgroundAndResume()
        feed.openBookmarks()
        bookmarks.assertSaved()
    }
}
