package com.shree.Controller;

import com.shree.DTO.TableRequest;
import com.shree.DTO.TableResponse;
import com.shree.Service.TableService;
import com.shree.Service.TableSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/tables")
public class TableController {

    private final TableService tableService;

    @PostMapping
    public ResponseEntity<TableResponse> createTable(@RequestBody TableRequest request){
        return new ResponseEntity<>(tableService.createTable(request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<TableResponse>> getAllTables(){
        return ResponseEntity.ok(tableService.getAllTables());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TableResponse> getTableById(@PathVariable Long id){
        return ResponseEntity.ok(tableService.getTableById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TableResponse> updateTable(@PathVariable Long id , @RequestBody TableRequest request){
        return ResponseEntity.ok(tableService.updateTable(id,request));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTable(
            @PathVariable Long id) {

        tableService.deleteTable(id);

        return ResponseEntity.ok(
                "Table deleted successfully");
    }



}
