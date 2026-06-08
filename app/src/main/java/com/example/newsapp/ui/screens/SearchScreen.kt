package com.example.newsapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.newsapp.data.model.Article
import com.example.newsapp.ui.NewsUiState
import com.example.newsapp.ui.components.NewsCard
import com.example.newsapp.ui.components.NewsCardSkeleton
import com.example.newsapp.viewmodel.NewsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: NewsViewModel,
    onArticleClick: (Article) -> Unit,
    onBackClick: () -> Unit,
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val uiState by viewModel.searchUiState.collectAsState()
    val bookmarkedUrls by viewModel.bookmarkedUrls.collectAsState()

    Scaffold { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                TextField(
                    value = searchQuery,
                    onValueChange = { viewModel.onSearchQueryChange(it) },
                    placeholder = { Text("Search news...") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                        unfocusedContainerColor = androidx.compose.ui.graphics.Color.Transparent
                    )
                )
            }

            Box(modifier = Modifier.fillMaxSize()) {
                if (searchQuery.isEmpty()) {
                    EmptySearchState()
                } else {
                    when (uiState) {
                        is NewsUiState.Loading -> {
                            LazyColumn {
                                items(5) {
                                    NewsCardSkeleton()
                                }
                            }
                        }
                        is NewsUiState.Success -> {
                            val articles = (uiState as NewsUiState.Success).articles
                            if (articles.isEmpty()) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("No results found.")
                                }
                            } else {
                                LazyColumn {
                                    items(articles) { article ->
                                        NewsCard(
                                            article = article,
                                            isBookmarked = bookmarkedUrls.contains(article.url),
                                            onBookmarkClick = { viewModel.toggleBookmark(article) }
                                        ) {
                                            onArticleClick(article)
                                        }
                                    }
                                }
                            }
                        }
                        is NewsUiState.Error -> {
                            val message = (uiState as NewsUiState.Error).message
                            Text(text = message, modifier = Modifier.padding(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptySearchState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.Search,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Search News",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Try searching for topics like Technology, Politics, or Sports.",
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
