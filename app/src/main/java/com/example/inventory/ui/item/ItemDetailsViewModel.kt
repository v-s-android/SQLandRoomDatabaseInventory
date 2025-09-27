/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.inventory.ui.item

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inventory.data.ItemsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch


/**
 * UI state for ItemDetailsScreen : which stores the data related to an Item
 */
data class ItemDetailsUiState(
    val outOfStock: Boolean = true,
    val itemDetails: ItemDetails = ItemDetails()
)

/**
 * ViewModel to retrieve, update and delete an item from the [ItemsRepository]'s data source.
 */
class ItemDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val itemsRepository: ItemsRepository
) : ViewModel() {

    private val itemId: Int = checkNotNull(savedStateHandle[ItemDetailsDestination.itemIdArg])

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }

    // Getting the details of single item through StateFlow
    val uiState: StateFlow<ItemDetailsUiState> =
        itemsRepository.getItemStream(itemId).filterNotNull().map {
            // Retrieve the data from the item repository and map it to ItemDetailsUiState using the extension function toItemDetails().
            // See ItemEntryViewModel for toItemDetails declaration
            // set outOfStock value based on the it.quantity in the map transformation.
                ItemDetailsUiState(outOfStock = it.quantity <= 0 , itemDetails = it.toItemDetails())
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = ItemDetailsUiState()
            )

    fun reduceQuantityByOne() {
        // start a coroutine with viewModelScope.launch{}.
        viewModelScope.launch {
            // You must run database operations inside a coroutine.
            val currentItem = uiState.value.itemDetails.toItem()
            /*
            The uiState.value is of the type ItemUiState. You convert it to the Item entity type with the extension function toItem().
             */
            /* Here we are only reducing the quantity of an Item by 1 and updating it to the database through itemsRepository
            Call updateItem() on itemsRepository and pass in the updated currentItem.
             **Use copy() to update the quantity**
             */
            if(currentItem.quantity > 0){
                itemsRepository.updateItem(currentItem.copy(quantity = currentItem.quantity - 1))
            }
        }
    }

    suspend fun deleteItem(){
        // In this function, you convert the uiState from itemDetails type to Item entity type using the toItem() extension function.
        itemsRepository.deleteItem(uiState.value.itemDetails.toItem())
    }
}
