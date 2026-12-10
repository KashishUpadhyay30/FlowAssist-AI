package com.flowassist.service;
import com.flowassist.model.Ticket.Category;
import org.springframework.stereotype.Component;
@Component
public class PolicyCatalog {
    public record Policy(String id,String department,String text,String action,boolean approval) {}
    public Policy find(Category category) {
        return switch(category) {
            case BILLING -> new Policy("FIN-01","Finance","Verify payment records and obtain approval before any refund or billing change.","Request finance review; verify payment records before any refund.",true);
            case ACCOUNT -> new Policy("ACC-01","IT Support","Use verified self-service password reset. Never request passwords or OTPs.","Direct customer to the verified account recovery process.",false);
            case TECHNICAL -> new Policy("TEC-01","Engineering","Collect error details; escalate critical incidents to an authorized operator.","Route to engineering for investigation; escalate if critical.",false);
            case GENERAL -> new Policy("GEN-01","Customer Support","Review the request and respond only with verified information.","Assign to a support representative for review.",false);
        };
    }
}
