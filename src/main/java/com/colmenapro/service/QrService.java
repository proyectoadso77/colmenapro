package com.colmenapro.service;

import java.io.ByteArrayOutputStream;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

/**
 * Genera imágenes de código QR con la librería ZXing. El QR de cada lote lleva a
 * la página pública de origen (/origen/{codigo}).
 */
@Service
public class QrService {

    /**
     * Dibuja un código QR en formato PNG.
     *
     * @param texto texto o URL que guarda el QR
     * @param lado  ancho y alto de la imagen, en píxeles
     * @return los bytes de la imagen PNG
     * @throws NegocioException si el QR no se puede generar
     */
    public byte[] png(String texto, int lado) {
        try {
            Map<EncodeHintType, Object> pistas = Map.of(
                    EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M,
                    EncodeHintType.MARGIN, 1);
            BitMatrix matriz = new QRCodeWriter().encode(texto, BarcodeFormat.QR_CODE, lado, lado, pistas);
            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matriz, "PNG", salida);
            return salida.toByteArray();
        } catch (Exception e) {
            throw new NegocioException("No se pudo generar el código QR.");
        }
    }
}
