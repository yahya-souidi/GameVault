package com.project.gamevault;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class Addgames extends AppCompatActivity {

    private static final String TAG = "Addgames";

    EditText inputTitle, inputDescription;
    Spinner spinnerRate, spinnerGenre, spinnerStatus;
    ImageView gameImage;
    Uri imageUri;
    Button btnSelectImage, btnAddGame;
    DatabaseReference databaseReference;
    FirebaseAuth mAuth;
    // yo yahya if you see this this part is mostly made by AI i do understand most of it but just so you know its AI generated
    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_addgames);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Initialize Database Reference - SIMPLIFIED
        databaseReference = FirebaseDatabase.getInstance().getReference("Games");

        // Keep connection alive
        FirebaseDatabase.getInstance().goOnline();

        // Initialize views
        inputTitle = findViewById(R.id.inputTitle);
        inputDescription = findViewById(R.id.inputDescription);
        spinnerRate = findViewById(R.id.spinnerRate);
        spinnerGenre = findViewById(R.id.spinnerGenre);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        gameImage = findViewById(R.id.gameImage);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        btnAddGame = findViewById(R.id.btnAddGame);

        // Image picker
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        imageUri = result.getData().getData();
                        gameImage.setImageURI(imageUri);
                        Log.d(TAG, "Image selected");
                    }
                }
        );

        btnSelectImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            imagePickerLauncher.launch(intent);
        });

        btnAddGame.setOnClickListener(v -> addGameToFirebase());
    }

    private void addGameToFirebase() {
        Log.d(TAG, "Add Game button clicked");

        // Check authentication
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "You must be logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = currentUser.getUid();
        String title = inputTitle.getText().toString().trim();
        String description = inputDescription.getText().toString().trim();
        String rate = spinnerRate.getSelectedItem().toString();
        String genre = spinnerGenre.getSelectedItem().toString();
        String status = spinnerStatus.getSelectedItem().toString();

        // Validation
        if (title.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (imageUri == null) {
            Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show progress
        Toast.makeText(this, "Saving game...", Toast.LENGTH_SHORT).show();

        try {
            // Convert image to Base64
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            if (inputStream == null) {
                Toast.makeText(this, "Failed to read image", Toast.LENGTH_SHORT).show();
                return;
            }
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            int maxSize = 600;
            if (bitmap.getWidth() > maxSize || bitmap.getHeight() > maxSize) {
                float scale = Math.min(
                        (float) maxSize / bitmap.getWidth(),
                        (float) maxSize / bitmap.getHeight()
                );
                int newWidth = Math.round(bitmap.getWidth() * scale);
                int newHeight = Math.round(bitmap.getHeight() * scale);
                bitmap = Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true);
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 70, baos);
            byte[] imageBytes = baos.toByteArray();
            String imageBase64 = Base64.encodeToString(imageBytes, Base64.DEFAULT);

            Log.d(TAG, "Image size: " + imageBase64.length() + " characters");

            // Create game entry
            String gameId = databaseReference.child(uid).push().getKey();

            if (gameId == null) {
                Toast.makeText(this, "Failed to generate game ID", Toast.LENGTH_SHORT).show();
                return;
            }

            GamesModel game = new GamesModel(gameId, title, description, rate, genre, imageBase64, status, uid);

            Log.d(TAG, "Saving to path: Games/" + uid + "/" + gameId);

            // Save to Firebase with completion listener
            databaseReference.child(uid).child(gameId).setValue(game)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Log.d(TAG, "Game saved successfully!");
                            Toast.makeText(this, "Game added successfully!", Toast.LENGTH_LONG).show();
                            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                            startActivity(intent);
                            finish();
                        } else {
                            Log.e(TAG, "Save failed", task.getException());
                            String error = task.getException() != null ? task.getException().getMessage() : "Unknown error";
                            Toast.makeText(this, "Failed: " + error, Toast.LENGTH_LONG).show();
                        }
                    });

            inputStream.close();

        } catch (Exception e) {
            e.printStackTrace();
            Log.e(TAG, "Exception", e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        FirebaseDatabase.getInstance().goOnline();
    }

    @Override
    protected void onStop() {
        super.onStop();
    }
}