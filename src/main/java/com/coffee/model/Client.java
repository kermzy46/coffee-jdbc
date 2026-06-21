package com.coffee.model;

public class Client {
    private int    id;
    private int    rateId;
    private String tastePreferences;
    private String orderHistory;

    public Client() {}
    public Client(int rateId, String tastePreferences, String orderHistory) {
        this.rateId           = rateId;
        this.tastePreferences = tastePreferences;
        this.orderHistory     = orderHistory;
    }
    public Client(int id, int rateId, String tastePreferences, String orderHistory) {
        this(rateId, tastePreferences, orderHistory);
        this.id = id;
    }

    public int    getId()                                    { return id; }
    public void   setId(int id)                              { this.id = id; }
    public int    getRateId()                                { return rateId; }
    public void   setRateId(int rateId)                      { this.rateId = rateId; }
    public String getTastePreferences()                      { return tastePreferences; }
    public void   setTastePreferences(String tastePreferences){ this.tastePreferences = tastePreferences; }
    public String getOrderHistory()                          { return orderHistory; }
    public void   setOrderHistory(String orderHistory)       { this.orderHistory = orderHistory; }

    @Override
    public String toString() {
        return "Client{id=" + id + ", rateId=" + rateId
                + ", prefs='" + tastePreferences + "'}";
    }
}
