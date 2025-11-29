package com.project.gamevault;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.project.gamevault.MainActivity;

public class GamesDetail extends AppCompatActivity {
FirebaseAuth mAuth;
String uid;
String gameid;
ImageView image;
TextView rate,genre,statut,description;
Button edit, delete;
DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.gamesdetail);

        //get all items
        rate=findViewById(R.id.gameRateText);
        genre=findViewById(R.id.gameGenreText);
        statut=findViewById(R.id.gameStatusText);
        description=findViewById(R.id.gamedetailtext);
        image=findViewById(R.id.gameImage);
        edit=findViewById(R.id.btnEdit);
        delete=findViewById(R.id.btnDelete);



        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();
        // Initialize Database Reference - SIMPLIFIED
        databaseReference = FirebaseDatabase.getInstance().getReference("Games");
        // Keep connection alive
        FirebaseDatabase.getInstance().goOnline();
        FirebaseUser user=mAuth.getCurrentUser();
        if (user!=null) {


            uid = user.getUid();
            gameid = getIntent().getStringExtra("gameid");
            databaseReference = databaseReference.child(uid).child(gameid);
            detail();
//            databaseReference.get().addOnSuccessListener(dataSnapshot -> {
//                if (dataSnapshot.exists()) {
//                    GamesModel game = dataSnapshot.getValue(GamesModel.class);
//                    //that was for test you can delete it
//                    //Toast.makeText(getApplicationContext(), game.getRate(), Toast.LENGTH_SHORT).show();
//                    rate.setText(game.getRate()+"/10");
//                    genre.setText(game.getGenre());
//                    statut.setText(game.getStatus());
//                    description.setText(game.getDescription());
//                    //decode from Base64 to bitmap
//                    byte[] bytes = Base64.decode(game.getImageUrl(), Base64.DEFAULT);
//                    Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
//                    image.setImageBitmap(bitmap);
//
//
//
//
//                } else {
//                    Toast.makeText(this, "Item introuvable", Toast.LENGTH_SHORT).show();
//
//                }
//            });


        }
        else{
            Toast.makeText(this, "You must be logged in", Toast.LENGTH_SHORT).show();
            return;
        }


        delete.setOnClickListener(v->{
            databaseReference.removeValue();
            Intent i=new Intent(getApplicationContext(),MainActivity.class);
            startActivity(i);
        });
        edit.setOnClickListener(v-> {
            Intent i2=new Intent(getApplicationContext(),Modifygames.class);
            i2.putExtra("gameid",gameid);
            startActivity(i2);
        });


    }

    @Override
    protected void onResume() {
        super.onResume();
        detail();
    }
    private void detail(){
        databaseReference.get().addOnSuccessListener(dataSnapshot -> {
            if (dataSnapshot.exists()) {
                GamesModel game = dataSnapshot.getValue(GamesModel.class);
                //that was for test you can delete it
                //Toast.makeText(getApplicationContext(), game.getRate(), Toast.LENGTH_SHORT).show();
                rate.setText(game.getRate()+"/10");
                genre.setText(game.getGenre());
                statut.setText(game.getStatus());
                description.setText(game.getDescription());
                //decode from Base64 to bitmap
                byte[] bytes = Base64.decode(game.getImageUrl(), Base64.DEFAULT);
                Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                image.setImageBitmap(bitmap);




            } else {
                Toast.makeText(this, "Item introuvable", Toast.LENGTH_SHORT).show();

            }
        });
    }
}
