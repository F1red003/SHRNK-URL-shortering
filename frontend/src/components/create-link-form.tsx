import { useState } from 'react';
import { ApiError } from '../lib/api/client';
import { useCreateLink } from '../lib/query/links';

/** Mirrors the backend rules so most mistakes are caught before the request. */
function validateUrl(raw: string): string | null {
  const url = raw.trim();
  if (!url) return 'Paste a URL first.';
  if (!/^https?:\/\//i.test(url)) return 'URL must start with http:// or https://';
  if (url.length > 2048) return 'URL is too long (max 2048 characters).';
  try {
    new URL(url);
  } catch {
    return 'That doesn’t look like a valid URL.';
  }
  return null;
}

interface CreateLinkFormProps {
  /** 'bar' = the slim shell control; 'page' = in-content (empty state, mobile). */
  variant: 'bar' | 'page';
}

export function CreateLinkForm({ variant }: CreateLinkFormProps) {
  const [url, setUrl] = useState('');
  const [fieldError, setFieldError] = useState<string | null>(null);
  const mutation = useCreateLink();

  function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const error = validateUrl(url);
    setFieldError(error);
    if (error) return;
    mutation.mutate(url.trim(), { onSuccess: () => setUrl('') });
  }

  const serverError =
    mutation.isError
      ? mutation.error instanceof ApiError && mutation.error.status === 401
        ? 'Your session has expired — please sign in again.'
        : mutation.error.message
      : null;
  const shownError = fieldError ?? serverError;

  return (
    <form
      className={variant === 'bar' ? 'shell__create' : 'create-form'}
      onSubmit={handleSubmit}
      noValidate
    >
      <input
        className="field"
        type="url"
        name="url"
        value={url}
        onChange={(event) => {
          setUrl(event.target.value);
          if (fieldError) setFieldError(null);
          if (mutation.isError) mutation.reset();
        }}
        placeholder="Paste a URL to shorten…"
        autoComplete="off"
        spellCheck={false}
        disabled={mutation.isPending}
        aria-label="URL to shorten"
        aria-invalid={shownError ? true : undefined}
      />
      <button type="submit" className="btn btn--primary" disabled={mutation.isPending}>
        {mutation.isPending ? 'Shortening…' : 'Shorten'}
      </button>
      {shownError && (
        <p className="create-form__error" role="alert">
          {shownError}
        </p>
      )}
    </form>
  );
}
