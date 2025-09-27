package com.example.inventory.ui.item

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inventory.data.ItemsRepository
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * ViewModel to retrieve and update an item from the [ItemsRepository]'s data source.
 */
class ItemEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val itemsRepository : ItemsRepository
) : ViewModel() {

    /**
     * Holds current item ui state
     */
    var itemUiState by mutableStateOf(ItemUiState())
        private set

    private val itemId: Int = checkNotNull(savedStateHandle[ItemEditDestination.itemIdArg])

    private fun validateInput(uiState: ItemDetails = itemUiState.itemDetails): Boolean {
        return with(uiState) {
            name.isNotBlank() && price.isNotBlank() && quantity.isNotBlank()
        }
    }

    init {
        viewModelScope.launch {
            // retrieve the entity details with itemsRepository.getItemStream(itemId)
            itemUiState = itemsRepository.getItemStream(itemId)
                .filterNotNull()
                .first()
                .toItemUiState(true)
            /*
            In this launch block, you add a filter to return a flow that only contains values that are not null.
             With toItemUiState(), you convert the item entity to ItemUiState.
              You pass the actionEnabled value as true to enable the Save button.
             */
        }
    }

    fun updateUiState( itemDetails: ItemDetails ){
        /*
        In this function, you assign the passed in itemDetails to the itemUiState and update the isEntryValid value.
        The app enables the Save button if itemDetails is true.
         You set this value to true only if the input that the user enters is valid.
         */
        itemUiState = ItemUiState(itemDetails = itemDetails, isEntryValid = validateInput(itemDetails))
    }

    suspend fun updateItem() {

        if(validateInput(itemUiState.itemDetails)){
            /*
            Make a call to the updateItem() function on the itemsRepository,
             passing in the itemUiState.itemDetails.toItem(). Entities that can be added to the Room database
              need to be of the type Item
             */
            itemsRepository.updateItem(itemUiState.itemDetails.toItem())
        }

    }

}
