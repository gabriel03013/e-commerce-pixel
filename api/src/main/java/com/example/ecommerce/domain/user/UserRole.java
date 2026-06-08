package com.example.ecommerce.domain.user;

public enum UserRole {
    admin("admin"),
    regular("regular");

    private String role;

    UserRole(String role){
        this.role = role;
    }
    public String getRole(){
        return role;
    }
}
