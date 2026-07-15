import { useMutation, useMutationState, useQuery, useQueryClient } from '@tanstack/react-query';
import { createLink, fetchLinks, fetchLinkStats, type CreatedLink } from '../api/links';

export const linksQueryKey = ['links'] as const;
const createLinkMutationKey = ['create-link'] as const;

export function useLinks() {
  return useQuery({ queryKey: linksQueryKey, queryFn: fetchLinks });
}

export function useLinkStats(id: number) {
  return useQuery({
    queryKey: [...linksQueryKey, id, 'stats'],
    queryFn: () => fetchLinkStats(id),
    // The backend aggregates clicks on a ~60s interval; poll on the same beat.
    refetchInterval: 60_000,
  });
}

export function useCreateLink() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationKey: createLinkMutationKey,
    mutationFn: createLink,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: linksQueryKey }),
  });
}

/**
 * The most recently created link this session, readable from any component.
 * Backed by the mutation cache so the shell's create form and the dashboard's
 * "just created" hero don't need shared context.
 */
export function useLastCreatedLink(): CreatedLink | undefined {
  const successes = useMutationState({
    filters: { mutationKey: createLinkMutationKey, status: 'success' },
    select: (mutation) => mutation.state.data as CreatedLink,
  });
  return successes[successes.length - 1];
}
