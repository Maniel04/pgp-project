import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { finalize } from 'rxjs';
import { PublicKeyInfo } from '../../models/key.model';
import { KeyService, errorText } from '../../services/key.service';

@Component({
  selector: 'app-key-ring',
  imports: [DatePipe],
  templateUrl: './key-ring.html',
  styleUrl: './key-ring.scss',
})
export class KeyRing {
  private readonly keyService = inject(KeyService);

  protected readonly keys = signal<PublicKeyInfo[]>([]);
  protected readonly isLoading = signal(false);
  protected readonly errorMessage = signal('');
  /** The key for which the user must still confirm the deletion. */
  protected readonly keyToDelete = signal<string | null>(null);

  constructor() {
    this.loadKeys();
  }

  protected loadKeys(): void {
    this.errorMessage.set('');
    this.isLoading.set(true);
    this.keyService
      .getKeys()
      .pipe(finalize(() => this.isLoading.set(false)))
      .subscribe({
        next: (keys) => this.keys.set(keys),
        error: (error: HttpErrorResponse) => this.errorMessage.set(errorText(error)),
      });
  }

  protected deleteKey(keyId: string): void {
    this.errorMessage.set('');
    this.keyToDelete.set(null);
    this.keyService.deleteKey(keyId).subscribe({
      next: () => this.keys.update((keys) => keys.filter((key) => key.keyId !== keyId)),
      error: (error: HttpErrorResponse) => {
        if (error.status === 404) {
          // The key is already gone, for example because the server was restarted
          this.loadKeys();
        } else {
          this.errorMessage.set(errorText(error));
        }
      },
    });
  }
}
