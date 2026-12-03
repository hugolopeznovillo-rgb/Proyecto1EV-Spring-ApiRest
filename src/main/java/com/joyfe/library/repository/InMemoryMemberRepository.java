package com.joyfe.library.repository;

import com.joyfe.library.model.Member;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

// Un único objeto (singleton) al que llegan peticiones de muchos hilos a la vez:
// ConcurrentHashMap y AtomicInteger son seguros con varios hilos; LinkedHashMap y "count() + 1" no.
@Repository
public class InMemoryMemberRepository implements MemberRepository {

    private final Map<String, Member> members = new ConcurrentHashMap<>();
    private final AtomicInteger sequence = new AtomicInteger();

    @Override
    public String nextId() {
        return "M%03d".formatted(sequence.incrementAndGet());   // incrementa y lee en un solo paso
    }

    @Override
    public Member save(Member member) {
        members.put(member.id(), member);
        return member;
    }

    @Override
    public Optional<Member> findById(String id) {
        return Optional.ofNullable(members.get(id));
    }

    // ConcurrentHashMap no guarda el orden de inserción: ordenamos para dar siempre el mismo orden
    @Override
    public List<Member> findAll() {
        return members.values().stream()
                .sorted(Comparator.comparing(Member::id))
                .toList();
    }

    @Override
    public boolean deleteById(String id) {
        return members.remove(id) != null;
    }

    @Override
    public int count() {
        return members.size();
    }
}
