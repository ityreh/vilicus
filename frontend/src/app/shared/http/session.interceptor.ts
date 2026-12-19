import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { catchError, throwError } from 'rxjs';

/** Normalized error the pages can switch on. */
export interface ApiError {
  status: number;
  code?: string;
  message: string;
}

/**
 * Sends the session cookie with every request and normalizes errors from
 * RFC 9457 problem+json responses.
 */
export const sessionInterceptor: HttpInterceptorFn = (req, next) =>
  next(req.clone({ withCredentials: true })).pipe(
    catchError((error: HttpErrorResponse) => {
      const code: string | undefined = error.error?.code;
      const message: string =
        error.error?.detail || error.error?.title || error.statusText || 'An error occurred';
      console.error(`HTTP ${error.status}: ${message}`);
      return throwError(() => ({ status: error.status, code, message }) satisfies ApiError);
    })
  );
