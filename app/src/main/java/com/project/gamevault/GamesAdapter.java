package com.project.gamevault;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class GamesAdapter extends RecyclerView.Adapter<GamesAdapter.GameViewHolder> {

    private List<GamesModel> gamesList;
    private OnGameClickListener listener;

    public interface OnGameClickListener {
        void onGameClick(GamesModel game);
        void onDetailsClick(GamesModel game);
        void onEditClick(GamesModel game);
        void onDeleteClick(GamesModel game);
    }

    public GamesAdapter() {
        this.gamesList = new ArrayList<>();
    }

    public void setOnGameClickListener(OnGameClickListener listener) {
        this.listener = listener;
    }

    public void setGamesList(List<GamesModel> gamesList) {
        this.gamesList = gamesList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.game_item, parent, false);
        return new GameViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GameViewHolder holder, int position) {
        GamesModel game = gamesList.get(position);

        holder.titleText.setText(game.getTitle());
        //holder.descriptionText.setText(game.getDescription());
        holder.genreText.setText(game.getGenre());
        holder.rateText.setText("10/" + game.getRate());
        holder.statusText.setText(game.getStatus());

        // Display image from Base64
        if (game.getImageUrl() != null && !game.getImageUrl().isEmpty()) {
            displayImageFromBase64(game.getImageUrl(), holder.gameImage);
        } else {
            holder.gameImage.setImageResource(R.drawable.ic_launcher_background);
        }
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onGameClick(game);
            }
        });
        //part of button
        holder.btnDetails.setOnClickListener(v->{
            if(listener!=null){
                listener.onDetailsClick(game);
            }
        });
        holder.btnEdit.setOnClickListener(v->{
            if(listener!=null){
                listener.onEditClick(game);
            }
        });
        holder.btnDelete.setOnClickListener(v->{
            if(listener!=null){
                listener.onDeleteClick(game);
            }
        });

    }

    @Override
    public int getItemCount() {
        return gamesList.size();
    }

    private void displayImageFromBase64(String base64String, ImageView imageView) {
        try {
            byte[] decodedBytes = Base64.decode(base64String, Base64.DEFAULT);
            Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
            imageView.setImageBitmap(bitmap);
        } catch (Exception e) {
            e.printStackTrace();
            imageView.setImageResource(R.drawable.ic_launcher_background);
        }
    }

    static class GameViewHolder extends RecyclerView.ViewHolder {
        ImageView gameImage;
        TextView titleText;
        //TextView descriptionText;
        TextView genreText;
        TextView rateText;
        TextView statusText;
        Button btnDetails,btnEdit,btnDelete;

        GameViewHolder(@NonNull View itemView) {
            super(itemView);
            gameImage = itemView.findViewById(R.id.gameImageView);
            titleText = itemView.findViewById(R.id.gameTitleText);
            //descriptionText = itemView.findViewById(R.id.gameDescriptionText);
            genreText = itemView.findViewById(R.id.gameGenreText);
            rateText = itemView.findViewById(R.id.gameRateText);
            statusText = itemView.findViewById(R.id.gameStatusText);
            //add button in the viewHolder
            btnDetails=itemView.findViewById(R.id.btnDetails);
            btnEdit=itemView.findViewById(R.id.btnEdit);
            btnDelete=itemView.findViewById(R.id.btnDelete);

        }
    }
}