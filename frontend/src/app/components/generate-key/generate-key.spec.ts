import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { KeyGenerationResult } from '../../models/key.model';
import { SettingsService } from '../../services/settings.service';
import { GenerateKey } from './generate-key';

const RESULT: KeyGenerationResult = {
  key: {
    keyId: '9208916E86A49A51',
    fingerprint: '12B6B2EFD1D0B72EF5E1D4B09208916E86A49A51',
    userId: 'Ana <ana@example.org>',
    keySize: 2048,
    createdAt: '2026-12-30T10:00:00Z',
    n: '3233',
    e: '17',
  },
  steps: [
    { n: 1, title: 'Prime p', explanation: 'A random prime', value: '61', secret: true },
    { n: 2, title: 'Modulus n', explanation: 'n = p · q', value: '3233', secret: false },
  ],
};

describe('GenerateKey', () => {
  let fixture: ComponentFixture<GenerateKey>;
  let page: HTMLElement;
  let http: HttpTestingController;

  beforeEach(async () => {
    localStorage.clear();
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(GenerateKey);
    page = fixture.nativeElement;
    await fixture.whenStable();
  });

  afterEach(() => http.verify());

  function type(selector: string, value: string): void {
    const input = page.querySelector<HTMLInputElement>(selector)!;
    input.value = value;
    input.dispatchEvent(new Event('input'));
  }

  async function submit(): Promise<void> {
    page.querySelector<HTMLButtonElement>('button[type=submit]')!.click();
    await fixture.whenStable();
  }

  const button = (label: string) =>
    Array.from(page.querySelectorAll('button')).find((b) => b.textContent.trim() === label);

  it('asks for the name and the email before calling the server', async () => {
    await submit();
    expect(page.querySelector('.error')?.textContent).toContain('Enter a name and an email address');
  });

  it('sends the request and shows the key with its steps', async () => {
    type('#name', 'Ana');
    type('#email', 'ana@example.org');
    await submit();
    expect(page.querySelector<HTMLButtonElement>('button[type=submit]')!.disabled).toBe(true);

    const request = http.expectOne('/api/keys');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ name: 'Ana', email: 'ana@example.org', keySize: 2048 });
    request.flush(RESULT);
    await fixture.whenStable();

    expect(page.querySelector('.result h2')?.textContent).toBe('Ana <ana@example.org>');
    expect(page.textContent).toContain('12B6B2EFD1D0B72EF5E1D4B09208916E86A49A51');
    const badges = Array.from(page.querySelectorAll('.badge')).map((badge) => badge.textContent);
    expect(badges).toEqual(['Secret', 'Public']);

    button('Hide steps')!.click();
    await fixture.whenStable();
    expect(page.querySelector('.steps')).toBeNull();

    button('Clear')!.click();
    await fixture.whenStable();
    expect(page.querySelector('.result')).toBeNull();
    expect(page.querySelector<HTMLInputElement>('#name')!.value).toBe('');
  });

  it('shows the message of the server, or a general one if it does not answer', async () => {
    type('#name', 'Ana');
    type('#email', 'ana');
    await submit();
    http
      .expectOne('/api/keys')
      .flush({ message: 'The email address is not valid' }, { status: 400, statusText: 'Bad Request' });
    await fixture.whenStable();
    expect(page.querySelector('.error')?.textContent).toBe('The email address is not valid');

    await submit();
    http.expectOne('/api/keys').error(new ProgressEvent('error'));
    await fixture.whenStable();
    expect(page.querySelector('.error')?.textContent).toContain('No valid answer from the server');
    expect(page.querySelector<HTMLButtonElement>('button[type=submit]')!.disabled).toBe(false);
  });

  it('copies the fingerprint when the setting is on', async () => {
    const writeText = vi.fn().mockResolvedValue(undefined);
    vi.stubGlobal('navigator', { ...navigator, clipboard: { writeText } });
    TestBed.inject(SettingsService).update({ autoCopy: true });

    type('#name', 'Ana');
    type('#email', 'ana@example.org');
    await submit();
    http.expectOne('/api/keys').flush(RESULT);
    await fixture.whenStable();

    expect(writeText).toHaveBeenCalledWith(RESULT.key.fingerprint);
    vi.unstubAllGlobals();
  });
});
