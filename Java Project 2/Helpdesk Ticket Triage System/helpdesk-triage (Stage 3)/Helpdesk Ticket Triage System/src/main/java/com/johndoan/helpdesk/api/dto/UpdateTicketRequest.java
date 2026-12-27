package com.johndoan.helpdesk.api.dto;

import com.johndoan.helpdesk.domain.Priority;
import com.johndoan.helpdesk.domain.Ticket;
import com.johndoan.helpdesk.domain.TicketStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class UpdateTicketRequest {
    @NotBlank
    @Size(min = 1, max = Ticket.MAX_TITLE_LENGTH, message = "must be 1 to {max} characters")
    private String title;

    @NotBlank
    @Size(min = 1, max = Ticket.MAX_DESCRIPTION_LENGTH, message = "must be 1 to {max} characters")
    private String description;

    @NotNull
    private Priority priority;

    @NotNull
    private TicketStatus status;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public TicketStatus getStatus() { return status; }
    public void setStatus(TicketStatus status) { this.status = status; }
}