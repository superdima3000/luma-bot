package org.example.node.service;

import org.example.commonjpa.entity.dto.ActionDraftCreateDto;
import org.example.commonjpa.entity.dto.ItemDraftCreateDto;
import org.example.http.model.ItemModel;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

import java.util.List;

public interface MenuService {
    void showBrandsList(Long chatId, Integer messageId);
    void showCategoriesList(Long chatId, Integer messageId);
    void showItemsList(Long chatId, Integer messageId, Integer page, String source, String sourceId);

    void showItemsList(List<ItemModel> items, Long chatId, Integer messageId, Integer page, String source, String sourceId);

    void showMainMenu(Long chatId, Integer messageId, boolean isAdmin);
    void tryDeletingMediaGroup(Long chatId, Long itemId);
    void showAdminMenu(Long chatId, Integer messageId);
    void showItemsForName(Long chatId, Integer messageId, String text);
    void showItemEditMenu(Long chatId, ItemDraftCreateDto draft);
    void showEditSizeMenu(Long chatId, ItemDraftCreateDto draft);
    void showEditSizeRemoveMenu(Long chatId, ItemDraftCreateDto draft);
    void showItemEditImagesMenu(Long chatId, ItemDraftCreateDto draft);
    void showEditImagesRemoveMenu(Long chatId, ItemDraftCreateDto draft);
    void showAllItems(Long chatId, Integer messageId);
    void chooseMainImageMenu(Long chatId, ItemDraftCreateDto draft);
    void showActionsList(Long chatId, Integer messageId);
    void showActionsMenu(Long chatId, Integer messageId);
    void showActionsListForDeletion(Long chatId, Integer messageId);
    void createActionDeleteKeyboard(Long chatId, Long actionId, String text);
    void showActionsListForEditing(Long chatId, Integer messageId);
    void showActionEditMenu(Long chatId, ActionDraftCreateDto draft);

    void showAddActionImageMenu(Long chatId);

    void showCart(Long chatId, Integer messageId, Long userId);

    void showAddToCartMenu(Long chatId, Integer messageId, Long userId, String productName, String sizes, Long productId, String source);

    void showCartList(Long chatId, Integer messageId, Long userId);

    void showStatsMenu(Long chatId, Integer messageId);

    void showSizes(Long chatId, Integer messageId);
}
