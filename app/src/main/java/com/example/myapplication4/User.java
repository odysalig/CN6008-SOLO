//Μοντέλο χρήστη
package com.example.myapplication4;

public class User {
    //Βασικά στοιχεία χρήστη
    public String name;
    public String email;

    public User() {
    }

    public User(String name, String email) {
        this.name = name;
        this.email = email;
    }
}