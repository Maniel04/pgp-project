import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { KeyGenerationRequest, KeyGenerationResult, PublicKeyInfo } from '../models/key.model';

@Injectable({ providedIn: 'root' })
export class KeyService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api/keys';

  /** Generates a key pair on the server, which also keeps it in the key ring. */
  generateKey(request: KeyGenerationRequest): Observable<KeyGenerationResult> {
    return this.http.post<KeyGenerationResult>(this.apiUrl, request);
  }

  getKeys(): Observable<PublicKeyInfo[]> {
    return this.http.get<PublicKeyInfo[]>(this.apiUrl);
  }

  deleteKey(keyId: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${encodeURIComponent(keyId)}`);
  }
}

/** The message sent by the server, or a general one if the server did not explain the error. */
export function errorText(error: HttpErrorResponse): string {
  return error.error?.message ?? 'No valid answer from the server. Check that the backend is running.';
}
