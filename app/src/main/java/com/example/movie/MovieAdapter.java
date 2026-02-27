package com.example.movie;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    private Context context;
    private List<Movie> movieList;

    public MovieAdapter(Context context, List<Movie> movieList) {
        this.context = context;
        this.movieList = movieList;
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_movie, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = movieList.get(position);

        holder.title.setText(movie.getTitle());
        holder.category.setText(movie.getCategory());
        holder.cast.setText("Cast: " + movie.getCast());
        holder.description.setText(movie.getDescription());
        holder.rating.setText("Rate " + movie.getRating());

        Glide.with(context)
                .load(movie.getImageUrl())
                .placeholder(R.drawable.ic_placeholder)
                .into(holder.poster);


        holder.btnTrailer.setOnClickListener(v -> {
            if (movie.getTrailerUrl() != null && !movie.getTrailerUrl().isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(movie.getTrailerUrl()));
                context.startActivity(intent);
            } else {
                Toast.makeText(context, "No trailer available", Toast.LENGTH_SHORT).show();
            }
        });


        holder.btnShare.setOnClickListener(v -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            String shareMessage = "Check out this movie: " + movie.getTitle() +
                    "\nCategory: " + movie.getCategory() +
                    "\n Rating: " + movie.getRating();
            if (movie.getTrailerUrl() != null && !movie.getTrailerUrl().isEmpty()) {
                shareMessage += "\nWatch trailer: " + movie.getTrailerUrl();
            }
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);
            context.startActivity(Intent.createChooser(shareIntent, "Share via"));
        });


        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, MovieDetailActivity.class);
            intent.putExtra("title", movie.getTitle());
            intent.putExtra("description", movie.getDescription());
            intent.putExtra("cast", movie.getCast());
            intent.putExtra("category", movie.getCategory());
            intent.putExtra("posterUrl", movie.getImageUrl());
            intent.putExtra("trailerUrl", movie.getTrailerUrl());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return movieList.size();
    }

    public void updateList(List<Movie> newList) {
        movieList.clear();
        movieList.addAll(newList);
        notifyDataSetChanged();
    }

    public static class MovieViewHolder extends RecyclerView.ViewHolder {
        ImageView poster;
        TextView title, category, cast, description, rating;
        Button btnTrailer, btnShare;

        public MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            poster = itemView.findViewById(R.id.moviePoster);
            title = itemView.findViewById(R.id.movieTitle);
            category = itemView.findViewById(R.id.movieCategory);
            cast = itemView.findViewById(R.id.movieCast);
            description = itemView.findViewById(R.id.movieDescription);
            rating = itemView.findViewById(R.id.movieRating);
            btnTrailer = itemView.findViewById(R.id.btnTrailer);
            btnShare = itemView.findViewById(R.id.btnShare);
        }
    }
}
