package com.example.spoonful.Model;


public class User {
    private String nom, prenom, email, password;

    public User(String nom, String prenom, String email, String password) {
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.password = password;
    }

    public String getNom()      { return nom; }
    public String getPrenom()   { return prenom; }
    public String getEmail()    { return email; }
    public String getPassword() { return password; }

    public void setNom(String nom)         { this.nom = nom; }
    public void setPrenom(String prenom)   { this.prenom = prenom; }
    public void setEmail(String email)     { this.email = email; }
    public void setPassword(String password){ this.password = password; }
}