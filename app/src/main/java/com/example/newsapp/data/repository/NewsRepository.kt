package com.example.newsapp.data.repository

import com.example.newsapp.BuildConfig
import com.example.newsapp.data.api.RetrofitClient
import com.example.newsapp.data.local.BookmarkDao
import com.example.newsapp.data.local.BookmarkEntity

class NewsRepository(private val bookmarkDao: BookmarkDao) {
    private val apiKey = BuildConfig.NEWS_API_KEY

    suspend fun getNews(category: String? = null) = RetrofitClient.apiService
        .getTopHeadlines(category = category, apiKey = apiKey)

    suspend fun searchNews(query: String) = RetrofitClient.apiService
        .searchNews(query = query, apiKey = apiKey)

    fun getAllBookmarks() = bookmarkDao.getAllBookmarks()

    suspend fun insertBookmark(bookmark: BookmarkEntity) = bookmarkDao.insertBookmark(bookmark)

    suspend fun deleteBookmark(bookmark: BookmarkEntity) = bookmarkDao.deleteBookmark(bookmark)

    fun isBookmarked(url: String) = bookmarkDao.isBookmarked(url)
}