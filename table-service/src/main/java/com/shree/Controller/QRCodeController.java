package com.shree.Controller;

import com.google.zxing.WriterException;
import com.shree.Model.CafeTable;
import com.shree.Repository.TableRepository;
import com.shree.Service.QRCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tables")
@RequiredArgsConstructor
public class QRCodeController {

    private final TableRepository tableRepository;
    private final QRCodeService qrCodeService;

    @GetMapping("/{tableId}/qrcode")
    public ResponseEntity<byte[]>generateQRCode(@PathVariable Long tableId) throws WriterException {
        CafeTable cafeTable = tableRepository.findById(tableId)
                .orElseThrow(()-> new RuntimeException("Table not Found"));


        String tableUrl = cafeTable.getQrCode();

        if(tableUrl == null || tableUrl.isBlank()){
            throw new RuntimeException("QR Code URL not configured");

        }
        byte[] qrImage = qrCodeService.generateQRCode(tableUrl,300,300);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=table-" + cafeTable.getTableNumber() + "-qr.png")
                .contentType(MediaType.IMAGE_PNG)
                .body(qrImage);


    }


}
