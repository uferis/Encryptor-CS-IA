package com.ia.ia_base.models;

public abstract class Document {
    private int docId;
    private String fileName;
    private String createdAt;

    public Document(){}

    public Document (int id, String fileName, String createdAt){
        this.docId = id;
        this.fileName = fileName;
        this.createdAt = createdAt;
    }

    public int getDocId() {
        return docId;
    }

    public void setDocId(int docId) {
        this.docId = docId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
