package com.ia.ia_base.models;

public class UnencryptedDocument extends Document {
    private int userId;
    private String plaintext;

    public UnencryptedDocument(){}

    public UnencryptedDocument(int id, String fileName, String createdAt, int userId, String plaintext){
        super(id, fileName, createdAt);
        this.userId = userId;
        this.plaintext = plaintext;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getPlaintext() {
        return plaintext;
    }

    public void setPlaintext(String plaintext) {
        this.plaintext = plaintext;
    }
}
