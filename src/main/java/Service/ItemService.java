package Service;

import dao.ItemDAO;
import model.Item;

public class ItemService {

    private final ItemDAO itemDAO;
    private final TransactionManager transactionManager;
    private final ValidationService validationService;

    public ItemService(
            ItemDAO itemDAO,
            TransactionManager transactionManager,
            ValidationService validationService
    ) {
        this.itemDAO = itemDAO;
        this.transactionManager = transactionManager;
        this.validationService = validationService;
    }

    // =====================================
    // Get Item By ID
    // =====================================

    public Item getItemById(int itemID) {

        validationService.validatePositiveId(itemID, "Item ID");

        return transactionManager.execute(con ->

                itemDAO.findById(con, itemID)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Item not found."
                                )
                        )
        );
    }

    // =====================================
    // Update Item
    // =====================================

    public void updateItem(Item item) {

        validationService.validateNotNull(item, "Item");

        validationService.validatePositiveId(
                item.getItemID(),
                "Item ID"
        );

        validationService.validatePositiveId(
                item.getCategoryID(),
                "Category ID"
        );

        validationService.validateRequired(
                item.getItemName(),
                "Item Name"
        );

        validationService.validateStatus(
                item.getCurrentStatus(),
                Item.STATUSES,
                "Item Status"
        );

        transactionManager.run(con -> {

            Item existingItem = itemDAO.findById(
                    con,
                    item.getItemID()
            ).orElseThrow(() ->
                    new IllegalArgumentException("Item not found.")
            );

            itemDAO.update(con, item);
        });
    }
}