package com.shree.Service;

import com.shree.DTO.MenuResponseDTO;
import com.shree.Model.AdminMenuSummaryDTO;

import java.math.BigDecimal;
import java.util.List;

public interface MenuService {

    // Get all visible menu items
    List<MenuResponseDTO> getAllMenuItems();

    // Get visible menu items by category
    List<MenuResponseDTO> getMenuItemsByCategory(Long categoryId);

    // Get a particular menu item
    MenuResponseDTO getMenuItemById(Long menuItemId);

    List<MenuResponseDTO> searchMenuItems(
            String name,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean available
    );

    // Add a product to the menu
    MenuResponseDTO addMenuItem(
            Long productId,
            Integer displayOrder,
            String token
    );


    List<MenuResponseDTO> getMenuItemsSortedAndPaginated(
            String sortBy,
            String direction,
            int page,
            int size
    );

    List<MenuResponseDTO> addMultipleMenuItems(
            List<Long> productIds,
            Integer startingDisplayOrder,
            String token
    );


    // Change menu item visibility
    MenuResponseDTO updateVisibility(Long menuItemId, Boolean visible);

    // Change menu item display order
    MenuResponseDTO updateDisplayOrder(Long menuItemId, Integer displayOrder);

    AdminMenuSummaryDTO getAdminMenuSummary();

    // Remove a menu item
    void deleteMenuItem(Long menuItemId);
}
