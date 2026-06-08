package com.example.newsapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsapp.data.local.BookmarkEntity
import com.example.newsapp.data.model.Article
import com.example.newsapp.data.repository.NewsRepository
import com.example.newsapp.ui.NewsUiState
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class NewsViewModel(private val repository: NewsRepository) : ViewModel() {
    private val _homeUiState = MutableStateFlow<NewsUiState>(NewsUiState.Loading)
    val homeUiState = _homeUiState.asStateFlow()

    private val _searchUiState = MutableStateFlow<NewsUiState>(
        NewsUiState.Success(emptyList())
    )
    val searchUiState = _searchUiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _isRefreshing = MutableStateFlow(value = false)
    val isRefreshing = _isRefreshing.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory = _selectedCategory.asStateFlow()

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.getAllBookmarks()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val bookmarkedUrls: StateFlow<Set<String>> = bookmarks
        .map { list -> list.asSequence().map { it.url }.toSet() }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptySet())

    init {
        loadHomeNews()
    }

    fun loadHomeNews() {
        viewModelScope.launch {
            _homeUiState.value = NewsUiState.Loading
            try {
                val response = repository.getNews(_selectedCategory.value)
                _homeUiState.value = NewsUiState.Success(response.articles)
            } catch (e: Exception) {
                _homeUiState.value = NewsUiState.Error(e.message ?: "Unknown Error")
            }
        }
    }

    fun refreshHomeNews() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                val response = repository.getNews(_selectedCategory.value)
                _homeUiState.value = NewsUiState.Success(response.articles)
            } catch (e: Exception) {
                _homeUiState.value = NewsUiState.Error(e.message ?: "Unknown Error")
            }
            _isRefreshing.value = false
        }
    }

    fun onCategorySelected(category: String?) {
        _selectedCategory.value = category
        loadHomeNews()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        if (query.isEmpty()) {
            _searchUiState.value = NewsUiState.Success(emptyList())
        } else {
            viewModelScope.launch {
                _searchUiState.value = NewsUiState.Loading
                try {
                    val response = repository.searchNews(query)
                    _searchUiState.value = NewsUiState.Success(response.articles)
                } catch (e: Exception) {
                    _searchUiState.value = NewsUiState.Error(e.message ?: "Unknown Error")
                }
            }
        }
    }

    fun toggleBookmark(article: Article) {
        viewModelScope.launch {
            val isBookmarked = repository.isBookmarked(article.url).first()
            if (isBookmarked) {
                repository.deleteBookmark(article.toBookmarkEntity())
            } else {
                repository.insertBookmark(article.toBookmarkEntity())
            }
        }
    }

    fun removeBookmark(bookmark: BookmarkEntity) {
        viewModelScope.launch {
            repository.deleteBookmark(bookmark)
        }
    }

    private fun Article.toBookmarkEntity() = BookmarkEntity(
        url = url,
        title = title,
        description = description,
        content = content,
        author = author,
        urlToImage = urlToImage,
        publishedAt = publishedAt,
    )
    
    fun BookmarkEntity.toArticle() = Article(
        url = url,
        title = title,
        description = description,
        content = content,
        author = author,
        urlToImage = urlToImage,
        publishedAt = publishedAt,
    )
}
