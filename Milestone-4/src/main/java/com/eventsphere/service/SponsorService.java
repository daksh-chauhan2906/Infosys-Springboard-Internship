package com.eventsphere.service;

import com.eventsphere.exception.ResourceNotFoundException;
import com.eventsphere.model.Event;
import com.eventsphere.model.Sponsor;
import com.eventsphere.model.Sponsorship;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.SponsorRepository;
import com.eventsphere.repository.SponsorshipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class SponsorService {

    private final SponsorRepository sponsorRepository;
    private final SponsorshipRepository sponsorshipRepository;
    private final EventRepository eventRepository;

    public SponsorService(SponsorRepository sponsorRepository,
                          SponsorshipRepository sponsorshipRepository,
                          EventRepository eventRepository) {
        this.sponsorRepository = sponsorRepository;
        this.sponsorshipRepository = sponsorshipRepository;
        this.eventRepository = eventRepository;
    }

    public List<Sponsor> findAllSponsors() {
        return sponsorRepository.findAll();
    }

    public Sponsor findSponsorById(Long id) {
        return sponsorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sponsor not found with id: " + id));
    }

    @Transactional
    public Sponsor saveSponsor(Sponsor sponsor) {
        return sponsorRepository.save(sponsor);
    }

    @Transactional
    public Sponsor updateSponsor(Long id, Sponsor form) {
        Sponsor existing = findSponsorById(id);
        existing.setName(form.getName());
        existing.setContactEmail(form.getContactEmail());
        existing.setContactPhone(form.getContactPhone());
        return sponsorRepository.save(existing);
    }

    @Transactional
    public void deleteSponsor(Long id) {
        findSponsorById(id); // ensure exists
        // BUG-010 fix: delete all sponsorships for this sponsor before deleting the sponsor
        List<Sponsorship> sponsorships = sponsorshipRepository.findBySponsorId(id);
        for (Sponsorship s : sponsorships) {
            sponsorshipRepository.deleteById(s.getId());
        }
        sponsorRepository.deleteById(id);
    }

    public List<Sponsorship> findSponsorshipsByEventId(Long eventId) {
        return sponsorshipRepository.findByEventIdOrderByDateDesc(eventId);
    }

    public BigDecimal getTotalSponsorshipAmount(Long eventId) {
        return sponsorshipRepository.sumAmountByEventId(eventId);
    }

    @Transactional
    public Sponsorship addSponsorship(Long eventId, Long sponsorId, Sponsorship sponsorship) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));
        Sponsor sponsor = findSponsorById(sponsorId);
        sponsorship.setEvent(event);
        sponsorship.setSponsor(sponsor);
        return sponsorshipRepository.save(sponsorship);
    }

    @Transactional
    public void deleteSponsorship(Long id) {
        if (!sponsorshipRepository.existsById(id)) {
            throw new ResourceNotFoundException("Sponsorship not found with id: " + id);
        }
        sponsorshipRepository.deleteById(id);
    }
}
