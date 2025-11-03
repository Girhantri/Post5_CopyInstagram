package com.example.posttest5

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PostViewModel(application: Application) : AndroidViewModel(application) {
    private val postDao = AppDatabase.getDatabase(application).postDao()
    val allPosts: LiveData<List<PostEntity>> = postDao.getAllPosts()

    fun insert(post: PostEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            postDao.insert(post)
        }
    }

    fun delete(post: PostEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            postDao.delete(post)
        }
    }

    fun update(post: PostEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            postDao.update(post)
        }
    }
}
