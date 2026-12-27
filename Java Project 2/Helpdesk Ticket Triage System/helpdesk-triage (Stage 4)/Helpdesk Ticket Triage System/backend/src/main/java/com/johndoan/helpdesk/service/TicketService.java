package com.johndoan.helpdesk.service;

import com.johndoan.helpdesk.domain.Priority;
import com.johndoan.helpdesk.domain.Ticket;
import com.johndoan.helpdesk.domain.TicketStatus;
import com.johndoan.helpdesk.exception.BadRequestException;
import com.johndoan.helpdesk.exception.NotFoundException;
import com.johndoan.helpdesk.repo.TicketRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }

    public Ticket getTicketById(long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Ticket not found: " + id));
    }

    public Ticket createTicket(String title, String description, Priority priority) {
        Ticket ticket = new Ticket(title, description, priority, TicketStatus.NEW); // change OPEN if needed
        return ticketRepository.save(ticket);
    }

    public Ticket updateTicket(long id, String title, String description, Priority priority, TicketStatus status) {
        Ticket existing = getTicketById(id);

        existing.setTitle(title);
        existing.setDescription(description);
        existing.setPriority(priority);
        existing.setStatus(status);

        return ticketRepository.save(existing);
    }

    public Ticket patchTicket(long id, String title, String description, Priority priority, TicketStatus status) {
        Ticket existing = getTicketById(id);

        // The PATCH handler skips bean validation, so check these here, before changing anything.
        checkText("title", title, Ticket.MAX_TITLE_LENGTH);
        checkText("description", description, Ticket.MAX_DESCRIPTION_LENGTH);

        if (title != null) existing.setTitle(title);
        if (description != null) existing.setDescription(description);
        if (priority != null) existing.setPriority(priority);
        if (status != null) existing.setStatus(status);

        return ticketRepository.save(existing);
    }

    /** Applies UpdateTicketRequest's text rules to a field that was sent, and reports the first problem. */
    private static void checkText(String field, String value, int maxLength) {
        if (value == null) return;
        if (value.isBlank()) {
            throw new BadRequestException(field + ": must not be blank");
        }
        if (value.length() > maxLength) {
            throw new BadRequestException(field + ": must be 1 to " + maxLength + " characters");
        }
    }

    public void deleteTicket(long id) {
        if (!ticketRepository.existsById(id)) {
            throw new NotFoundException("Ticket not found: " + id);
        }
        ticketRepository.deleteById(id);
    }
}