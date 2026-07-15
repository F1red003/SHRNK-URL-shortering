package com.shrnk.backend.link;

import com.shrnk.backend.common.NotFoundException;
import com.shrnk.backend.user.User;
import com.shrnk.backend.user.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Core link operations: creating short links (with collision-safe code
 * generation, owned by a user), listing a user's links, and resolving a code.
 */
@Service
public class LinkService {

    private static final int MAX_GENERATION_ATTEMPTS = 5;

    private final LinkRepository linkRepository;
    private final UserRepository userRepository;
    private final ShortCodeGenerator shortCodeGenerator;

    public LinkService(LinkRepository linkRepository, UserRepository userRepository,
                       ShortCodeGenerator shortCodeGenerator) {
        this.linkRepository = linkRepository;
        this.userRepository = userRepository;
        this.shortCodeGenerator = shortCodeGenerator;
    }

    @Transactional
    public Link create(String originalUrl, Long ownerId) {
        // Managed reference for the FK without a full user fetch.
        User owner = userRepository.getReferenceById(ownerId);
        for (int attempt = 0; attempt < MAX_GENERATION_ATTEMPTS; attempt++) {
            String code = shortCodeGenerator.generate();
            if (linkRepository.existsByShortCode(code)) {
                continue;
            }
            try {
                // saveAndFlush so a concurrent unique-collision surfaces here, not later.
                return linkRepository.saveAndFlush(new Link(code, originalUrl, owner));
            } catch (DataIntegrityViolationException race) {
                // Another request grabbed this code between the check and insert — retry.
            }
        }
        throw new IllegalStateException(
                "Could not generate a unique short code after " + MAX_GENERATION_ATTEMPTS + " attempts");
    }

    @Transactional(readOnly = true)
    public List<Link> listForUser(Long ownerId) {
        return linkRepository.findByUser_IdOrderByCreatedAtDesc(ownerId);
    }

    @Transactional(readOnly = true)
    public Link resolve(String shortCode) {
        return linkRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new NotFoundException("No link found for code '" + shortCode + "'"));
    }
}
