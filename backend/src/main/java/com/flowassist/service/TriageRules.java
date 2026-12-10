package com.flowassist.service;
import com.flowassist.model.Ticket.Category;
import com.flowassist.model.Ticket.Priority;
import java.util.Locale;
public final class TriageRules {
    private TriageRules() {}
    public record Assessment(Category category, Priority priority) {}
    public static boolean contains(String text,String... words) { for(String word:words) if(text.contains(word)) return true; return false; }
    public static Assessment classify(String text) {
        String s=text.toLowerCase(Locale.ROOT);
        if(contains(s,"refund","payment","charged","billing","invoice","credit card","chargeback")) return new Assessment(Category.BILLING,Priority.HIGH);
        if(contains(s,"outage","all users","entire company","data breach","security breach","service down","system down")) return new Assessment(Category.TECHNICAL,Priority.CRITICAL);
        if(contains(s,"password","login","log in","locked","account access")) return new Assessment(Category.ACCOUNT,Priority.LOW);
        if(contains(s,"crash","error","bug","not working","slow","fails")) return new Assessment(Category.TECHNICAL,Priority.MEDIUM);
        return new Assessment(Category.GENERAL,Priority.MEDIUM);
    }
    // Independent of model output: financial, security and critical cases require review.
    public static boolean requiresApproval(String text,Category category,Priority priority) {
        String s=text.toLowerCase(Locale.ROOT);
        return category==Category.BILLING || priority==Priority.CRITICAL || contains(s,"refund","payment","charged","billing","invoice","credit card","chargeback","delete account","security","breach","outage","all users","entire company","service down","system down");
    }
}
