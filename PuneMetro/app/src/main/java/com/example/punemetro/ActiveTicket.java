package com.example.punemetro;

public class ActiveTicket {
    private String from;
    private String to;
    private String fare;
    private String ticketNo;
    private String date;

    public ActiveTicket(String from, String to, String fare, String ticketNo, String date) {
        this.from = from;
        this.to = to;
        this.fare = fare;
        this.ticketNo = ticketNo;
        this.date = date;
    }

    public String getFrom() {
        return from;
    }

    public String getTo() {
        return to;
    }

    public String getFare() {
        return fare;
    }

    public String getTicketNo() {
        return ticketNo;
    }

    public String getDate() {
        return date;
    }
}