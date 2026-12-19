package com.google.samples.apps.nowinandroid.homework.screens

import android.util.Log
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.test.platform.app.InstrumentationRegistry
import com.google.samples.apps.nowinandroid.core.ui.R as UiR
import com.google.samples.apps.nowinandroid.feature.bookmarks.api.R as BookmarksR
import com.google.samples.apps.nowinandroid.feature.foryou.api.R as ForYouR
import com.google.samples.apps.nowinandroid.homework.fixtures.Demo

abstract class Screen(protected val ui: ComposeTestRule) {
    protected fun label(id: Int) =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id)

    protected fun awaitNode(matcher: SemanticsMatcher): SemanticsNodeInteraction {
        ui.waitUntil(timeoutMillis = 20_000) {
            ui.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()
        }
        ui.onAllNodes(matcher).assertCountEquals(1)
        return ui.onNode(matcher)
    }
}

class Interests(ui: ComposeTestRule) : Screen(ui) {
    private val done get() = hasText(label(ForYouR.string.feature_foryou_api_done)) and hasClickAction()

    fun chooseTopic() {
        Log.i("HomeworkUI", "Select topic ${Demo.topicId}: ${Demo.topicName}")
        val grid = hasTestTag("forYou:topicSelection")
        val topic = hasText(Demo.topicName) and hasClickAction()
        awaitNode(grid).performScrollToNode(topic)
        awaitNode(topic and hasAnyAncestor(grid)).performClick()
    }

    fun assertContinueDisabled() {
        awaitNode(done).performScrollTo().assertIsDisplayed().assertIsNotEnabled()
    }

    fun assertContinueEnabled() {
        awaitNode(done and isEnabled()).assertIsEnabled()
    }

    fun finish() {
        Log.i("HomeworkUI", "Complete onboarding")
        awaitNode(done and isEnabled()).performScrollTo().performClick()
        ui.waitUntil(timeoutMillis = 10_000) {
            ui.onAllNodes(done).fetchSemanticsNodes().isEmpty()
        }
    }
}

abstract class Articles(ui: ComposeTestRule, feedTag: String) : Screen(ui) {
    private val feed = hasTestTag(feedTag)
    protected val card = hasTestTag("newsResourceCard:${Demo.articleId}") and hasAnyAncestor(feed)
    protected val toggle: SemanticsMatcher
        get() {
            val add = hasContentDescription(label(UiR.string.core_ui_bookmark))
            val remove = hasContentDescription(label(UiR.string.core_ui_unbookmark))
            return isToggleable() and hasAnyAncestor(card) and (add or remove)
        }

    fun assertArticleVisible() {
        Log.i("HomeworkUI", "Find ${Demo.title}")
        awaitNode(feed).performScrollToNode(hasTestTag("newsResourceCard:${Demo.articleId}"))
        awaitNode(card).assertIsDisplayed()
        ui.onNode(hasText(Demo.title) and hasAnyAncestor(card), useUnmergedTree = true)
            .performScrollTo().assertIsDisplayed()
    }
}

class Feed(ui: ComposeTestRule) : Articles(ui, "forYou:feed") {
    fun saveArticle() {
        Log.i("HomeworkUI", "Save ${Demo.articleId}")
        awaitNode(toggle).assertIsOff().performClick()
        awaitNode(toggle and isOn()).assertIsOn()
    }

    fun openBookmarks() {
        Log.i("HomeworkUI", "Open bookmarks")
        val name = label(BookmarksR.string.feature_bookmarks_api_title)
        awaitNode(hasTestTag("NiaNavItem") and hasText(name)).performClick()
    }
}

class Bookmarks(ui: ComposeTestRule) : Articles(ui, "bookmarks:feed") {
    fun assertSaved() {
        assertArticleVisible()
        awaitNode(toggle).assertIsOn()
    }

    fun removeArticle() {
        Log.i("HomeworkUI", "Remove ${Demo.articleId}")
        awaitNode(toggle).performClick()
    }

    fun assertEmpty() {
        awaitNode(hasTestTag("bookmarks:empty")).assertIsDisplayed()
        ui.onNode(card).assertDoesNotExist()
    }
}
