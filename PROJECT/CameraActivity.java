package com.example.rose;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CameraActivity extends AppCompatActivity {

    private static final int REQUEST_CAMERA = 100;
    private static final int REQUEST_GALLERY = 101;
    private static final int PERMISSION_CODE = 1000;
    private static final String TAG = "CameraActivity_DEBUG"; // Tag for logging

    private ImageView ivPreview;
    private String userSoilType;
    private String userLanguage;
    private ProgressDialog progressDialog;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_camera);

        // 1. Get SOIL TYPE from previous screen
        if (getIntent().hasExtra("SOIL_TYPE")) {
            userSoilType = getIntent().getStringExtra("SOIL_TYPE");
        } else {
            userSoilType = "Unknown Soil";
        }

        // 2. Get LANGUAGE from previous screen
        // 🚨 FIXED: The key must exactly match what we packed: "USER_LANGUAGE"
        if (getIntent().hasExtra("USER_LANGUAGE")) {
            userLanguage = getIntent().getStringExtra("USER_LANGUAGE");
            Log.d(TAG, "onCreate: Language received from previous screen = " + userLanguage);
        } else {
            userLanguage = "en"; // Default to English if something goes wrong
            Log.d(TAG, "onCreate: No language received, defaulting to English.");
        }

        ivPreview = findViewById(R.id.ivPreview);
        Button btnCamera = findViewById(R.id.btnCamera);
        Button btnGallery = findViewById(R.id.btnGallery);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("AI is Analyzing Leaf...");
        progressDialog.setCancelable(false);

        btnCamera.setOnClickListener(v -> {
            if (checkPermissions()) {
                openCamera();
            } else {
                requestPermissions();
            }
        });

        btnGallery.setOnClickListener(v -> openGallery());
    }

    private boolean checkPermissions() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestPermissions() {
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, PERMISSION_CODE);
    }

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(intent, REQUEST_CAMERA);
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, REQUEST_GALLERY);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        } else {
            Toast.makeText(this, "Permission Denied", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null) {
            if (requestCode == REQUEST_CAMERA) {
                Bitmap imageBitmap = (Bitmap) data.getExtras().get("data");
                ivPreview.setImageBitmap(imageBitmap);
                File file = bitmapToFile(imageBitmap);
                if (file != null) uploadImageToServer(file);

            } else if (requestCode == REQUEST_GALLERY) {
                Uri imageUri = data.getData();
                ivPreview.setImageURI(imageUri);
                File file = uriToFile(imageUri);
                if (file != null) uploadImageToServer(file);
            }
        }
    }

    private File bitmapToFile(Bitmap bitmap) {
        try {
            File file = new File(getCacheDir(), "leaf_camera.jpg");
            FileOutputStream bos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, bos);
            bos.flush();
            bos.close();
            return file;
        } catch (IOException e) {
            Log.e(TAG, "Bitmap conversion failed", e);
            return null;
        }
    }

    private File uriToFile(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            File file = new File(getCacheDir(), "leaf_gallery.jpg");
            FileOutputStream outputStream = new FileOutputStream(file);
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            outputStream.close();
            inputStream.close();
            return file;
        } catch (Exception e) {
            Log.e(TAG, "Uri conversion failed", e);
            return null;
        }
    }

    // --- UPLOAD METHOD ---
    private void uploadImageToServer(File file) {
        progressDialog.show();
        Log.d(TAG, "uploadImageToServer: Preparing to send. Language = " + userLanguage + ", Soil = " + userSoilType);

        // 1. Prepare Image
        RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);
        MultipartBody.Part body = MultipartBody.Part.createFormData("file", file.getName(), requestFile);

        // 2. Prepare Soil Type
        RequestBody soilPart = RequestBody.create(MediaType.parse("text/plain"), userSoilType);

        // 3. Prepare Language
        // 🚨 FIXED: Now using the dynamic variable instead of hardcoded "te"
        RequestBody langPart = RequestBody.create(MediaType.parse("text/plain"), userLanguage);

        // 4. Send ALL THREE parts
        RetrofitClient.getService().uploadImage(body, soilPart, langPart).enqueue(new Callback<PredictionResponse>() {
            @Override
            public void onResponse(Call<PredictionResponse> call, Response<PredictionResponse> response) {
                progressDialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "Server Response Success! Condition: " + response.body().getCondition());

                    Intent intent = new Intent(CameraActivity.this, ResultActivity.class);

                    // Pass data from server
                    intent.putExtra("CONDITION", response.body().getCondition());
                    intent.putExtra("SEVERITY", response.body().getSeverity());
                    intent.putExtra("REASON", response.body().getReason());
                    intent.putExtra("ACTION", response.body().getAction());

                    // Pass local tracking data
                    intent.putExtra("SOIL_TYPE", userSoilType);

                    // Pass language to ResultActivity so it can translate static titles
                    // We replace the hardcoded "te" with your dynamic userLanguage variable!
                    RequestBody langPart = RequestBody.create(MediaType.parse("text/plain"), userLanguage);

                    startActivity(intent);
                    finish();
                } else {
                    Log.e(TAG, "Server Error. Code: " + response.code());
                    Toast.makeText(CameraActivity.this, "Server Error: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<PredictionResponse> call, Throwable t) {
                progressDialog.dismiss();
                Log.e(TAG, "API Call Failed: " + t.getMessage());
                Toast.makeText(CameraActivity.this, "Connection Failed", Toast.LENGTH_SHORT).show();
            }
        });
    }
}