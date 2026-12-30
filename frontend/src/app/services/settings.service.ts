import { Injectable, signal } from '@angular/core';
import { KeySize } from '../models/key.model';

export type Theme = 'light' | 'dark' | 'auto';

export interface AppSettings {
  autoCopy: boolean;
  showSteps: boolean;
  defaultKeySize: KeySize;
  theme: Theme;
  activeTab: string;
}

export const DEFAULT_SETTINGS: AppSettings = {
  autoCopy: false,
  showSteps: true,
  defaultKeySize: 2048,
  theme: 'auto',
  activeTab: 'generate-key',
};

const STORAGE_KEY = 'pgpSettings';

/** Keeps the settings of the application and saves them in the browser. */
@Injectable({ providedIn: 'root' })
export class SettingsService {
  private readonly current = signal<AppSettings>(this.load());
  readonly settings = this.current.asReadonly();

  constructor() {
    this.applyTheme();
  }

  update(changes: Partial<AppSettings>): void {
    this.current.update((settings) => ({ ...settings, ...changes }));
    localStorage.setItem(STORAGE_KEY, JSON.stringify(this.current()));
    this.applyTheme();
  }

  private load(): AppSettings {
    try {
      return { ...DEFAULT_SETTINGS, ...JSON.parse(localStorage.getItem(STORAGE_KEY) ?? '{}') };
    } catch {
      return DEFAULT_SETTINGS;
    }
  }

  /** The colours are defined in styles.scss, for each value of the data-theme attribute. */
  private applyTheme(): void {
    document.documentElement.dataset['theme'] = this.current().theme;
  }
}
