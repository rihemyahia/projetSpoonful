package com.example.spoonful;

import com.example.spoonful.Model.User;

import java.util.ArrayList;

public class UserRepository {
    public static final ArrayList<User> users = new ArrayList<>();


 static {
     users.add(new User("yahia","Rihem","yahiarihem377@gmail.com","rihem123"));

 }



}
