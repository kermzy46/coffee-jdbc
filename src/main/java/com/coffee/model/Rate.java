package com.coffee.model;

public class Rate {
    private int id;
    private int sendingFrequency;  // дней между посылками
    private int volumeOfSupplies;  // граммов в посылке

    public Rate() {}
    public Rate(int sendingFrequency, int volumeOfSupplies) {
        this.sendingFrequency = sendingFrequency;
        this.volumeOfSupplies = volumeOfSupplies;
    }
    public Rate(int id, int sendingFrequency, int volumeOfSupplies) {
        this(sendingFrequency, volumeOfSupplies);
        this.id = id;
    }

    public int  getId()                                  { return id; }
    public void setId(int id)                            { this.id = id; }
    public int  getSendingFrequency()                    { return sendingFrequency; }
    public void setSendingFrequency(int sendingFrequency){ this.sendingFrequency = sendingFrequency; }
    public int  getVolumeOfSupplies()                    { return volumeOfSupplies; }
    public void setVolumeOfSupplies(int volumeOfSupplies){ this.volumeOfSupplies = volumeOfSupplies; }

    public String describe() {
        String freq = sendingFrequency == 7 ? "раз в неделю"
                    : sendingFrequency == 14 ? "раз в 2 недели"
                    : "раз в " + sendingFrequency + " дн.";
        return freq + ", " + volumeOfSupplies + " г";
    }

    @Override
    public String toString() {
        return "Rate{id=" + id + ", freq=" + sendingFrequency + "дн, vol=" + volumeOfSupplies + "г}";
    }
}
