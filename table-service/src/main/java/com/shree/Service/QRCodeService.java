package com.shree.Service;

import com.google.zxing.WriterException;

public interface QRCodeService {

    byte[] generateQRCode(String content, int width, int height) throws WriterException;


}
