package com.flowassist.model;

import jakarta.persistence.*;

@Embeddable
public class PolicyEvidence {
    private String sourceId;
    private String title;
    @Column(length=1000) private String excerpt;
    private double similarity;
    protected PolicyEvidence() {}
    public PolicyEvidence(String sourceId,String title,String excerpt,double similarity){this.sourceId=sourceId;this.title=title;this.excerpt=excerpt;this.similarity=similarity;}
    public String getSourceId(){return sourceId;}
    public String getTitle(){return title;}
    public String getExcerpt(){return excerpt;}
    public double getSimilarity(){return similarity;}
}
