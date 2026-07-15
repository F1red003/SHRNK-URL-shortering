import { QueryClient } from '@tanstack/react-query';
import { ApiError } from '../api/client';

/**
 * Single app-wide QueryClient (created once at module load). Client errors (4xx)
 * are not retried — they won't fix themselves — while transient/5xx failures get
 * a couple of attempts. Window-focus refetch is off; this is a data tool, not a
 * live feed, and the analytics are only aggregated periodically anyway.
 */
export const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 30_000,
      refetchOnWindowFocus: false,
      retry: (failureCount, error) => {
        if (error instanceof ApiError && error.status >= 400 && error.status < 500) {
          return false;
        }
        return failureCount < 2;
      },
    },
  },
});
