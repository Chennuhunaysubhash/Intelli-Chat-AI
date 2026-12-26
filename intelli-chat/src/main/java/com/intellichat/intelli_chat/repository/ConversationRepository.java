package com.intellichat.intelli_chat.repository;

import com.intellichat.intelli_chat.entity.Conversation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, UUID> {

    @Query("SELECT c FROM Conversation c LEFT JOIN FETCH c.messages ORDER BY c.updatedAt DESC")
    List<Conversation> findAllWithMessages();

    @Query("SELECT c FROM Conversation c LEFT JOIN FETCH c.messages WHERE c.id = :id")
    Optional<Conversation> findByIdWithMessages(@Param("id") UUID id);

    Page<Conversation> findAll(Pageable pageable);

    @Query("SELECT c FROM Conversation c WHERE c.title ILIKE %:search% ORDER BY c.updatedAt DESC")
    Page<Conversation> findByTitleContainingIgnoreCase(@Param("search") String search, Pageable pageable);

    @Query("SELECT c FROM Conversation c WHERE c.pinned = true ORDER BY c.pinnedAt DESC")
    List<Conversation> findByPinnedTrueOrderByPinnedAtDesc();
}