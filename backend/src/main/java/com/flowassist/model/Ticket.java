package com.flowassist.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Ticket {
    public enum Category { BILLING, ACCOUNT, TECHNICAL, GENERAL }
    public enum Priority { LOW, MEDIUM, HIGH, CRITICAL }
    public enum Status { OPEN, ASSIGNED, AWAITING_APPROVAL, APPROVED, REJECTED, RESOLVED }
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Version private Long version;
    @Column(nullable=false, length=150) private String title;
    @Column(nullable=false, length=2000) private String description;
    @Enumerated(EnumType.STRING) private Category category;
    @Enumerated(EnumType.STRING) private Priority priority;
    @Enumerated(EnumType.STRING) private Status status = Status.OPEN;
    private String department;
    private String policyId;
    @Column(length=1000) private String policy;
    @Column(length=1000) private String recommendation;
    private String processingMode;
    private String retrievalMode;
    private String draftMode;
    @Column(length=1600) private String evidenceDraft;
    @ElementCollection(fetch=FetchType.EAGER)
    @CollectionTable(name="ticket_policy_evidence",joinColumns=@JoinColumn(name="ticket_id"))
    @OrderColumn(name="source_order")
    private List<PolicyEvidence> evidence = new ArrayList<>();
    private Long latencyMs;
    private Instant createdAt = Instant.now();
    @ElementCollection(fetch=FetchType.EAGER)
    @OrderColumn(name="event_order")
    @Column(length=500)
    private List<String> audit = new ArrayList<>();
    protected Ticket() {}
    public Ticket(String title, String description) { this.title=title; this.description=description; log("Ticket created"); }
    public void log(String event) { audit.add(Instant.now()+" | "+event); }
    public void apply(Category category, Priority priority, String department, String policyId, String policy, String recommendation, boolean approval, String mode, long latencyMs) {
        this.category=category; this.priority=priority; this.department=department; this.policyId=policyId; this.policy=policy;
        this.recommendation=recommendation; this.processingMode=mode; this.latencyMs=latencyMs;
        this.status=approval?Status.AWAITING_APPROVAL:Status.ASSIGNED;
        log("Routed to "+department+"; policy "+policyId+"; "+mode+"; "+latencyMs+" ms");
        log(approval?"Approval required by backend guardrail":"Assigned for review; no external action executed");
    }
    public void recordEvidence(String mode,List<PolicyEvidence> sources,String draftMode,String draft) {
        this.retrievalMode=mode; this.evidence.clear();this.evidence.addAll(sources);
        this.draftMode=draftMode;this.evidenceDraft=draft;
        log("Policy retrieval: "+mode+"; sources: "+sources.stream().map(PolicyEvidence::getSourceId).toList());
        log("Evidence draft: "+draftMode+"; advisory only");
    }
    public String getRetrievalMode(){return retrievalMode;}
    public String getDraftMode(){return draftMode;}
    public String getEvidenceDraft(){return evidenceDraft;}
    public List<PolicyEvidence> getEvidence(){return List.copyOf(evidence);}
    public void setStatus(Status status) { this.status=status; log("Status changed to "+status); }
    public Long getId(){return id;} public String getTitle(){return title;} public String getDescription(){return description;}
    public Category getCategory(){return category;} public Priority getPriority(){return priority;} public Status getStatus(){return status;}
    public String getDepartment(){return department;} public String getPolicyId(){return policyId;} public String getPolicy(){return policy;}
    public String getRecommendation(){return recommendation;} public String getProcessingMode(){return processingMode;}
    public Long getLatencyMs(){return latencyMs;} public Instant getCreatedAt(){return createdAt;}
    public List<String> getAudit(){return List.copyOf(audit);}
}
