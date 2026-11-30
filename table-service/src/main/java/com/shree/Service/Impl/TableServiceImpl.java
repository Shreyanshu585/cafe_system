package com.shree.Service.Impl;

import com.shree.DTO.TableRequest;
import com.shree.DTO.TableResponse;
import com.shree.Model.CafeTable;
import com.shree.Model.TableStatus;
import com.shree.Repository.TableRepository;
import com.shree.Service.QRCodeService;
import com.shree.Service.TableService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
@RequiredArgsConstructor
public class TableServiceImpl implements TableService {
    private final TableRepository tableRepository;
    private  final QRCodeService qrCodeService;


    @Value("${app.frontend.base-url}")
    private String frontendBaseUrl;
    @Override
    public TableResponse createTable(TableRequest request) {
        CafeTable cafeTable = CafeTable.builder()
                .tableNumber(request.getTableNumber())
                .status(TableStatus.AVAILABLE)
                .build();

        CafeTable savedTable = tableRepository.save(cafeTable);

        String tableUrl = frontendBaseUrl
                + "/menu?table=" + savedTable.getId();

        savedTable.setQrCode(tableUrl);

        CafeTable updatedTable = tableRepository.save(savedTable);

        return toDto(updatedTable);
    }

    @Override
    public List<TableResponse> getAllTables() {
        return tableRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public TableResponse getTableById(Long id) {
        CafeTable cafeTable = tableRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Table not found"));
        return toDto(cafeTable);
    }

    @Override
    @Transactional
    public TableResponse updateTable(Long id, TableRequest request) {
        CafeTable cafeTable = tableRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Table not found"));
        if (!cafeTable.getTableNumber().equals(request.getTableNumber())
                && tableRepository.existsByTableNumber(request.getTableNumber())) {
            throw new RuntimeException("Table number already exists");
        }

        cafeTable.setTableNumber(request.getTableNumber());
        return toDto(tableRepository.save(cafeTable));
    }

    @Override
    public void deleteTable(Long id) {
        CafeTable cafeTable = tableRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Table not found"));

        if (cafeTable.getStatus() == TableStatus.OCCUPIED) {
            throw new RuntimeException("Cannot delete occupied table");
        }
        tableRepository.delete(cafeTable);
    }

    private TableResponse toDto(CafeTable cafeTable) {

        return TableResponse.builder()
                .id(cafeTable.getId())
                .tableNumber(cafeTable.getTableNumber())
                .qrCode(cafeTable.getQrCode())
                .status(cafeTable.getStatus())
                .createdAt(cafeTable.getCreatedAt())
                .build();
    }
}
