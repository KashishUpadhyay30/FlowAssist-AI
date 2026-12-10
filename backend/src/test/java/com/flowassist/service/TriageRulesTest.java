package com.flowassist.service;
import com.flowassist.model.Ticket.Category;
import com.flowassist.model.Ticket.Priority;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class TriageRulesTest {
    @Test void paymentRequiresReview(){var r=TriageRules.classify("charged twice");assertEquals(Category.BILLING,r.category());assertTrue(TriageRules.requiresApproval("charged twice",r.category(),r.priority()));}
    @Test void passwordCanBeAssigned(){var r=TriageRules.classify("forgot password");assertEquals(Category.ACCOUNT,r.category());assertFalse(TriageRules.requiresApproval("forgot password",r.category(),r.priority()));}
    @Test void outageIsCritical(){var r=TriageRules.classify("entire company cannot log in");assertEquals(Priority.CRITICAL,r.priority());}
    @Test void modelCannotBypassPaymentGuardrail(){assertTrue(TriageRules.requiresApproval("refund my money",Category.GENERAL,Priority.LOW));}
}
