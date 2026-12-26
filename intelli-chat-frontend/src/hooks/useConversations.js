import { useState, useCallback, useEffect } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { conversationApi } from '../api/conversations';

export function useConversations() {
  const queryClient = useQueryClient();
  const [searchQuery, setSearchQuery] = useState('');
  const [currentPage, setCurrentPage] = useState(0);
  const [pageSize, setPageSize] = useState(20);
  const [sort, setSort] = useState('updatedAt,desc');
  const [debouncedSearch, setDebouncedSearch] = useState('');

  // Debounce search
  useEffect(() => {
    const timer = setTimeout(() => {
      setDebouncedSearch(searchQuery);
      setCurrentPage(0); // Reset to first page on search change
    }, 300);
    return () => clearTimeout(timer);
  }, [searchQuery]);

  const queryKey = ['conversations', currentPage, pageSize, debouncedSearch, sort];

  const { data, isLoading, error, refetch } = useQuery({
    queryKey,
    queryFn: () => conversationApi.list({ page: currentPage, size: pageSize, search: debouncedSearch, sort }),
    select: (response) => response.data?.data,
  });

  const conversations = data?.content || [];
  const totalPages = data?.totalPages || 0;
  const totalElements = data?.totalElements || 0;

  const createMutation = useMutation({
    mutationFn: (title) => conversationApi.create(title),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['conversations'] });
    },
  });

  const deleteMutation = useMutation({
    mutationFn: (id) => conversationApi.delete(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['conversations'] });
    },
  });

  const renameMutation = useMutation({
    mutationFn: ({ id, title }) => conversationApi.update(id, title),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['conversations'] });
    },
  });

  const pinMutation = useMutation({
    mutationFn: (id) => conversationApi.pin(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['conversations'] });
    },
  });

  const unpinMutation = useMutation({
    mutationFn: (id) => conversationApi.unpin(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['conversations'] });
    },
  });

  const search = useCallback((query) => {
    setSearchQuery(query);
  }, []);

  const goToPage = useCallback((page) => {
    setCurrentPage(page);
  }, []);

  const nextPage = useCallback(() => {
    setCurrentPage((prev) => Math.min(prev + 1, totalPages - 1));
  }, [totalPages]);

  const prevPage = useCallback(() => {
    setCurrentPage((prev) => Math.max(prev - 1, 0));
  }, []);

  return {
    conversations,
    allConversations: conversations,
    searchQuery,
    isLoading,
    error,
    refetch,
    createConversation: createMutation.mutateAsync,
    deleteConversation: deleteMutation.mutateAsync,
    renameConversation: renameMutation.mutateAsync,
    pinConversation: pinMutation.mutateAsync,
    unpinConversation: unpinMutation.mutateAsync,
    isCreating: createMutation.isPending,
    isDeleting: deleteMutation.isPending,
    isRenaming: renameMutation.isPending,
    isPinning: pinMutation.isPending || unpinMutation.isPending,
    search,
    currentPage,
    totalPages,
    totalElements,
    pageSize,
    setPageSize,
    goToPage,
    nextPage,
    prevPage,
    hasNextPage: currentPage < totalPages - 1,
    hasPrevPage: currentPage > 0,
    sort,
    setSort,
  };
}

export function useConversation(id) {
  return useQuery({
    queryKey: ['conversations', id],
    queryFn: () => conversationApi.get(id),
    select: (response) => response.data?.data,
    enabled: !!id,
  });
}