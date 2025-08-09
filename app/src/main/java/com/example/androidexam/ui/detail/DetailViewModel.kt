package com.example.androidexam.ui.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidexam.App
import com.example.androidexam.data.ItemDetail
import com.example.androidexam.util.Resource
import kotlinx.coroutines.launch

class DetailViewModel : ViewModel() {
    
    private val repository = App.instance.repository
    
    private val _itemDetailState = MutableLiveData<Resource<ItemDetail>>()
    val itemDetailState: LiveData<Resource<ItemDetail>> = _itemDetailState
    
    fun loadItemDetail(id: Int) {
        viewModelScope.launch {
            _itemDetailState.value = Resource.Loading()
            val result = repository.getItemDetail(id)
            _itemDetailState.value = result
        }
    }
    
    fun toggleFavorite(id: Int, currentState: Boolean) {
        viewModelScope.launch {
            repository.updateItemFavoriteStatus(id, !currentState)
            
            // Update the live data state
            val currentDetail = _itemDetailState.value?.data
            if (currentDetail != null) {
                val updatedDetail = currentDetail.copy(isFavorite = !currentState)
                _itemDetailState.value = Resource.Success(updatedDetail)
            }
        }
    }
}
