package com.flowassist.service;
import com.flowassist.model.Ticket;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:flowtest;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop","flowassist.ai.enabled=false"})
class TicketServiceTest {
    @Autowired TicketService service;
    @Test void approvalCannotBeSkipped(){var t=service.create("Duplicate payment","I was charged twice");var id=t.getId();assertEquals(Ticket.Status.AWAITING_APPROVAL,service.process(id).getStatus());assertThrows(ResponseStatusException.class,()->service.resolve(id));assertEquals(Ticket.Status.APPROVED,service.decide(id,true).getStatus());assertEquals(Ticket.Status.RESOLVED,service.resolve(id).getStatus());}
    @Test void lowRiskCanBeResolved(){var id=service.create("Password","I forgot my password").getId();assertEquals(Ticket.Status.ASSIGNED,service.process(id).getStatus());assertEquals(Ticket.Status.RESOLVED,service.resolve(id).getStatus());}
}
