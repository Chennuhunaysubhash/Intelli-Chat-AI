package com.intellichat.intelli_chat.repository;

import com.intellichat.intelli_chat.entity.ChatMessage;
import com.intellichat.intelli_chat.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, UUID> {

    @Query("SELECT m FROM ChatMessage m WHERE m.conversation.id = :conversationId ORDER BY m.createdAt ASC")
    List<ChatMessage> findByConversationIdOrderByCreatedAtAsc(@Param("conversationId") UUID conversationId);

    @Query("SELECT m FROM ChatMessage m WHERE m.conversation = :conversation ORDER BY m.createdAt ASC")
    List<ChatMessage> findByConversationOrderByCreatedAtAsc(@Param("conversation") Conversation conversation);

    void deleteByConversationId(UUID conversationId);
}