package com.example.movie;

public class Movie {
    private String title;
    private String category;
    private String description;
    private String imageUrl;
    private String trailerUrl;
    private double rating;
    private String cast;


    public Movie() {}


    public Movie(String title, String category, String imageUrl, double rating) {
        this.title = title;
        this.category = category;
        this.imageUrl = imageUrl;
        this.rating = rating;
    }


    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
    public String getTrailerUrl() { return trailerUrl; }
    public double getRating() { return rating; }
    public String getCast() { return cast; }


    public void setTitle(String title) { this.title = title; }
    public void setCategory(String category) { this.category = category; }
    public void setDescription(String description) { this.description = description; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setTrailerUrl(String trailerUrl) { this.trailerUrl = trailerUrl; }
    public void setCast(String cast) { this.cast = cast; }


    public void setRating(Object rating) {
        if (rating instanceof Number) {
            this.rating = ((Number) rating).doubleValue();
        } else if (rating instanceof String) {
            try {
                this.rating = Double.parseDouble((String) rating);
            } catch (Exception e) {
                this.rating = 0.0;
            }
        } else {
            this.rating = 0.0;
        }
    }
}
