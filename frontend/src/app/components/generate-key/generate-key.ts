import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs';
import { KeyGenerationResult, KeySize } from '../../models/key.model';
import { KeyService, errorText } from '../../services/key.service';
import { SettingsService } from '../../services/settings.service';

@Component({
  selector: 'app-generate-key',
  imports: [FormsModule],
  templateUrl: './generate-key.html',
  styleUrl: './generate-key.scss',
})
export class GenerateKey {
  private readonly keyService = inject(KeyService);
  private readonly settings = inject(SettingsService).settings;

  protected name = '';
  protected email = '';
  protected keySize: KeySize = this.settings().defaultKeySize;

  protected readonly keySizes: { value: KeySize; label: string }[] = [
    { value: 1024, label: '1024 bits (only for tests)' },
    { value: 2048, label: '2048 bits' },
    { value: 3072, label: '3072 bits (slower)' },
  ];

  protected readonly result = signal<KeyGenerationResult | null>(null);
  protected readonly showSteps = signal(this.settings().showSteps);
  protected readonly isLoading = signal(false);
  protected readonly errorMessage = signal('');
  protected readonly copyMessage = signal('');

  protected generate(): void {
    this.errorMessage.set('');
    this.copyMessage.set('');
    this.result.set(null);

    if (!this.name.trim() || !this.email.trim()) {
      this.errorMessage.set('Enter a name and an email address.');
      return;
    }

    this.isLoading.set(true);
    this.keyService
      .generateKey({ name: this.name, email: this.email, keySize: this.keySize })
      .pipe(finalize(() => this.isLoading.set(false)))
      .subscribe({
        next: (result) => {
          this.result.set(result);
          if (this.settings().autoCopy) {
            this.copyFingerprint();
          }
        },
        error: (error: HttpErrorResponse) => this.errorMessage.set(errorText(error)),
      });
  }

  protected async copyFingerprint(): Promise<void> {
    const fingerprint = this.result()?.key.fingerprint;
    if (!fingerprint) {
      return;
    }
    try {
      await navigator.clipboard.writeText(fingerprint);
      this.copyMessage.set('Fingerprint copied');
    } catch {
      this.copyMessage.set('The browser did not allow copying');
    }
  }

  protected clear(): void {
    this.name = '';
    this.email = '';
    this.result.set(null);
    this.errorMessage.set('');
    this.copyMessage.set('');
  }
}
