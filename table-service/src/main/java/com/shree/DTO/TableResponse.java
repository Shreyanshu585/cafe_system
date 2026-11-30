package com.shree.DTO;

import com.shree.Model.TableStatus;
import jdk.jshell.Snippet;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class TableResponse {

    private Long id;

    private String tableNumber;

    private String qrCode;

    private TableStatus status;

    private LocalDateTime createdAt;


}
