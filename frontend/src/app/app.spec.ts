import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { App } from './app';
import { SettingsService } from './services/settings.service';

describe('App', () => {
  let fixture: ComponentFixture<App>;
  let page: HTMLElement;

  beforeEach(async () => {
    localStorage.clear();
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    fixture = TestBed.createComponent(App);
    page = fixture.nativeElement;
    await fixture.whenStable();
  });

  const tab = (label: string) =>
    Array.from(page.querySelectorAll<HTMLButtonElement>('nav button')).find((b) => b.textContent.trim() === label)!;

  it('starts with the Generate key tab', () => {
    expect(page.querySelector('h1')?.textContent).toBe('PGP Dashboard');
    expect(page.querySelector('app-generate-key')).toBeTruthy();
    expect(tab('Generate key').getAttribute('aria-current')).toBe('page');
  });

  it('switches between the tabs and remembers the last one', async () => {
    tab('Settings').click();
    await fixture.whenStable();
    expect(page.querySelector('app-settings')).toBeTruthy();
    expect(page.querySelector('app-generate-key')).toBeNull();
    expect(JSON.parse(localStorage.getItem('pgpSettings')!).activeTab).toBe('settings');

    tab('Key ring').click();
    TestBed.tick();
    TestBed.inject(HttpTestingController).expectOne('/api/keys').flush([]);
    await fixture.whenStable();
    expect(page.querySelector('app-key-ring')).toBeTruthy();
  });

  it('shows the first tab when the saved one does not exist', async () => {
    TestBed.inject(SettingsService).update({ activeTab: 'missing' });
    await fixture.whenStable();
    expect(page.querySelector('app-generate-key')).toBeTruthy();
  });
});
