package com.shree.Model;

import com.shree.DTO.MenuResponseDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminMenuSummaryDTO {

    private Long totalMenuItems;

    private Long visibleMenuItems;

    private Long hiddenMenuItems;

    private List<MenuResponseDTO> allMenuItems;

    private Map<Long, List<MenuResponseDTO>> itemsByCategory;
}