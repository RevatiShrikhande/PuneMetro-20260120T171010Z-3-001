package com.example.punemetro;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class PastTicketAdapter extends RecyclerView.Adapter<PastTicketAdapter.PastTicketViewHolder> {

    private List<PastTicket> pastTicketList;

    public PastTicketAdapter(List<PastTicket> pastTicketList) {
        this.pastTicketList = pastTicketList;
    }

    @NonNull
    @Override
    public PastTicketViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_past_ticket, parent, false);
        return new PastTicketViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull PastTicketViewHolder holder, int position) {
        PastTicket ticket = pastTicketList.get(position);

        holder.fromText.setText("From: " + ticket.getFrom());
        holder.toText.setText("To: " + ticket.getTo());
        holder.fareText.setText("Fare: " + ticket.getFare());
        holder.noText.setText("Ticket No: " + ticket.getTicketNo());
        holder.dateText.setText("Date: " + ticket.getDate());
    }

    @Override
    public int getItemCount() {
        return pastTicketList.size();
    }

    public static class PastTicketViewHolder extends RecyclerView.ViewHolder {
        TextView fromText, toText, fareText, noText, dateText;

        public PastTicketViewHolder(View itemView) {
            super(itemView);
            fromText = itemView.findViewById(R.id.Past_from);
            toText = itemView.findViewById(R.id.Past_to);
            fareText = itemView.findViewById(R.id.Past_fare);
            noText = itemView.findViewById(R.id.Past_no);
            dateText = itemView.findViewById(R.id.Past_date);
        }
    }
}