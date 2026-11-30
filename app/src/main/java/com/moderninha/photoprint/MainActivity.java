package com.moderninha.photoprint;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.moderninha.photoprint.printer.PaxPrinter;
import com.moderninha.photoprint.util.ImageProcessor;

import java.io.InputStream;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_PICK_IMAGE = 1001;
    private static final int REQUEST_TAKE_PHOTO = 1002;
    private static final int PERMISSION_REQ_CODE = 2001;

    private ImageView imgPreview;
    private MaterialButton btnGallery, btnCamera, btnPrint;
    private SwitchMaterial switchInvert;
    private SeekBar seekContrast, seekBrightness, seekDensity, seekFeed;
    private TextView tvContrast, tvBrightness, tvDensity, tvFeed, tvStatus;

    private Bitmap originalBitmap = null;
    private Bitmap processedBitmap = null;
    private PaxPrinter paxPrinter;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private float currentContrast = 1.0f;
    private float currentBrightness = 0.0f;
    private boolean currentInvert = false;
    private int currentDensity = 3;
    private int currentFeed = 120;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        paxPrinter = new PaxPrinter(this);

        initViews();
        setupListeners();
        checkPermissions();
    }

    private void initViews() {
        imgPreview = findViewById(R.id.imgPreview);
        btnGallery = findViewById(R.id.btnGallery);
        btnCamera = findViewById(R.id.btnCamera);
        btnPrint = findViewById(R.id.btnPrint);
        switchInvert = findViewById(R.id.switchInvert);

        seekContrast = findViewById(R.id.seekContrast);
        seekBrightness = findViewById(R.id.seekBrightness);
        seekDensity = findViewById(R.id.seekDensity);
        seekFeed = findViewById(R.id.seekFeed);

        tvContrast = findViewById(R.id.tvContrast);
        tvBrightness = findViewById(R.id.tvBrightness);
        tvDensity = findViewById(R.id.tvDensity);
        tvFeed = findViewById(R.id.tvFeed);
        tvStatus = findViewById(R.id.tvStatus);
    }

    private void setupListeners() {
        btnGallery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                intent.setType("image/*");
                startActivityForResult(intent, REQUEST_PICK_IMAGE);
            }
        });

        btnCamera.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                if (intent.resolveActivity(getPackageManager()) != null) {
                    startActivityForResult(intent, REQUEST_TAKE_PHOTO);
                } else {
                    Toast.makeText(MainActivity.this, "Câmera indisponível neste dispositivo", Toast.LENGTH_SHORT).show();
                }
            }
        });

        seekContrast.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                // progress 0 a 200 -> 0.0x a 2.0x
                currentContrast = progress / 100.0f;
                tvContrast.setText(String.format("Contraste: %.1fx", currentContrast));
                if (fromUser) triggerReprocess();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        seekBrightness.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                // progress 0 a 100 -> -50 a +50
                currentBrightness = (progress - 50) * 1.5f;
                tvBrightness.setText(String.format("Brilho: %d", (int) currentBrightness));
                if (fromUser) triggerReprocess();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        switchInvert.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                currentInvert = isChecked;
                triggerReprocess();
            }
        });

        seekDensity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                currentDensity = progress + 1; // 1 a 5
                tvDensity.setText("Temperatura / Queima: " + currentDensity);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        seekFeed.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                currentFeed = progress;
                tvFeed.setText("Avanço de corte: " + currentFeed + " passos");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnPrint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startPrinting();
            }
        });
    }

    private final Runnable reprocessRunnable = new Runnable() {
        @Override
        public void run() {
            if (originalBitmap == null) return;
            processedBitmap = ImageProcessor.processForThermalPrinter(
                    originalBitmap,
                    ImageProcessor.PRINTER_WIDTH_DOTS,
                    currentContrast,
                    currentBrightness,
                    currentInvert
            );
            imgPreview.setImageBitmap(processedBitmap);
            btnPrint.setEnabled(true);
            tvStatus.setText("Foto pronta para impressão! (Largura: 384px térmico)");
        }
    };

    private void triggerReprocess() {
        mainHandler.removeCallbacks(reprocessRunnable);
        mainHandler.postDelayed(reprocessRunnable, 150);
    }

    private void startPrinting() {
        if (processedBitmap == null) {
            Toast.makeText(this, "Nenhuma imagem selecionada!", Toast.LENGTH_SHORT).show();
            return;
        }

        btnPrint.setEnabled(false);
        tvStatus.setText("Conectando à impressora PAX...");

        paxPrinter.printPhoto(processedBitmap, currentFeed, currentDensity, new PaxPrinter.PrintCallback() {
            @Override
            public void onSuccess() {
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        btnPrint.setEnabled(true);
                        tvStatus.setText("✅ Foto impressa com sucesso!");
                        Toast.makeText(MainActivity.this, "Impressão concluída!", Toast.LENGTH_LONG).show();
                    }
                });
            }

            @Override
            public void onError(final String errorMessage) {
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        btnPrint.setEnabled(true);
                        tvStatus.setText("❌ " + errorMessage);
                        Toast.makeText(MainActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                    }
                });
            }

            @Override
            public void onProgress(final String message) {
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        tvStatus.setText("⏳ " + message);
                    }
                });
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null) {
            if (requestCode == REQUEST_PICK_IMAGE) {
                Uri imageUri = data.getData();
                if (imageUri != null) {
                    try {
                        InputStream is = getContentResolver().openInputStream(imageUri);
                        originalBitmap = BitmapFactory.decodeStream(is);
                        if (is != null) is.close();
                        triggerReprocess();
                    } catch (Exception e) {
                        Toast.makeText(this, "Erro ao abrir foto: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
            } else if (requestCode == REQUEST_TAKE_PHOTO) {
                Bundle extras = data.getExtras();
                if (extras != null) {
                    Bitmap photo = (Bitmap) extras.get("data");
                    if (photo != null) {
                        originalBitmap = photo;
                        triggerReprocess();
                    }
                }
            }
        }
    }

    private void checkPermissions() {
        String[] permissions = new String[]{
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.CAMERA
        };

        boolean needRequest = false;
        for (String p : permissions) {
            if (ContextCompat.checkSelfPermission(this, p) != PackageManager.PERMISSION_GRANTED) {
                needRequest = true;
                break;
            }
        }

        if (needRequest) {
            ActivityCompat.requestPermissions(this, permissions, PERMISSION_REQ_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQ_CODE) {
            for (int r : grantResults) {
                if (r != PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(this, "Permissão necessária para acessar fotos.", Toast.LENGTH_SHORT).show();
                    break;
                }
            }
        }
    }
}
