package model;

/** Model for SQL table ItemImages (link table, composite primary key: ItemID + AttachmentID). */
public final class ItemImage {
    private int itemID;
    private int attachmentID;

    public ItemImage() {}

    public ItemImage(int itemID, int attachmentID) {
        setItemID(itemID);
        setAttachmentID(attachmentID);
    }

    public int getItemID() { return itemID; }
    public void setItemID(int value) { this.itemID = Validate.positive("ItemID", value); }

    public int getAttachmentID() { return attachmentID; }
    public void setAttachmentID(int value) { this.attachmentID = Validate.positive("AttachmentID", value); }

    @Override
    public String toString() { return "ItemImage{itemID=" + itemID + ", attachmentID=" + attachmentID + "}"; }
}
