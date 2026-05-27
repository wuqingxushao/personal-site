package com.personalsite.service;

import com.personalsite.domain.dto.ContactRequest;
import com.personalsite.domain.entity.ContactMessageEntity;
import com.personalsite.mapper.ContactMessageMapper;
import com.personalsite.util.ClientIpResolver;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class ContactService {

    private final ContactMessageMapper contactMessageMapper;

    public ContactService(ContactMessageMapper contactMessageMapper) {
        this.contactMessageMapper = contactMessageMapper;
    }

    @Transactional
    public Map<String, Object> submit(ContactRequest request, HttpServletRequest httpRequest) {
        ContactMessageEntity entity = new ContactMessageEntity();
        entity.setName(request.name().trim());
        entity.setEmail(request.email().trim());
        entity.setSubject(request.subject().trim());
        entity.setBody(request.body().trim());
        entity.setClientIp(ClientIpResolver.resolve(httpRequest));
        entity.setStatus("new");
        contactMessageMapper.insert(entity);
        return Map.of("id", entity.getId(), "status", entity.getStatus());
    }

}
