/*package com.project.gamevault;


import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {
    FirebaseAuth auth;
    Button logout,addbutton;
    TextView textView;
    FirebaseUser user;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        auth = FirebaseAuth.getInstance();
        logout = findViewById(R.id.logout);
        user = auth.getCurrentUser();
        addbutton = findViewById(R.id.addbutton);
        if (user == null){
            Intent intent = new Intent(getApplicationContext(),Login.class);
            startActivity(intent);
            finish();
        }
        else{
            Toast.makeText(this,"welcome "+user.getEmail(),Toast.LENGTH_LONG).show();
        }
        logout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseAuth.getInstance().signOut();
                Intent intent = new Intent(getApplicationContext(),Login.class);
                startActivity(intent);
                finish();
            }
        });
        addbutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), Addgames.class);
                startActivity(intent);
                finish();
            }
        });
    }
}*/
package com.project.gamevault;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    FirebaseAuth auth;
    Button logout, addbutton;
    FirebaseUser user;

    RecyclerView gamesRecyclerView;
    GamesAdapter gamesAdapter;
    DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        auth = FirebaseAuth.getInstance();
        logout = findViewById(R.id.logout);
        addbutton = findViewById(R.id.addbutton);
        gamesRecyclerView = findViewById(R.id.gamesRecyclerView);

        user = auth.getCurrentUser();

        if (user == null) {
            Intent intent = new Intent(getApplicationContext(), Login.class);
            startActivity(intent);
            finish();
            return;
        } else {
            Toast.makeText(this, "Welcome " + user.getEmail(), Toast.LENGTH_LONG).show();
        }

        // Setup RecyclerView
        setupRecyclerView();

        // Load games from Firebase
        loadGames();

        // Logout button
        logout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(getApplicationContext(), Login.class);
            startActivity(intent);
            finish();
        });

        // Add game button
        addbutton.setOnClickListener(v -> {
            Intent intent = new Intent(getApplicationContext(), Addgames.class);
            startActivity(intent);
            // Don't use finish() here so user can come back to see updated list
        });
    }

    private void setupRecyclerView() {
        gamesAdapter = new GamesAdapter();
        gamesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        gamesRecyclerView.setAdapter(gamesAdapter);

        // Optional: Handle game item clicks
        gamesAdapter.setOnGameClickListener(new GamesAdapter.OnGameClickListener() {
            @Override
            public void onGameClick(GamesModel game) {
                    Toast.makeText(getApplicationContext(), "Clicked: " + game.getTitle(), Toast.LENGTH_SHORT).show();
                    // TODO: Open detail activity or edit activity
            }

            @Override
            public void onDetailsClick(GamesModel game) {
            Intent i=new Intent(getApplicationContext(),GamesDetail.class);
            String gameid=game.getGameid();
            i.putExtra("gameid",gameid);
            startActivity(i);
            }

            @Override
            public void onEditClick(GamesModel game) {
                Intent i2=new Intent(getApplicationContext(),Modifygames.class);
                String gameid=game.getGameid();
                i2.putExtra("gameid",gameid);
                startActivity(i2);
            }

            @Override
            public void onDeleteClick(GamesModel game) {
                deleteGameFromFirebase(game);
            }
        });
    }


    private void loadGames() {
        String uid = user.getUid();
        databaseReference = FirebaseDatabase.getInstance().getReference("Games").child(uid);

        Log.d(TAG, "Loading games for user: " + uid);

        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<GamesModel> gamesList = new ArrayList<>();

                for (DataSnapshot gameSnapshot : snapshot.getChildren()) {
                    GamesModel game = gameSnapshot.getValue(GamesModel.class);
                    if (game != null) {
                        gamesList.add(game);
                        Log.d(TAG, "Loaded game: " + game.getTitle());
                    }
                }

                if (gamesList.isEmpty()) {
                    // Show empty state
                    gamesRecyclerView.setVisibility(View.GONE);
                    Log.d(TAG, "No games found");
                } else {
                    // Show games list
                    gamesRecyclerView.setVisibility(View.VISIBLE);
                    gamesAdapter.setGamesList(gamesList);
                    Log.d(TAG, "Loaded " + gamesList.size() + " games");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to load games: " + error.getMessage());
                Toast.makeText(MainActivity.this, "Failed to load games: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    //delete game


    public void deleteGameFromFirebase(GamesModel game){
        String uid=user.getUid();
        FirebaseDatabase.getInstance().getReference("Games")
                .child(uid).child(game.gameid).removeValue()
                .addOnSuccessListener(a->{
                    Toast.makeText(this, "Deleted!", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (user != null) {
            loadGames();
        }
    }
}
