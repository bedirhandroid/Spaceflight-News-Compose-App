package com.bedirhandroid.feature.news

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.bedirhandroid.core.designsystem.component.ArticleCard
import com.bedirhandroid.core.designsystem.theme.SpaceNewsTheme
import org.junit.Rule
import org.junit.Test

/**
 * ArticleCard composable UI testleri.
 */
class ArticleCardTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun articleCard_displaysTitle() {
        // Given
        val title = "Test Haber Basligi"

        // When
        composeTestRule.setContent {
            SpaceNewsTheme {
                ArticleCard(
                    title = title,
                    summary = "Test ozet",
                    imageUrl = "https://test.com/image.jpg",
                    newsSite = "Test Site",
                    publishedAt = "2 saat once",
                    isFavorite = false,
                    onClick = {},
                    onFavoriteClick = {}
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText(title).assertIsDisplayed()
    }

    @Test
    fun articleCard_displaysSummary() {
        // Given
        val summary = "Test haber ozeti"

        // When
        composeTestRule.setContent {
            SpaceNewsTheme {
                ArticleCard(
                    title = "Test Baslik",
                    summary = summary,
                    imageUrl = "https://test.com/image.jpg",
                    newsSite = "Test Site",
                    publishedAt = "2 saat once",
                    isFavorite = false,
                    onClick = {},
                    onFavoriteClick = {}
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText(summary).assertIsDisplayed()
    }

    @Test
    fun articleCard_displaysNewsSite() {
        // Given
        val newsSite = "Space News"

        // When
        composeTestRule.setContent {
            SpaceNewsTheme {
                ArticleCard(
                    title = "Test Baslik",
                    summary = "Test ozet",
                    imageUrl = "https://test.com/image.jpg",
                    newsSite = newsSite,
                    publishedAt = "2 saat once",
                    isFavorite = false,
                    onClick = {},
                    onFavoriteClick = {}
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText(newsSite).assertIsDisplayed()
    }

    @Test
    fun articleCard_favoriteButton_whenNotFavorite_showsCorrectIcon() {
        // When
        composeTestRule.setContent {
            SpaceNewsTheme {
                ArticleCard(
                    title = "Test Baslik",
                    summary = "Test ozet",
                    imageUrl = "https://test.com/image.jpg",
                    newsSite = "Test Site",
                    publishedAt = "2 saat once",
                    isFavorite = false,
                    onClick = {},
                    onFavoriteClick = {}
                )
            }
        }

        // Then
        composeTestRule.onNodeWithContentDescription("Favorilere ekle").assertIsDisplayed()
    }

    @Test
    fun articleCard_favoriteButton_whenFavorite_showsCorrectIcon() {
        // When
        composeTestRule.setContent {
            SpaceNewsTheme {
                ArticleCard(
                    title = "Test Baslik",
                    summary = "Test ozet",
                    imageUrl = "https://test.com/image.jpg",
                    newsSite = "Test Site",
                    publishedAt = "2 saat once",
                    isFavorite = true,
                    onClick = {},
                    onFavoriteClick = {}
                )
            }
        }

        // Then
        composeTestRule.onNodeWithContentDescription("Favorilerden cikar").assertIsDisplayed()
    }

    @Test
    fun articleCard_onClick_callsCallback() {
        // Given
        var clicked = false

        // When
        composeTestRule.setContent {
            SpaceNewsTheme {
                ArticleCard(
                    title = "Test Baslik",
                    summary = "Test ozet",
                    imageUrl = "https://test.com/image.jpg",
                    newsSite = "Test Site",
                    publishedAt = "2 saat once",
                    isFavorite = false,
                    onClick = { clicked = true },
                    onFavoriteClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Test Baslik").performClick()

        // Then
        assert(clicked)
    }
}
