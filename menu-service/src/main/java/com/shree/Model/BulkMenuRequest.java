package com.shree.Model;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class BulkMenuRequest {

    @NotEmpty(message = "Product IDs cannot be empty")
    private List<@NotNull(message = "Product ID cannot be null") Long> productIds;

    private Integer startingDisplayOrder = 0;



}
