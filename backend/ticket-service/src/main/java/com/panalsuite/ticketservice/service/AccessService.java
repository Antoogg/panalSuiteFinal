package com.panalsuite.ticketservice.service;

import com.panalsuite.ticketservice.dto.TicketResponse;
import com.panalsuite.ticketservice.exception.BusinessRuleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.ResourceAccessException;
import java.util.Arrays;

@Service
public class AccessService {
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
    public record Actor(String id, String name, String email, String role) {}
    private final RestClient users;

    public AccessService(@Value("${panalsuite.users.url:http://localhost:8082}") String url) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);
        users = RestClient.builder().baseUrl(url).requestFactory(factory).build();
    }

    public Actor authenticate(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer "))
            throw new BusinessRuleException("Debes iniciar sesión", HttpStatus.UNAUTHORIZED);
        try {
            Actor actor = users.get().uri("/v1/auth/me").header("Authorization", authorization).retrieve().body(Actor.class);
            if (actor == null || actor.email() == null || actor.role() == null)
                throw new BusinessRuleException("Sesión inválida", HttpStatus.UNAUTHORIZED);
            return actor;
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 401 || ex.getStatusCode().value() == 403)
                throw new BusinessRuleException("Sesión inválida o expirada", HttpStatus.UNAUTHORIZED);
            throw new BusinessRuleException("Servicio de usuarios no disponible", HttpStatus.SERVICE_UNAVAILABLE);
        } catch (ResourceAccessException ex) {
            throw new BusinessRuleException("Servicio de usuarios no disponible", HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    public void allow(Actor actor, String... roles) {
        if (!Arrays.asList(roles).contains(actor.role()))
            throw new BusinessRuleException("No tienes permiso para esta acción", HttpStatus.FORBIDDEN);
    }

    public void view(Actor actor, TicketResponse ticket) {
        if ("APPLICANT".equals(actor.role()) && !actor.email().equalsIgnoreCase(ticket.applicantEmail()))
            throw new BusinessRuleException("No tienes permiso para ver esta solicitud", HttpStatus.FORBIDDEN);
    }
}
