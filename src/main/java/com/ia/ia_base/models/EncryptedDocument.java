package com.ia.ia_base.models;

public class EncryptedDocument extends Document{
    private int keyId;
    private int authenticationTag;
    private int initializationVector;
    private String ciphertext;

    public EncryptedDocument(){}

    public EncryptedDocument(int id, String fileName, String createdAt, int keyId, int authenticationTag, int initializationVector, String ciphertext){
        super(id, fileName, createdAt);
        this.keyId = keyId;
        this.authenticationTag = authenticationTag;
        this.initializationVector = initializationVector;
        this.ciphertext = ciphertext;
    }

    public int getKeyId() {
        return keyId;
    }

    public void setKeyId(int keyId) {
        this.keyId = keyId;
    }

    public int getAuthenticationTag() {
        return authenticationTag;
    }

    public void setAuthenticationTag(int authenticationTag) {
        this.authenticationTag = authenticationTag;
    }

    public int getInitializationVector() {
        return initializationVector;
    }

    public void setInitializationVector(int initializationVector) {
        this.initializationVector = initializationVector;
    }

    public String getCiphertext() {
        return ciphertext;
    }

    public void setCiphertext(String ciphertext) {
        this.ciphertext = ciphertext;
    }
}
