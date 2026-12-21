package entities;

import lombok.Getter;

public class User {
    @Getter
    private String name;
    private String email;
    private String number;

    public User(String name, String email, String number) {
        this.name = name;
        this.email = email;
        this.number = number;
    }

    @Override
    public String toString() {
        return "name= " + name ;
    }
}
