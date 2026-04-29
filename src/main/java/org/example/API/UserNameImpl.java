package org.example.API;

import org.example.Annotations.Auth;
import org.example.Annotations.Log;

import java.util.ArrayList;

public class UserNameImpl implements UserNameInterface {

    private static final ArrayList<String> list = new ArrayList<>();

    private static final UserNameImpl instance = new UserNameImpl();
    public static UserNameImpl getInstance() {
        return instance;
    }
    private UserNameImpl() {}

    @Auth
    public void save(String s){
        list.add(s);
    }

    public ArrayList<String> all(){
        return list;
    }

    @Log
    public String sayMyName(){
        return "Yu are right";
    }
}