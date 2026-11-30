package com.shree.Service;

import com.shree.DTO.TableRequest;
import com.shree.DTO.TableResponse;

import java.util.List;

public interface TableService {
    TableResponse createTable(TableRequest request);

    List<TableResponse> getAllTables();

    TableResponse getTableById(Long id);

    TableResponse updateTable(Long id, TableRequest request);

    void deleteTable(Long id);



}
