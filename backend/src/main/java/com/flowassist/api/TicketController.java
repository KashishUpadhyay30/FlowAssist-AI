package com.flowassist.api;
import com.flowassist.model.Ticket;
import com.flowassist.service.AiTriage;
import com.flowassist.service.TicketService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
@RestController @RequestMapping("/api")
public class TicketController {
    private final TicketService service; private final AiTriage ai;
    public TicketController(TicketService service,AiTriage ai){this.service=service;this.ai=ai;}
    public record CreateTicket(@NotBlank @Size(max=150) String title,@NotBlank @Size(max=2000) String description){}
    public record Decision(@NotNull Boolean approved){}
    @GetMapping("/health") public Map<String,Object> health(){return Map.of("status","UP","aiEnabled",ai.isEnabled());}
    @GetMapping("/tickets") public List<Ticket> list(){return service.list();}
    @GetMapping("/tickets/{id}") public Ticket get(@PathVariable Long id){return service.get(id);}
    @PostMapping("/tickets") @ResponseStatus(HttpStatus.CREATED) public Ticket create(@Valid @RequestBody CreateTicket body){return service.create(body.title(),body.description());}
    @PostMapping("/tickets/{id}/process") public Ticket process(@PathVariable Long id){return service.process(id);}
    @PostMapping("/tickets/{id}/decision") public Ticket decide(@PathVariable Long id,@Valid @RequestBody Decision body){return service.decide(id,body.approved());}
    @PostMapping("/tickets/{id}/resolve") public Ticket resolve(@PathVariable Long id){return service.resolve(id);}
}
