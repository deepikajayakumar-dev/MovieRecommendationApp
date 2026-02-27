package com.example.movie;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class WatchlistActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MovieAdapter adapter;
    private List<Movie> movieList;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private ProgressBar progressBar;
    private TextView tvEmpty;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_watchlist);

        recyclerView = findViewById(R.id.recyclerWatchlist);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        movieList = new ArrayList<>();
        adapter = new MovieAdapter(this, movieList);
        recyclerView.setAdapter(adapter);

        fetchWatchlistMovies();
    }

    private void fetchWatchlistMovies() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);

        String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
        if (userId == null) {
            progressBar.setVisibility(View.GONE);
            tvEmpty.setText("Please login to see your watchlist");
            tvEmpty.setVisibility(View.VISIBLE);
            return;
        }

        db.collection("Users")
                .document(userId)
                .collection("Watchlist")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    movieList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Movie movie = new Movie();
                        movie.setTitle(doc.getString("title"));
                        movie.setCategory(doc.getString("category"));
                        movie.setCast(doc.getString("cast"));
                        movie.setDescription(doc.getString("description"));
                        movie.setImageUrl(doc.getString("image")); // match Firestore field
                        movie.setTrailerUrl(doc.getString("trailer"));
                        Double rating = doc.getDouble("rating");
                        movie.setRating(rating != null ? rating : 0.0);
                        movieList.add(movie);
                    }

                    progressBar.setVisibility(View.GONE);

                    if (movieList.isEmpty()) {
                        tvEmpty.setText("Your watchlist is empty");
                        tvEmpty.setVisibility(View.VISIBLE);
                    } else {
                        tvEmpty.setVisibility(View.GONE);
                    }

                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    tvEmpty.setText("Failed to load Watchlist");
                    tvEmpty.setVisibility(View.VISIBLE);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
