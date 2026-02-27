package com.example.movie;

import android.os.Bundle;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class CategoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MovieAdapter adapter;
    private FirebaseFirestore db;
    private List<Movie> movieList;
    private String selectedCategory;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        recyclerView = findViewById(R.id.recyclerCategory);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        db = FirebaseFirestore.getInstance();
        movieList = new ArrayList<>();
        adapter = new MovieAdapter(this, movieList);
        recyclerView.setAdapter(adapter);

        selectedCategory = getIntent().getStringExtra("selectedCategory");

        if (selectedCategory != null && !selectedCategory.isEmpty()) {
            fetchMoviesByCategory(selectedCategory);
        } else {
            Toast.makeText(this, "No category selected", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void fetchMoviesByCategory(String category) {
        db.collection("Movies")
                .whereEqualTo("category", category.toLowerCase())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    movieList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Movie movie = new Movie();
                        movie.setTitle(doc.getString("title"));
                        movie.setCategory(doc.getString("category"));
                        movie.setCast(doc.getString("cast"));
                        movie.setDescription(doc.getString("description"));
                        movie.setImageUrl(doc.getString("imageUrl"));
                        movie.setTrailerUrl(doc.getString("trailerUrl"));
                        Double rating = doc.getDouble("rating");
                        movie.setRating(rating != null ? rating : 0.0);
                        movieList.add(movie);
                    }

                    adapter.notifyDataSetChanged();

                    if (movieList.isEmpty()) {
                        Toast.makeText(this, "No movies found in " + category + " category", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to load movies: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
