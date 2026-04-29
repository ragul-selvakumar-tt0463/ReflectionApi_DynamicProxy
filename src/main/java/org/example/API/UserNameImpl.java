package org.example.API;

import org.example.Annotations.Auth;
import org.example.Annotations.Log;
import org.example.annotations.Loggable;
import org.example.annotations.Timed;

import java.util.ArrayList;

public class UserNameImpl implements UserNameInterface {

    private static final ArrayList<String> list = new ArrayList<>();

    private static final UserNameImpl instance = new UserNameImpl();
    public static UserNameImpl getInstance() {
        return instance;
    }
    private UserNameImpl() {}

    @Auth
    @Loggable
    public void save(String s){
        list.add(s);
    }

    @Timed
    public ArrayList<String> all(){
        return list;
    }

    @Log
    @Loggable
    @Timed
    public String sayMyName(){
        return "You are right";
    }
}