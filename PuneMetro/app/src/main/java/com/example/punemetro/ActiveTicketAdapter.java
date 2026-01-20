package com.example.punemetro;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ActiveTicketAdapter extends RecyclerView.Adapter<ActiveTicketAdapter.ActiveTicketViewHolder> {

    private List<ActiveTicket> activeTicketList;

    public ActiveTicketAdapter(List<ActiveTicket> activeTicketList) {
        this.activeTicketList = activeTicketList;
    }

    @NonNull
    @Override
    public ActiveTicketViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_active_ticket, parent, false);
        return new ActiveTicketViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ActiveTicketViewHolder holder, int position) {
        ActiveTicket activeTicket = activeTicketList.get(position);

        holder.fromText.setText("From: " + activeTicket.getFrom());
        holder.toText.setText("To: " + activeTicket.getTo());
        holder.fareText.setText("Fare: " + activeTicket.getFare());
        holder.noText.setText("No: " + activeTicket.getTicketNo());
        holder.dateText.setText("Date: " + activeTicket.getDate());
    }

    @Override
    public int getItemCount() {
        return activeTicketList.size();
    }

    public static class ActiveTicketViewHolder extends RecyclerView.ViewHolder {
        TextView fromText, toText, fareText, noText, dateText;
        Button b;

        public ActiveTicketViewHolder(View itemView) {
            super(itemView);
            fromText = itemView.findViewById(R.id.ActiveFrom);
            toText = itemView.findViewById(R.id.ActiveTo);
            fareText = itemView.findViewById(R.id.ActiveFare);
            noText = itemView.findViewById(R.id.ActiveNo);
            dateText = itemView.findViewById(R.id.ActiveDate);




        }
    }
}