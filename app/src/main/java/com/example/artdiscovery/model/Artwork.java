package com.example.artdiscovery.model;

import com.example.artdiscovery.ArtworkApi;

public class Artwork {
    private String id;
    private String title;
    private String artist;
    private String dateDisplay;
    private String imageUrl;

    public Artwork() {
    }

    public Artwork(String id, String title, String artist, String dateDisplay, String imageUrl) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.dateDisplay = dateDisplay;
        this.imageUrl = imageUrl;
    }

    public static Artwork fromApiArtwork(ArtworkApi.Artwork apiArtwork) {
        if (apiArtwork == null) {
            return null;
        }
        String imageUrl = "";
        if (apiArtwork.imageId != null && !apiArtwork.imageId.trim().isEmpty()) {
            imageUrl = "https://www.artic.edu/iiif/2/"
                    + apiArtwork.imageId.trim()
                    + "/full/843,/0/default.jpg";
        }
        return new Artwork(
                String.valueOf(apiArtwork.id),
                apiArtwork.title != null ? apiArtwork.title : "",
                apiArtwork.artistTitle != null ? apiArtwork.artistTitle : "",
                apiArtwork.dateDisplay != null ? apiArtwork.dateDisplay : "",
                imageUrl
        );
    }

    public String extractImageId() {
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            return "";
        }
        String trimmed = imageUrl.trim();
        String marker = "/iiif/2/";
        int idx = trimmed.indexOf(marker);
        if (idx >= 0) {
            String rest = trimmed.substring(idx + marker.length());
            int slashIdx = rest.indexOf('/');
            return slashIdx >= 0 ? rest.substring(0, slashIdx) : rest;
        }
        return trimmed;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public String getDateDisplay() {
        return dateDisplay;
    }

    public void setDateDisplay(String dateDisplay) {
        this.dateDisplay = dateDisplay;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}