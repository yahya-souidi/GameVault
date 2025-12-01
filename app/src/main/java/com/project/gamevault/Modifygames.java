package com.project.gamevault;

import static android.content.ContentValues.TAG;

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
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class Modifygames extends AppCompatActivity {
    EditText inputTitle, inputDescription;
    Spinner spinnerRate, spinnerGenre, spinnerStatus;
    ImageView gameImage;
    Uri imageUri;
    Button btnSelectImage,btnmodify;
    DatabaseReference databaseReference;
    FirebaseAuth mAuth;
    String uid,gameid,title,description,rate,genre,status,img;
    GamesModel updatedgame;
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_modifygames);

        //initialize views
        inputTitle = findViewById(R.id.inputTitle);
        inputDescription = findViewById(R.id.inputDescription);
        spinnerRate = findViewById(R.id.spinnerRate);
        spinnerGenre = findViewById(R.id.spinnerGenre);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        gameImage = findViewById(R.id.gameImage);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        btnmodify = findViewById(R.id.btnModify);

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
        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();
        // Initialize Database Reference - SIMPLIFIED
        databaseReference = FirebaseDatabase.getInstance().getReference("Games");
        // Keep connection alive
        FirebaseDatabase.getInstance().goOnline();
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {

            uid = user.getUid();
            gameid = getIntent().getStringExtra("gameid");
            databaseReference = databaseReference.child(uid).child(gameid);

            databaseReference.get().addOnSuccessListener(dataSnapshot -> {
                if (dataSnapshot.exists()) {
                    GamesModel game = dataSnapshot.getValue(GamesModel.class);
                    inputTitle.setText(game.getTitle());
                    inputDescription.setText((game.getDescription()));
                    selectSpinnerByText(spinnerRate, game.getRate());
                    selectSpinnerByText(spinnerGenre, game.getGenre());
                    selectSpinnerByText(spinnerStatus, game.getStatus());

                    //decode from Base64 to bitmap
                   Bitmap bitmap=decodeBase64ToBitmap(game.getImageUrl());
                    gameImage.setImageBitmap(bitmap);



                    //update the model
                    btnmodify.setOnClickListener(v->{
                        title = inputTitle.getText().toString().trim();
                        description = inputDescription.getText().toString().trim();
                        rate = spinnerRate.getSelectedItem().toString();
                        genre = spinnerGenre.getSelectedItem().toString();
                        status = spinnerStatus.getSelectedItem().toString();
                        img = encodeImageToBase64(imageUri);
                        if (img==null){
                            img=game.getImageUrl();
                        }
                        updatedgame=new GamesModel(gameid,title,description,rate,genre,img,status,uid);
                        databaseReference.setValue(updatedgame)
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(this, "Game updated", Toast.LENGTH_SHORT).show();
//                                    Intent i =new Intent(this,MainActivity.class);
//                                    startActivity(i);
                                    finish();
                                }).addOnFailureListener(e -> {
                                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                });
                    });

                } else {
                    Toast.makeText(this, "Item introuvable", Toast.LENGTH_SHORT).show();

                }
            });



        }
        else{

        }
    }
    private void selectSpinnerByText(Spinner spinner, String text) {
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equalsIgnoreCase(text)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private String encodeImageToBase64(Uri imageUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 70, baos);

            byte[] imageBytes = baos.toByteArray();
            return Base64.encodeToString(imageBytes, Base64.DEFAULT);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private Bitmap decodeBase64ToBitmap(String base64) {
        try {
            byte[] bytes = Base64.decode(base64, Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


}