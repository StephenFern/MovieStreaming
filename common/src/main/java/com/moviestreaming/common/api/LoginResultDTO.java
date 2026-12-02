package com.moviestreaming.common.api;

import java.io.Serializable;

public class LoginResultDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String sessionId;
    private UserDTO user;

    public LoginResultDTO() {
    }

    public LoginResultDTO(String sessionId, UserDTO user) {
        this.sessionId = sessionId;
        this.user = user;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
    }
}
