package com.shree.Service.Impl;

import com.shree.Client.CategoryClient;
import com.shree.Client.ProductClient;
import com.shree.DTO.MenuResponseDTO;
import com.shree.Exception.BadRequestException;
import com.shree.Exception.ResourceNotFoundException;
import com.shree.Model.AdminMenuSummaryDTO;
import com.shree.Model.MenuItem;
import com.shree.Repository.MenuRepository;
import com.shree.Service.MenuService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;


import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class MenuServiceImpl implements MenuService {
 private final MenuRepository menuRepository;
 private  final ProductClient productClient;
    private final CategoryClient categoryClient;

    @Override
    public List<MenuResponseDTO> getAllMenuItems() {
        return menuRepository.findByVisibleTrueOrderByDisplayOrderAsc()
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public List<MenuResponseDTO> getMenuItemsByCategory(Long categoryId) {
        return menuRepository.findByCategoryIdOrderByDisplayOrderAsc(categoryId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public MenuResponseDTO getMenuItemById(Long menuItemId) {

        MenuItem menuItem = menuRepository.findById(menuItemId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Menu item not found"));
        return toDto(menuItem);
    }

    @Override
    public List<MenuResponseDTO> searchMenuItems(String name, BigDecimal minPrice, BigDecimal maxPrice, Boolean available) {
        return menuRepository.findByVisibleTrueOrderByDisplayOrderAsc()
                .stream()
                .map(this::toDto)
                .filter(item ->
                        name == null || name.isBlank() ||
                                item.getProductName().toLowerCase()
                                        .contains(name.toLowerCase())
                )
                .filter(item ->
                        minPrice == null ||
                                item.getPrice().compareTo(minPrice) >= 0
                )
                .filter(item ->
                        maxPrice == null ||
                                item.getPrice().compareTo(maxPrice) <= 0
                )
                .filter(item ->
                        available == null ||
                                item.getAvailable().equals(available)
                )
                .toList();
    }


    @Override
    @Transactional
    public MenuResponseDTO addMenuItem(
            Long productId,
            Integer displayOrder,
            String token) {

        if (menuRepository.existsByProductId(productId)) {
            throw new BadRequestException("Product already exists in menu");
        }

        // Fetch product with JWT token
        JsonNode product = productClient.getProductById(productId, token);

        if (product == null || product.isEmpty()) {
            throw new ResourceNotFoundException("Product not found");
        }

        if (!product.path("active").asBoolean(false)
                || !product.path("available").asBoolean(false)) {
            throw new BadRequestException("Product is inactive or unavailable");
        }

        Long categoryId = product.path("categoryId").asLong();

        // Fetch category with JWT token
        JsonNode category = categoryClient.getCategoryById(categoryId, token);

        if (category == null || category.isEmpty()) {
            throw new ResourceNotFoundException("Category not found");
        }

        if (!category.path("active").asBoolean(false)) {
            throw new BadRequestException("Category is inactive");
        }

        MenuItem menuItem = MenuItem.builder()
                .productId(productId)
                .categoryId(categoryId)
                .displayOrder(displayOrder == null ? 0 : displayOrder)
                .visible(true)
                .build();

        MenuItem savedItem = menuRepository.save(menuItem);

        return toDto(savedItem, product);
    }

    @Override
    public List<MenuResponseDTO> getMenuItemsSortedAndPaginated(String sortBy, String direction, int page, int size) {

        if (page < 0 || size <= 0) {
            throw new BadRequestException(
                    "Page must be 0 or greater and size must be greater than 0"
            );
        }

        Comparator<MenuResponseDTO> comparator;

        if ("price".equalsIgnoreCase(sortBy)) {
            comparator = Comparator.comparing(MenuResponseDTO::getPrice);
        } else if ("name".equalsIgnoreCase(sortBy)) {
            comparator = Comparator.comparing(
                    MenuResponseDTO::getProductName,
                    String.CASE_INSENSITIVE_ORDER
            );
        } else {
            throw new BadRequestException(
                    "Invalid sortBy. Use price or name"
            );
        }

        if ("desc".equalsIgnoreCase(direction)) {
            comparator = comparator.reversed();
        } else if (!"asc".equalsIgnoreCase(direction)) {
            throw new BadRequestException(
                    "Invalid direction. Use asc or desc"
            );
        }

        return menuRepository.findByVisibleTrueOrderByDisplayOrderAsc()
                .stream()
                .map(this::toDto)
                .sorted(comparator)
                .skip((long) page * size)
                .limit(size)
                .toList();
    }

    @Override
    public AdminMenuSummaryDTO getAdminMenuSummary() {

        // Get all menu items including hidden items
        List<MenuItem> menuItems =
                menuRepository.findAllByOrderByCreatedAtDesc();

        // Convert entities into response DTOs
        List<MenuResponseDTO> allItems = menuItems.stream()
                .map(this::toDto)
                .toList();

        // Group menu items by category
        Map<Long, List<MenuResponseDTO>> categoryWiseItems =
                allItems.stream()
                        .collect(Collectors.groupingBy(
                                MenuResponseDTO::getCategoryId
                        ));

        // Return admin dashboard summary
        return AdminMenuSummaryDTO.builder()
                .totalMenuItems(menuRepository.count())
                .visibleMenuItems(menuRepository.countByVisibleTrue())
                .hiddenMenuItems(menuRepository.countByVisibleFalse())
                .allMenuItems(allItems)
                .itemsByCategory(categoryWiseItems)
                .build();
    }

    @Override
    public List<MenuResponseDTO> addMultipleMenuItems(List<Long> productIds, Integer startingDisplayOrder, String token) {
        int displayOrder = startingDisplayOrder == null
                ? 0
                : startingDisplayOrder;

        List<MenuResponseDTO> addedItems = new ArrayList<>();

        for (Long productId : productIds) {

            MenuResponseDTO menuItem = addMenuItem(
                    productId,
                    displayOrder,
                    token
            );

            addedItems.add(menuItem);

            displayOrder++;
        }

        return addedItems;
    }

    @Override
    @Transactional
    public MenuResponseDTO updateVisibility(Long menuItemId, Boolean visible) {
        MenuItem menuItem = menuRepository.findById(menuItemId)
                .orElseThrow(() ->
                new ResourceNotFoundException("Menu item not found"));
        menuItem.setVisible(visible);

        return toDto(menuRepository.save(menuItem));
    }

    @Override
    @Transactional
    public MenuResponseDTO updateDisplayOrder(Long menuItemId, Integer displayOrder) {

        MenuItem menuItem = menuRepository.findById(menuItemId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Menu item not found"));

        menuItem.setDisplayOrder(displayOrder);

        return toDto(menuRepository.save(menuItem));

    }

    @Override
    @Transactional
    public void deleteMenuItem(Long menuItemId) {
        MenuItem menuItem = menuRepository.findById(menuItemId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Menu item not found"));

        menuRepository.delete(menuItem);
    }


    private MenuResponseDTO toDto(MenuItem menuItem, JsonNode product) {

        return MenuResponseDTO.builder()
                .menuItemId(menuItem.getId())
                .productId(menuItem.getProductId())
                .categoryId(menuItem.getCategoryId())
                .displayOrder(menuItem.getDisplayOrder())
                .visible(menuItem.getVisible())
                .productName(product.path("name").asText())
                .description(product.path("description").asText())
                .price(product.path("price").decimalValue())
                .imageURL(product.path("imageURL").asText())
                .available(product.path("available").asBoolean())
                .active(product.path("active").asBoolean())
                .build();
    }



    private MenuResponseDTO toDto(MenuItem menuItem) {

        JsonNode product = productClient.getProductById(
                menuItem.getProductId());

        return toDto(menuItem, product);
    }

}
