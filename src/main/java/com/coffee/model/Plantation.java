package com.coffee.model;

public class Plantation {
    private int id;
    private String country;

    public Plantation() {}
    public Plantation(String country) { this.country = country; }
    public Plantation(int id, String country) { this.id = id; this.country = country; }

    public int getId()            { return id; }
    public void setId(int id)     { this.id = id; }
    public String getCountry()    { return country; }
    public void setCountry(String country) { this.country = country; }

    @Override
    public String toString() {
        return "Plantation{id=" + id + ", country='" + country + "'}";
    }
}
