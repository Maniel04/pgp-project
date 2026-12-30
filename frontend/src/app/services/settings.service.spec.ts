import { TestBed } from '@angular/core/testing';
import { DEFAULT_SETTINGS, SettingsService } from './settings.service';

describe('SettingsService', () => {
  beforeEach(() => localStorage.clear());

  it('starts with the default settings', () => {
    const service = TestBed.inject(SettingsService);
    expect(service.settings()).toEqual(DEFAULT_SETTINGS);
    expect(document.documentElement.dataset['theme']).toBe('auto');
  });

  it('saves the changes and applies the theme', () => {
    const service = TestBed.inject(SettingsService);
    service.update({ theme: 'dark', defaultKeySize: 3072 });

    expect(document.documentElement.dataset['theme']).toBe('dark');
    expect(JSON.parse(localStorage.getItem('pgpSettings')!)).toEqual({
      ...DEFAULT_SETTINGS,
      theme: 'dark',
      defaultKeySize: 3072,
    });
  });

  it('loads what was saved and completes it with the defaults', () => {
    localStorage.setItem('pgpSettings', '{"autoCopy": true}');
    expect(TestBed.inject(SettingsService).settings()).toEqual({ ...DEFAULT_SETTINGS, autoCopy: true });
  });

  it('ignores saved data that is damaged', () => {
    localStorage.setItem('pgpSettings', '{oops');
    expect(TestBed.inject(SettingsService).settings()).toEqual(DEFAULT_SETTINGS);
  });
});
