package com.devst.app;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class CamaraActivity extends AppCompatActivity {

    private ImageView imagenPrevia;
    private TextView tvPlaceholder;
    private Uri urlImagen;

    private final ActivityResultLauncher<String> permisoCamaraLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), carga -> {
                if (carga) tomarFoto();
                else Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show();
            });

    private final ActivityResultLauncher<String> permisoEscrituraLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) tomarFoto();
                else Toast.makeText(this, "Permiso de escritura denegado", Toast.LENGTH_SHORT).show();
            });

    private final ActivityResultLauncher<String> permisoGaleriaLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) seleccionarDeGaleria();
                else Toast.makeText(this, "Permiso de lectura denegado", Toast.LENGTH_SHORT).show();
            });

    private final ActivityResultLauncher<Uri> takePictureLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), result -> {
                if (result && urlImagen != null) {
                    imagenPrevia.setImageURI(urlImagen);
                    tvPlaceholder.setVisibility(View.GONE);
                    Toast.makeText(this, "Foto guardada correctamente", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Captura cancelada", Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    imagenPrevia.setImageURI(uri);
                    tvPlaceholder.setVisibility(View.GONE);
                    urlImagen = uri;
                    Toast.makeText(this, "Imagen seleccionada", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "No se seleccionó imagen", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_camara);

        Button btnTomarFoto = findViewById(R.id.btnTomarFoto);
        Button btnSeleccionar = findViewById(R.id.btnLimpiar);
        imagenPrevia = findViewById(R.id.imgPreview);
        tvPlaceholder = findViewById(R.id.tvPlaceholder);

        btnTomarFoto.setOnClickListener(v -> checkPermisoYTomar());
        btnSeleccionar.setOnClickListener(v -> checkPermisoYSeleccionar());
    }

    private void checkPermisoYTomar() {
        boolean cameraGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;

        String permisoEscritura = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                ? Manifest.permission.READ_MEDIA_IMAGES
                : Manifest.permission.WRITE_EXTERNAL_STORAGE;

        boolean writeGranted = ContextCompat.checkSelfPermission(this, permisoEscritura)
                == PackageManager.PERMISSION_GRANTED;

        if (cameraGranted && writeGranted) {
            tomarFoto();
        } else if (!cameraGranted) {
            permisoCamaraLauncher.launch(Manifest.permission.CAMERA);
        } else {
            permisoEscrituraLauncher.launch(permisoEscritura);
        }
    }

    private void checkPermisoYSeleccionar() {
        String permisoLectura = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                ? Manifest.permission.READ_MEDIA_IMAGES
                : Manifest.permission.READ_EXTERNAL_STORAGE;

        boolean readGranted = ContextCompat.checkSelfPermission(this, permisoLectura)
                == PackageManager.PERMISSION_GRANTED;

        if (readGranted) {
            seleccionarDeGaleria();
        } else {
            permisoGaleriaLauncher.launch(permisoLectura);
        }
    }

    private void tomarFoto() {
        try {
            File archivoFoto = crearArchivoImagen();
            urlImagen = FileProvider.getUriForFile(
                    this, getPackageName() + ".fileprovider", archivoFoto);
            takePictureLauncher.launch(urlImagen);
        } catch (IOException e) {
            Toast.makeText(this, "No se pudo crear el archivo de imagen", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void seleccionarDeGaleria() {
        pickImageLauncher.launch("image/*");
    }

    private File crearArchivoImagen() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String nombre = "IMG_" + timeStamp + ".jpg";

        File dir = new File(getExternalFilesDir(null), "fotos_app");

        if (!dir.exists()) {
            dir.mkdirs();
        }

        return new File(dir, nombre);
    }
}