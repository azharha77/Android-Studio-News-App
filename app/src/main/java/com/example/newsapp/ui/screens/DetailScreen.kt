package com.example.newsapp.ui.screens

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.newsapp.data.model.Article
import com.example.newsapp.viewmodel.NewsViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    article: Article?,
    url: String,
    viewModel: NewsViewModel,
    onBackClick: () -> Unit
) {
    val bookmarkedUrls by viewModel.bookmarkedUrls.collectAsState()
    val isBookmarked = bookmarkedUrls.contains(url)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Article Detail") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            if (article != null) {
                FloatingActionButton(
                    onClick = {
                        viewModel.toggleBookmark(article)
                        scope.launch {
                            val message =
                                if (isBookmarked)
                                    "Removed from bookmarks"
                                else
                                    "Saved to bookmarks"
                            snackbarHostState.showSnackbar(message)
                        }
                    }
                ) {
                    Icon(
                        imageVector =
                            if (isBookmarked)
                                Icons.Default.Bookmark
                            else
                                Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark"
                    )
                }
            }
        }
    ) { paddingValues ->
        AndroidView(
            modifier = Modifier.padding(paddingValues),
            factory = { context ->
                WebView(context).apply {
                    webViewClient = WebViewClient()
                    loadUrl(url)
                }
            }
        )
    }
}