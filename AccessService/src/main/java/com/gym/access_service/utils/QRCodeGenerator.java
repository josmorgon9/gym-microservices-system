package com.gym.access_service.utils;

import java.io.ByteArrayOutputStream;
import java.util.Base64;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

public class QRCodeGenerator {

	public static String generateQRBase64(String text) throws Exception {
		QRCodeWriter qrCodeWriter = new QRCodeWriter();

		// Creación de la matriz de bits (250x250 píxeles)
		BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, 250, 250);

		// Convertimos la matriz a un flujo de bytes PNG
		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
		MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);

		// Lo codificamos en Base64 para que viaje como String
		return Base64.getEncoder().encodeToString(outputStream.toByteArray());
	}

}
