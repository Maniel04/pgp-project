import { Component, computed, inject } from '@angular/core';
import { GenerateKey } from './components/generate-key/generate-key';
import { KeyRing } from './components/key-ring/key-ring';
import { Settings } from './components/settings/settings';
import { SettingsService } from './services/settings.service';

@Component({
  selector: 'app-root',
  imports: [GenerateKey, KeyRing, Settings],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App {
  private readonly settingsService = inject(SettingsService);

  protected readonly tabs = [
    { id: 'generate-key', label: 'Generate key' },
    { id: 'key-ring', label: 'Key ring' },
    { id: 'settings', label: 'Settings' },
  ];

  /** The tab from the last visit, or the first one if that tab does not exist any more. */
  protected readonly activeTab = computed(() => {
    const saved = this.settingsService.settings().activeTab;
    return this.tabs.some((tab) => tab.id === saved) ? saved : this.tabs[0].id;
  });

  protected switchTab(id: string): void {
    this.settingsService.update({ activeTab: id });
  }
}
