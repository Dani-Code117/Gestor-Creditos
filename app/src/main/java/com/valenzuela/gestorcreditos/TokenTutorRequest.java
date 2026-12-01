package com.valenzuela.gestorcreditos;

public class TokenTutorRequest {
    private int id_tutor;
    private String fcm_token;

    public TokenTutorRequest(int id_tutor, String fcm_token) {
        this.id_tutor = id_tutor;
        this.fcm_token = fcm_token;
    }

    public int getId_tutor() {
        return id_tutor;
    }

    public String getFcm_token() {
        return fcm_token;
    }
}
