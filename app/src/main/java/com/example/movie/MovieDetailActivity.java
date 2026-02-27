package com.example.movie;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

public class MovieDetailActivity extends AppCompatActivity {

    private ImageView moviePoster;
    private TextView movieTitle, movieDescription, movieCast, movieCategory;
    private Button btnTrailer, btnShare, btnCategory;
    private String title, description, cast, category, posterUrl, trailerUrl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_detail);

        moviePoster = findViewById(R.id.moviePoster);
        movieTitle = findViewById(R.id.movieTitle);
        movieDescription = findViewById(R.id.movieDescription);
        movieCast = findViewById(R.id.movieCast);
        movieCategory = findViewById(R.id.movieCategory);
        btnTrailer = findViewById(R.id.btnTrailer);
        btnShare = findViewById(R.id.btnShare);
        btnCategory = findViewById(R.id.btnCategory);


        Intent intent = getIntent();
        if (intent != null) {
            title = intent.getStringExtra("title");
            description = intent.getStringExtra("description");
            cast = intent.getStringExtra("cast");
            category = intent.getStringExtra("category");
            posterUrl = intent.getStringExtra("posterUrl");
            trailerUrl = intent.getStringExtra("trailerUrl");
        }


        movieTitle.setText(title);
        movieDescription.setText(description);
        movieCast.setText("Cast: " + cast);
        movieCategory.setText("Category: " + category);

        Glide.with(this).load(posterUrl).into(moviePoster);


        btnTrailer.setOnClickListener(v -> {
            if (trailerUrl != null && !trailerUrl.isEmpty()) {
                if (!trailerUrl.startsWith("http")) {
                    trailerUrl = "https://" + trailerUrl;
                }
                Intent intentTrailer = new Intent(Intent.ACTION_VIEW, Uri.parse(trailerUrl));
                intentTrailer.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                intentTrailer.setPackage("com.google.android.youtube");
                try {
                    startActivity(intentTrailer);
                } catch (Exception e) {
                    // Fallback to browser
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(trailerUrl));
                    startActivity(browserIntent);
                }
            } else {
                Toast.makeText(this, "Trailer not available", Toast.LENGTH_SHORT).show();
            }
        });


        btnShare.setOnClickListener(v -> {
            try {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                String shareText = "Check out this movie: " + title;
                if (trailerUrl != null && !trailerUrl.isEmpty()) {
                    shareText += "\nWatch trailer: " + trailerUrl;
                }
                shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Movie Recommendation");
                shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
                startActivity(Intent.createChooser(shareIntent, "Share via"));
            } catch (Exception e) {
                Toast.makeText(this, "Unable to share", Toast.LENGTH_SHORT).show();
            }
        });


        btnCategory.setOnClickListener(v -> {
            Intent categoryIntent = new Intent(MovieDetailActivity.this, CategoryActivity.class);
            categoryIntent.putExtra("selectedCategory", category);
            startActivity(categoryIntent);
        });
    }
}
