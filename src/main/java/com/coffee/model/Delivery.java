package com.coffee.model;

import java.time.OffsetDateTime;

public class Delivery {
    private int            id;
    private int            clientId;
    private int            coffeeTypeId;
    private OffsetDateTime date;
    private String         review;

    public Delivery() {}
    public Delivery(int clientId, int coffeeTypeId, OffsetDateTime date, String review) {
        this.clientId     = clientId;
        this.coffeeTypeId = coffeeTypeId;
        this.date         = date;
        this.review       = review;
    }
    public Delivery(int id, int clientId, int coffeeTypeId, OffsetDateTime date, String review) {
        this(clientId, coffeeTypeId, date, review);
        this.id = id;
    }

    public int            getId()                          { return id; }
    public void           setId(int id)                    { this.id = id; }
    public int            getClientId()                    { return clientId; }
    public void           setClientId(int clientId)        { this.clientId = clientId; }
    public int            getCoffeeTypeId()                { return coffeeTypeId; }
    public void           setCoffeeTypeId(int coffeeTypeId){ this.coffeeTypeId = coffeeTypeId; }
    public OffsetDateTime getDate()                        { return date; }
    public void           setDate(OffsetDateTime date)     { this.date = date; }
    public String         getReview()                      { return review; }
    public void           setReview(String review)         { this.review = review; }

    @Override
    public String toString() {
        return "Delivery{id=" + id + ", clientId=" + clientId
                + ", typeId=" + coffeeTypeId + ", date=" + date + "}";
    }
}
