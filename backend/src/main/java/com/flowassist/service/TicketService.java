package com.flowassist.service;
import com.flowassist.model.Ticket;
import com.flowassist.model.Ticket.Status;
import com.flowassist.repository.TicketRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@Service
public class TicketService {
    private final TicketRepository repository;
    private final AiTriage ai;
    private final PolicyCatalog policies;
    public TicketService(TicketRepository repository,AiTriage ai,PolicyCatalog policies){this.repository=repository;this.ai=ai;this.policies=policies;}
    public List<Ticket> list(){return repository.findAll(Sort.by(Sort.Direction.DESC,"id"));}
    public Ticket get(Long id){return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Ticket not found"));}
    public Ticket create(String title,String description){return repository.save(new Ticket(title.trim(),description.trim()));}
    @Transactional public Ticket process(Long id){
        Ticket ticket=get(id); require(ticket,Status.OPEN);
        long start=System.nanoTime();
        String text=ticket.getTitle()+"\n"+ticket.getDescription();
        var outcome=ai.analyze(text); var assessment=outcome.assessment(); var policy=policies.find(assessment.category());
        boolean review=policy.approval()||TriageRules.requiresApproval(text,assessment.category(),assessment.priority())||outcome.mode().equals("RULE_FALLBACK");
        String action=review?"Human review required. "+policy.action():policy.action();
        ticket.apply(assessment.category(),assessment.priority(),policy.department(),policy.id(),policy.text(),action,review,outcome.mode(),(System.nanoTime()-start)/1_000_000);
        return repository.save(ticket);
    }
    @Transactional public Ticket decide(Long id,boolean approved){Ticket t=get(id);require(t,Status.AWAITING_APPROVAL);t.setStatus(approved?Status.APPROVED:Status.REJECTED);t.log("Local demo decision recorded; no refund or external operation performed");return repository.save(t);}
    @Transactional public Ticket resolve(Long id){Ticket t=get(id);if(t.getStatus()!=Status.ASSIGNED&&t.getStatus()!=Status.APPROVED)throw conflict("Only assigned or approved tickets can be resolved");t.setStatus(Status.RESOLVED);return repository.save(t);}
    private void require(Ticket ticket,Status expected){if(ticket.getStatus()!=expected)throw conflict("Expected status "+expected);}
    private ResponseStatusException conflict(String reason){return new ResponseStatusException(HttpStatus.CONFLICT,reason);}
}
