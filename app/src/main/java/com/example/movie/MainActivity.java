package com.example.movie;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerMovies;
    private ProgressBar progressBar;
    private EditText etSearch;
    private Button btnAction, btnComedy, btnHorror, btnSciFi;
    private Button btnHomeNav, btnWatchlistNav, btnProfileNav;

    private FirebaseFirestore db;
    private MovieAdapter adapter;
    private List<Movie> movieList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        recyclerMovies = findViewById(R.id.recyclerMovies);
        progressBar = findViewById(R.id.progressBar);
        etSearch = findViewById(R.id.etSearch);
        btnAction = findViewById(R.id.btnAction);
        btnComedy = findViewById(R.id.btnComedy);
        btnHorror = findViewById(R.id.btnHorror);
        btnSciFi = findViewById(R.id.btnSciFi);


        btnHomeNav = findViewById(R.id.btnHomeNav);
        btnWatchlistNav = findViewById(R.id.btnWatchlistNav);
        btnProfileNav = findViewById(R.id.btnProfileNav);

        db = FirebaseFirestore.getInstance();

        recyclerMovies.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MovieAdapter(this, movieList);
        recyclerMovies.setAdapter(adapter);


        loadMovies(null);

        btnAction.setOnClickListener(v -> loadMovies("Action"));
        btnComedy.setOnClickListener(v -> loadMovies("Comedy"));
        btnHorror.setOnClickListener(v -> loadMovies("Horror"));
        btnSciFi.setOnClickListener(v -> loadMovies("Sci-Fi"));


        btnHomeNav.setOnClickListener(v -> {
            Toast.makeText(this, "You are already on Home", Toast.LENGTH_SHORT).show();
        });

        btnWatchlistNav.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, WatchlistActivity.class);
            startActivity(intent);
        });

        btnProfileNav.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
            startActivity(intent);
        });
    }


    private void loadMovies(String category) {
        progressBar.setVisibility(View.VISIBLE);
        movieList.clear();

        if (category == null) {

            db.collection("movies").get()
                    .addOnSuccessListener(this::processMovies)
                    .addOnFailureListener(e -> {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(this, "Failed to load movies.", Toast.LENGTH_SHORT).show();
                    });
        } else {

            db.collection("movies").whereEqualTo("category", category).get()
                    .addOnSuccessListener(this::processMovies)
                    .addOnFailureListener(e -> {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(this, "Failed to load category movies.", Toast.LENGTH_SHORT).show();
                    });
        }
    }

    private void processMovies(QuerySnapshot queryDocumentSnapshots) {
        progressBar.setVisibility(View.GONE);
        if (!queryDocumentSnapshots.isEmpty()) {
            for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                Movie movie = doc.toObject(Movie.class);
                if (movie != null) {
                    movieList.add(movie);
                }
            }
            adapter.notifyDataSetChanged();
        } else {
            Toast.makeText(this, "No movies found.", Toast.LENGTH_SHORT).show();
        }
    }
}
