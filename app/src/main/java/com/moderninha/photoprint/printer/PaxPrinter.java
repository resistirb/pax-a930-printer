package com.moderninha.photoprint.printer;

import android.content.Context;
import android.graphics.Bitmap;
import android.util.Log;

import com.pax.dal.IDAL;
import com.pax.dal.IPrinter;
import com.pax.dal.exceptions.PrinterDevException;
import com.pax.neptunelite.api.NeptuneLiteUser;

/**
 * Driver da impressora térmica da PAX A930 utilizando a SDK oficial NeptuneLite.
 */
public class PaxPrinter {

    private static final String TAG = "PaxPrinter";

    public interface PrintCallback {
        void onSuccess();
        void onError(String errorMessage);
        void onProgress(String message);
    }

    private final Context context;
    private IDAL dal;
    private IPrinter printer;

    public PaxPrinter(Context context) {
        this.context = context.getApplicationContext();
    }

    /**
     * Inicializa o Device Abstraction Layer (DAL) da PAX e a interface da impressora.
     */
    public synchronized boolean init() {
        try {
            if (dal == null) {
                Log.d(TAG, "Chamando NeptuneLiteUser.getInstance().getDal(context)...");
                dal = NeptuneLiteUser.getInstance().getDal(context);
            }

            if (dal == null) {
                Log.e(TAG, "Falha: NeptuneLiteUser retornou DAL nulo.");
                return false;
            }

            if (printer == null) {
                printer = dal.getPrinter();
            }

            if (printer == null) {
                Log.e(TAG, "Falha: dal.getPrinter() retornou nulo.");
                return false;
            }

            printer.init();
            Log.d(TAG, "Impressora PAX inicializada com sucesso!");
            return true;

        } catch (Throwable t) {
            Log.e(TAG, "Exceção ao inicializar Neptune DAL / Printer: " + t.getMessage(), t);
            return false;
        }
    }

    /**
     * Envia o bitmap monocromático pontilhado para a impressora e aciona a cabeça térmica.
     */
    public void printPhoto(final Bitmap bitmap, final int feedSteps, final int density, final PrintCallback callback) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    if (printer == null) {
                        postProgress(callback, "Conectando ao hardware da PAX...");
                        if (!init()) {
                            postError(callback, "Erro ao conectar ao DAL da PAX. Verifique se o app possui as permissões necessárias.");
                            return;
                        }
                    }

                    postProgress(callback, "Preparando impressora...");
                    printer.init();

                    // Ajusta a densidade de queima (1 a 5)
                    try {
                        printer.setGray(Math.max(1, Math.min(5, density)));
                    } catch (Exception e) {
                        Log.w(TAG, "setGray ignorado: " + e.getMessage());
                    }

                    postProgress(callback, "Enviando dados da foto (384px)...");
                    printer.printBitmap(bitmap);

                    // Avanço de papel para passar da navalha
                    if (feedSteps > 0) {
                        printer.step(feedSteps);
                    }

                    postProgress(callback, "Imprimindo na bobina...");
                    int result = printer.start();

                    if (result == 0) {
                        postSuccess(callback);
                    } else {
                        String desc = getErrorMessage(result);
                        postError(callback, "Erro na impressão (Código " + result + "): " + desc);
                    }

                } catch (PrinterDevException pde) {
                    Log.e(TAG, "PrinterDevException", pde);
                    postError(callback, "Erro no dispositivo de impressão: " + pde.getMessage());
                } catch (Throwable t) {
                    Log.e(TAG, "Erro inesperado na impressão", t);
                    postError(callback, "Falha: " + t.getMessage());
                }
            }
        }).start();
    }

    private String getErrorMessage(int code) {
        switch (code) {
            case 1: return "Impressora ocupada processando outro trabalho.";
            case 2: return "Sem papel! Coloque uma nova bobina térmica.";
            case 3: return "Formato de dados de impressão inválido.";
            case 8: return "Superaquecimento da cabeça térmica! Aguarde esfriar.";
            case 9: return "Bateria muito fraca para aquecer a impressora térmica.";
            case -16:
            case 240: return "Erro no motor de avanço da bobina.";
            default: return "Código de retorno PAX: " + code;
        }
    }

    private void postSuccess(final PrintCallback cb) {
        if (cb != null) cb.onSuccess();
    }

    private void postError(final PrintCallback cb, final String msg) {
        if (cb != null) cb.onError(msg);
    }

    private void postProgress(final PrintCallback cb, final String msg) {
        if (cb != null) cb.onProgress(msg);
    }
}
