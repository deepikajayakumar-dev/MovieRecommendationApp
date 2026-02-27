package com.example.movie;

import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class MovieListActivity extends AppCompatActivity {

    RecyclerView recyclerMovies;
    TextView tvTitle, tvEmpty;
    ProgressBar progressBar;

    MovieAdapter adapter;
    List<Movie> movieList = new ArrayList<>();
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_list);

        recyclerMovies = findViewById(R.id.recyclerCategory);
        tvTitle = findViewById(R.id.tvCategoryTitle);
        tvEmpty = findViewById(R.id.tvEmpty);
        progressBar = findViewById(R.id.progressBar);

        recyclerMovies.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MovieAdapter(this, movieList);
        recyclerMovies.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        String category = getIntent().getStringExtra("selectedCategory");
        if (category == null || category.isEmpty()) category = "All";

        loadMovies(category);
    }

    private void loadMovies(String category) {
        progressBar.setVisibility(ProgressBar.VISIBLE);
        tvEmpty.setVisibility(android.view.View.GONE);
        recyclerMovies.setVisibility(android.view.View.GONE);

        String titleText = category.equalsIgnoreCase("All") ? "All Movies" : category + " Movies";
        tvTitle.setText(titleText);

        db.collection("movies")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    movieList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        String cat = doc.getString("category");
                        if (category.equalsIgnoreCase("All") || cat.equalsIgnoreCase(category)) {
                            movieList.add(doc.toObject(Movie.class));
                        }
                    }
                    progressBar.setVisibility(android.view.View.GONE);
                    adapter.updateList(movieList);

                    if (movieList.isEmpty()) {
                        tvEmpty.setVisibility(android.view.View.VISIBLE);
                        recyclerMovies.setVisibility(android.view.View.GONE);
                    } else {
                        tvEmpty.setVisibility(android.view.View.GONE);
                        recyclerMovies.setVisibility(android.view.View.VISIBLE);
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(android.view.View.GONE);
                    Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
