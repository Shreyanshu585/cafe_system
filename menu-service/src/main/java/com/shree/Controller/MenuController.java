package com.shree.Controller;

import com.shree.DTO.MenuResponseDTO;
import com.shree.Model.AdminMenuSummaryDTO;
import com.shree.Model.BulkMenuRequest;
import com.shree.Service.MenuService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/menu")
@Valid
public class MenuController {

    private final MenuService menuService;


    @GetMapping
    public ResponseEntity<List<MenuResponseDTO> >getAllMenuItems(){

        return ResponseEntity.ok(menuService.getAllMenuItems());
    }


    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<MenuResponseDTO>>  getMenuItemsByCategory(@PathVariable("categoryId") Long categoryId){
        return ResponseEntity.ok(menuService.getMenuItemsByCategory(categoryId));
    }

    @GetMapping("/{menuId}")
    public ResponseEntity<MenuResponseDTO> getMenuItemById(@PathVariable Long menuId){
        return  ResponseEntity.ok(menuService.getMenuItemById(menuId));
    }


    @PostMapping
    public ResponseEntity<MenuResponseDTO> addMenuItems(
            @RequestParam @Positive Long productId,
            @RequestParam(required = false, defaultValue = "0")
            @PositiveOrZero Integer displayOrder,
            @RequestHeader("Authorization") String authorizationHeader) {

        // Validate Authorization header
        if (authorizationHeader == null ||
                !authorizationHeader.startsWith("Bearer ")) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid Authorization header"
            );
        }

        // Extract JWT token
        String token = authorizationHeader.substring(7).trim();
        System.out.println("Menu Controller received JWT: " +
                (!token.isBlank()));

        MenuResponseDTO response =
                menuService.addMenuItem(productId, displayOrder, token);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{menuItemId}/visibility")
    public ResponseEntity<MenuResponseDTO> updateVisibility(
            @PathVariable @Positive  Long menuItemId,
            @RequestParam @NotNull Boolean visible) {

        return ResponseEntity.ok(
                menuService.updateVisibility(menuItemId, visible));
    }

    @PutMapping("/{menuItemId}/display-order")
    public ResponseEntity<MenuResponseDTO> updateDisplayOrder(
            @PathVariable @Positive Long menuItemId,
            @RequestParam @PositiveOrZero Integer displayOrder) {

        return ResponseEntity.ok(
                menuService.updateDisplayOrder(menuItemId, displayOrder));
    }

    @DeleteMapping("/{menuItemId}")
    public ResponseEntity<String> deleteMenuItem(
            @PathVariable Long menuItemId) {

        menuService.deleteMenuItem(menuItemId);

        return ResponseEntity.ok("Menu item deleted successfully");
    }

    @PostMapping("/bulk")
    public ResponseEntity<List<MenuResponseDTO>> addMultipleMenuItems(
            @Valid @RequestBody BulkMenuRequest request,
            @RequestHeader("Authorization") String authorizationHeader) {

        if (authorizationHeader == null ||
                !authorizationHeader.startsWith("Bearer ")) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid Authorization header"
            );
        }

        String token = authorizationHeader.substring(7).trim();

        List<MenuResponseDTO> response =
                menuService.addMultipleMenuItems(
                        request.getProductIds(),
                        request.getStartingDisplayOrder(),
                        token
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @GetMapping("/search")
    public ResponseEntity<List<MenuResponseDTO>> searchMenuItems(

            @RequestParam(required = false) String name,

            @RequestParam(required = false) BigDecimal minPrice,

            @RequestParam(required = false) BigDecimal maxPrice,

            @RequestParam(required = false) Boolean available) {

        List<MenuResponseDTO> response =
                menuService.searchMenuItems(
                        name,
                        minPrice,
                        maxPrice,
                        available
                );

        return ResponseEntity.ok(response);
    }


    @GetMapping("/sorted")
    public ResponseEntity<List<MenuResponseDTO>> getMenuItemsSortedAndPaginated(

            @RequestParam(defaultValue = "price") String sortBy,

            @RequestParam(defaultValue = "asc") String direction,

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "5") int size) {

        List<MenuResponseDTO> response =
                menuService.getMenuItemsSortedAndPaginated(
                        sortBy,
                        direction,
                        page,
                        size
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/admin/overview")
    public ResponseEntity<AdminMenuSummaryDTO> getAdminMenuSummary() {

        return ResponseEntity.ok(
                menuService.getAdminMenuSummary()
        );
    }



}
