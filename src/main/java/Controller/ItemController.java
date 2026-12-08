package Controller;

import Service.ItemService;
import  model.Item;

public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    // Get Item By ID
    public Item getItemById(int itemID) {
        return itemService.getItemById(itemID);
    }

    // Update Item
    public void updateItem(Item item) {
        itemService.updateItem(item);
    }
}