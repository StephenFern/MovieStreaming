package com.moviestreaming.rest.resource;

/** POST body for /api/auth/register and /api/auth/login. */
public class CredentialsRequest {

    private String email;
    private String password;

    public CredentialsRequest() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
