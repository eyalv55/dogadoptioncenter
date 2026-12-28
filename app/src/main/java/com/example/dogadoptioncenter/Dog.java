package com.example.dogadoptioncenter;

public class Dog {
    private String id;

    private String breed;
    private String name;
    private String size;
    private int age;

    public Dog(String name, String size, int age, String breed) {
        this.name = name;
        this.size = size;
        this.age = age;
        this.breed = breed;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public String getSize() {
        return size;
    }

    public int getAge() {
        return age;
    }

    public String getBreed() { return breed;}
}