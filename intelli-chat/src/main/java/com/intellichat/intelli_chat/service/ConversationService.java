package com.intellichat.intelli_chat.service;

import com.intellichat.intelli_chat.entity.Conversation;
import com.intellichat.intelli_chat.entity.ChatMessage;
import com.intellichat.intelli_chat.repository.ConversationRepository;
import com.intellichat.intelli_chat.repository.ChatMessageRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final ChatMessageRepository chatMessageRepository;

    public ConversationService(ConversationRepository conversationRepository,
                               ChatMessageRepository chatMessageRepository) {
        this.conversationRepository = conversationRepository;
        this.chatMessageRepository = chatMessageRepository;
    }

    public Conversation createConversation(String title) {
        Conversation conversation = new Conversation(title);
        return conversationRepository.save(conversation);
    }

    public Page<Conversation> getConversations(int page, int size, String search, String sort) {
        Pageable pageable = buildPageable(page, size, sort);
        if (search != null && !search.trim().isEmpty()) {
            return conversationRepository.findByTitleContainingIgnoreCase(search.trim(), pageable);
        }
        return conversationRepository.findAll(pageable);
    }

    public List<Conversation> getAllConversations() {
        return conversationRepository.findAllWithMessages();
    }

    public Conversation getConversationById(UUID id) {
        return conversationRepository.findByIdWithMessages(id)
                .orElseThrow(() -> new IllegalArgumentException("Conversation not found: " + id));
    }

    public void deleteConversation(UUID id) {
        if (!conversationRepository.existsById(id)) {
            throw new IllegalArgumentException("Conversation not found: " + id);
        }
        chatMessageRepository.deleteByConversationId(id);
        conversationRepository.deleteById(id);
    }

    public Conversation updateTitle(UUID id, String title) {
        Conversation conversation = getConversationById(id);
        conversation.setTitle(title);
        return conversationRepository.save(conversation);
    }

    public Conversation pinConversation(UUID id) {
        Conversation conversation = getConversationById(id);
        conversation.setPinned(true);
        conversation.setPinnedAt(LocalDateTime.now());
        return conversationRepository.save(conversation);
    }

    public Conversation unpinConversation(UUID id) {
        Conversation conversation = getConversationById(id);
        conversation.setPinned(false);
        conversation.setPinnedAt(null);
        return conversationRepository.save(conversation);
    }

    public Conversation addMessage(UUID conversationId, ChatMessage.MessageRole role, String content) {
        Conversation conversation = getConversationById(conversationId);
        ChatMessage message = new ChatMessage(conversation, role, content);
        conversation.addMessage(message);
        chatMessageRepository.save(message);
        return conversationRepository.save(conversation);
    }

    public List<ChatMessage> getConversationHistory(UUID conversationId) {
        return chatMessageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId);
    }

    private Pageable buildPageable(int page, int size, String sort) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 100);

        if (sort != null && !sort.trim().isEmpty()) {
            String[] parts = sort.split(",");
            String field = parts[0].trim();
            Sort.Direction direction = parts.length > 1 && "asc".equalsIgnoreCase(parts[1].trim())
                    ? Sort.Direction.ASC : Sort.Direction.DESC;

            String sortField = switch (field) {
                case "title" -> "title";
                case "createdAt" -> "createdAt";
                default -> "updatedAt";
            };
            return PageRequest.of(safePage, safeSize, Sort.by(direction, sortField));
        }
        return PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "updatedAt"));
    }
}