package com.example.androidexam.ui.list

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidexam.App
import com.example.androidexam.data.Item
import com.example.androidexam.util.Resource
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ListViewModel : ViewModel() {
    
    private val repository = App.instance.repository
    
    private val _itemsState = MutableLiveData<Resource<List<Item>>>()
    val itemsState: LiveData<Resource<List<Item>>> = _itemsState
    
    init {
        loadItems()
    }
    
    fun loadItems() {
        viewModelScope.launch {
            repository.getItems().collectLatest { result ->
                _itemsState.value = result
            }
        }
    }
    
    fun toggleFavorite(item: Item) {
        viewModelScope.launch {
            repository.updateItemFavoriteStatus(item.id, !item.isFavorite)
        }
    }
}
