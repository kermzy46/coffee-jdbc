package com.coffee.model;

public class CoffeeType {
    private int id;
    private int plantationId;
    private String roastProfile;
    private String tasteDescriptor;

    public CoffeeType() {}
    public CoffeeType(int plantationId, String roastProfile, String tasteDescriptor) {
        this.plantationId    = plantationId;
        this.roastProfile    = roastProfile;
        this.tasteDescriptor = tasteDescriptor;
    }
    public CoffeeType(int id, int plantationId, String roastProfile, String tasteDescriptor) {
        this(plantationId, roastProfile, tasteDescriptor);
        this.id = id;
    }

    public int    getId()                             { return id; }
    public void   setId(int id)                       { this.id = id; }
    public int    getPlantationId()                   { return plantationId; }
    public void   setPlantationId(int plantationId)   { this.plantationId = plantationId; }
    public String getRoastProfile()                   { return roastProfile; }
    public void   setRoastProfile(String roastProfile){ this.roastProfile = roastProfile; }
    public String getTasteDescriptor()                { return tasteDescriptor; }
    public void   setTasteDescriptor(String tasteDescriptor) { this.tasteDescriptor = tasteDescriptor; }

    @Override
    public String toString() {
        return "CoffeeType{id=" + id + ", roastProfile='" + roastProfile
                + "', taste='" + tasteDescriptor + "'}";
    }
}
