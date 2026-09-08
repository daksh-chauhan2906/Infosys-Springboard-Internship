package com.eventsphere.service;

import com.eventsphere.exception.ResourceNotFoundException;
import com.eventsphere.model.Event;
import com.eventsphere.model.Expense;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.ExpenseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final EventRepository eventRepository;

    public ExpenseService(ExpenseRepository expenseRepository,
                          EventRepository eventRepository) {
        this.expenseRepository = expenseRepository;
        this.eventRepository = eventRepository;
    }

    public List<Expense> findByEventId(Long eventId) {
        return expenseRepository.findByEventIdOrderByDateDesc(eventId);
    }

    public Expense findById(Long id) {
        return expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id: " + id));
    }

    @Transactional
    public Expense save(Long eventId, Expense expense) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));
        expense.setEvent(event);
        return expenseRepository.save(expense);
    }

    @Transactional
    public Expense update(Long id, Expense form) {
        Expense existing = findById(id);
        existing.setCategory(form.getCategory());
        existing.setDescription(form.getDescription());
        existing.setAmount(form.getAmount());
        existing.setDate(form.getDate());
        return expenseRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id: " + id));
        expenseRepository.deleteById(id);
    }
}
