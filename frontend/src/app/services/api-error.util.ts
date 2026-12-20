import { HttpErrorResponse } from '@angular/common/http';
import { ApiErrorResponse } from '../models/models';

export function extractApiError(err: unknown, fallback = 'An unexpected error occurred. Please try again.'): string {
  if (err instanceof HttpErrorResponse) {
    if (err.status === 0) {
      return 'Unable to reach the backend server. Please make sure Spring Boot is running on http://localhost:8080.';
    }
    const body = err.error as ApiErrorResponse | string | null;
    if (body && typeof body === 'object') {
      if (body.message && body.message.trim().length > 0) {
        return body.message;
      }
      if (body.fieldErrors) {
        const messages = Object.values(body.fieldErrors).filter(Boolean);
        if (messages.length > 0) {
          return messages.join(' ');
        }
      }
      if (body.error) {
        return `${body.status ?? err.status} ${body.error}`;
      }
    }
    if (typeof body === 'string' && body.trim().length > 0) {
      return body;
    }
    return `Request failed with status ${err.status}.`;
  }
  if (err instanceof Error && err.message) {
    return err.message;
  }
  return fallback;
}
