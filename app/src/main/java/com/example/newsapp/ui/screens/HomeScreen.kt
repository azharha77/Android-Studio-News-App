package com.example.newsapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.newsapp.data.model.Article
import com.example.newsapp.ui.NewsUiState
import com.example.newsapp.ui.components.HeroNewsCard
import com.example.newsapp.ui.components.NewsCard
import com.example.newsapp.ui.components.NewsCardSkeleton
import com.example.newsapp.viewmodel.NewsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: NewsViewModel,
    onSearchClick: () -> Unit,
    onDetailClick: (Article) -> Unit,
) {
    val state by viewModel.homeUiState.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val bookmarkedUrls by viewModel.bookmarkedUrls.collectAsState()

    val categories = listOf(
        "All" to null,
        "Business" to "business",
        "Entertainment" to "entertainment",
        "General" to "general",
        "Health" to "health",
        "Science" to "science",
        "Sports" to "sports",
        "Technology" to "technology"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(MaterialTheme.colorScheme.primary)
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 24.dp, vertical = 32.dp)
            ) {
                Text(
                    "Good Morning",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Text(
                    "Today's News",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 140.dp),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clickable { onSearchClick() },
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Search News",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { (name, value) ->
                        FilterChip(
                            selected = selectedCategory == value,
                            onClick = { viewModel.onCategorySelected(value) },
                            label = { Text(name) }
                        )
                    }
                }

                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = { viewModel.refreshHomeNews() },
                    modifier = Modifier.fillMaxSize()
                ) {
                    when (state) {
                        is NewsUiState.Loading -> {
                            LazyColumn {
                                items(5) {
                                    NewsCardSkeleton()
                                }
                            }
                        }
                        is NewsUiState.Success -> {
                            val articles = (state as NewsUiState.Success).articles
                            LazyColumn(modifier = Modifier.fillMaxSize()) {
                                if (articles.isNotEmpty()) {
                                    item {
                                        SectionHeader("Breaking News")
                                    }
                                    item {
                                        val heroArticle = articles.first()
                                        HeroNewsCard(
                                            article = heroArticle,
                                            isBookmarked = bookmarkedUrls.contains(heroArticle.url),
                                            onBookmarkClick = { viewModel.toggleBookmark(heroArticle) }
                                        ) {
                                            onDetailClick(heroArticle)
                                        }
                                    }
                                    if (articles.size > 1) {
                                        item {
                                            SectionHeader("Latest Stories")
                                        }
                                        items(articles.drop(1)) { article ->
                                            NewsCard(
                                                article = article,
                                                isBookmarked = bookmarkedUrls.contains(article.url),
                                                onBookmarkClick = { viewModel.toggleBookmark(article) }
                                            ) {
                                                onDetailClick(article)
                                            }
                                        }
                                    }
                                } else {
                                    item {
                                        Box(
                                            modifier = Modifier.fillParentMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("No articles found in this category.")
                                        }
                                    }
                                }
                            }
                        }
                        is NewsUiState.Error -> {
                            val error = state as NewsUiState.Error
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(error.message, modifier = Modifier.padding(16.dp))
                                Button(onClick = { viewModel.loadHomeNews() }) {
                                    Text("Retry")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        HorizontalDivider(
            modifier = Modifier
                .padding(top = 4.dp)
                .width(40.dp),
            thickness = 3.dp,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
