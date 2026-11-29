package com.panalsuite.ticketservice.dto;

import com.panalsuite.ticketservice.model.TicketComment;

import java.time.format.DateTimeFormatter;

public record CommentResponse(
        Long id,
        String ticketId,
        String author,
        String text,
        String date
) {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static CommentResponse from(TicketComment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getTicketId(),
                comment.getAuthor(),
                comment.getText(),
                comment.getCreatedAt().format(FORMAT)
        );
    }
}
