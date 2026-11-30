package com.moderninha.photoprint.util;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;

public class ImageProcessor {

    // A bobina térmica de 58mm da PAX A930 tem exatamente 384 pontos de largura
    public static final int PRINTER_WIDTH_DOTS = 384;

    /**
     * Redimensiona e aplica Floyd-Steinberg Dithering para transformar
     * qualquer foto da galeria em um bitmap monocromático nítido para impressão térmica.
     *
     * @param original      Foto selecionada
     * @param targetWidth   Largura da impressora (384px)
     * @param contrast      Ajuste de contraste (1.0f = normal, 1.2f = alto contraste)
     * @param brightness    Ajuste de brilho (-50 a 50)
     * @param invert        Se true, inverte preto e branco
     * @return Bitmap preto e branco pronto para a impressora PAX
     */
    public static Bitmap processForThermalPrinter(Bitmap original, int targetWidth, float contrast, float brightness, boolean invert) {
        if (original == null) return null;

        // 1. Calcula proporção para manter aspect ratio
        int origW = original.getWidth();
        int origH = original.getHeight();
        int targetHeight = (int) ((float) origH * ((float) targetWidth / (float) origW));

        // 2. Redimensiona com filtro bilinear
        Bitmap scaled = Bitmap.createScaledBitmap(original, targetWidth, targetHeight, true);

        // 3. Aplica ajuste de contraste/brilho e converte para tons de cinza
        Bitmap grayBitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(grayBitmap);
        Paint paint = new Paint();

        ColorMatrix cm = new ColorMatrix();
        // Escala de cinza
        cm.setSaturation(0);

        // Contraste e brilho
        // Matriz de cor: escala os canais pelo contraste e adiciona o brilho
        float scale = contrast;
        float translate = brightness;
        ColorMatrix contrastMatrix = new ColorMatrix(new float[]{
                scale, 0, 0, 0, translate,
                0, scale, 0, 0, translate,
                0, 0, scale, 0, translate,
                0, 0, 0, 1, 0
        });
        contrastMatrix.preConcat(cm);
        paint.setColorFilter(new ColorMatrixColorFilter(contrastMatrix));
        canvas.drawBitmap(scaled, 0, 0, paint);

        // 4. Floyd-Steinberg Dithering
        int w = grayBitmap.getWidth();
        int h = grayBitmap.getHeight();
        int[] pixels = new int[w * h];
        grayBitmap.getPixels(pixels, 0, w, 0, 0, w, h);

        int[][] grayLevels = new int[h][w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int pixel = pixels[y * w + x];
                int r = (pixel >> 16) & 0xff;
                grayLevels[y][x] = r; // já está em escala de cinza
            }
        }

        Bitmap output = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        int[] outPixels = new int[w * h];

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int oldPixel = grayLevels[y][x];
                // Ponto de corte
                int newPixel = oldPixel < 128 ? 0 : 255;
                int error = oldPixel - newPixel;

                // Na impressora térmica: 0 = preto (queima o papel), 255 = branco (não queima)
                if (invert) {
                    outPixels[y * w + x] = (newPixel == 0) ? Color.WHITE : Color.BLACK;
                } else {
                    outPixels[y * w + x] = (newPixel == 0) ? Color.BLACK : Color.WHITE;
                }

                // Difusão de erro Floyd-Steinberg
                //         X     7/16
                //  3/16  5/16   1/16
                if (x + 1 < w) {
                    grayLevels[y][x + 1] = clamp(grayLevels[y][x + 1] + (error * 7 / 16));
                }
                if (x - 1 >= 0 && y + 1 < h) {
                    grayLevels[y + 1][x - 1] = clamp(grayLevels[y + 1][x - 1] + (error * 3 / 16));
                }
                if (y + 1 < h) {
                    grayLevels[y + 1][x] = clamp(grayLevels[y + 1][x] + (error * 5 / 16));
                }
                if (x + 1 < w && y + 1 < h) {
                    grayLevels[y + 1][x + 1] = clamp(grayLevels[y + 1][x + 1] + (error * 1 / 16));
                }
            }
        }

        output.setPixels(outPixels, 0, w, 0, 0, w, h);
        return output;
    }

    private static int clamp(int val) {
        if (val < 0) return 0;
        if (val > 255) return 255;
        return val;
    }
}
