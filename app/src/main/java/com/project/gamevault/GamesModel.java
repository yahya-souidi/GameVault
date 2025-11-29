package com.project.gamevault;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

public class GamesModel implements Parcelable {
    public String gameid;
    public String title;
    public String description;
    public String rate;
    public String genre;
    public String imageUrl;
    public String status;
    public String userId;

    public GamesModel() {
    }

    public GamesModel(String gameid, String title, String description, String rate, String genre, String imageUrl, String status, String userId) {
        this.gameid = gameid;
        this.title = title;
        this.description = description;
        this.rate = rate;
        this.genre = genre;
        this.imageUrl = imageUrl;
        this.status = status;
        this.userId = userId;
    }

    protected GamesModel(Parcel in) {
        this.gameid = in.readString();
        this.title = in.readString();
        this.description = in.readString();
        this.rate = in.readString();
        this.genre = in.readString();
        this.imageUrl = in.readString();
        this.status = in.readString();
        this.userId = in.readString();
    }

    public String getGameid() {
        return gameid;
    }

    public void setGameid(String gameid) {
        this.gameid = gameid;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getRate() {
        return rate;
    }

    public void setRate(String rate) {
        this.rate = rate;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public static final Creator<GamesModel> CREATOR = new Creator<GamesModel>() {
        @Override
        public GamesModel createFromParcel(Parcel in) {
            return new GamesModel(in);
        }

        @Override
        public GamesModel[] newArray(int size) {
            return new GamesModel[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(gameid);
        dest.writeString(title);
        dest.writeString(description);
        dest.writeString(rate);
        dest.writeString(genre);
        dest.writeString(imageUrl);
        dest.writeString(status);
        dest.writeString(userId);
    }
}