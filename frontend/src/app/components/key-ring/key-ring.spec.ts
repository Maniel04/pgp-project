import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { PublicKeyInfo } from '../../models/key.model';
import { KeyRing } from './key-ring';

const key = (keyId: string, userId: string): PublicKeyInfo => ({
  keyId,
  fingerprint: '000000000000000000000000' + keyId,
  userId,
  keySize: 2048,
  createdAt: '2026-12-30T10:00:00Z',
  n: '3233',
  e: '17',
});

describe('KeyRing', () => {
  let fixture: ComponentFixture<KeyRing>;
  let page: HTMLElement;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(KeyRing);
    page = fixture.nativeElement;
  });

  afterEach(() => http.verify());

  async function click(label: string): Promise<void> {
    Array.from(page.querySelectorAll('button'))
      .find((b) => b.textContent.trim() === label)!
      .click();
    await fixture.whenStable();
  }

  it('says when there are no keys', async () => {
    http.expectOne('/api/keys').flush([]);
    await fixture.whenStable();
    expect(page.querySelector('.empty')?.textContent).toContain('There are no keys yet');
  });

  it('deletes a key only after the confirmation', async () => {
    http
      .expectOne('/api/keys')
      .flush([key('AAAAAAAAAAAAAAAA', 'Ana <a@x.ro>'), key('BBBBBBBBBBBBBBBB', 'Dan <d@x.ro>')]);
    await fixture.whenStable();
    expect(page.querySelectorAll('li').length).toBe(2);

    await click('Delete');
    await click('Keep it');
    http.expectNone('/api/keys/AAAAAAAAAAAAAAAA');

    await click('Delete');
    await click('Delete key pair');
    const request = http.expectOne('/api/keys/AAAAAAAAAAAAAAAA');
    expect(request.request.method).toBe('DELETE');
    request.flush(null);
    await fixture.whenStable();

    const names = Array.from(page.querySelectorAll('h3')).map((h) => h.textContent);
    expect(names).toEqual(['Dan <d@x.ro>']);
  });

  it('reloads the list when the key to delete is already gone', async () => {
    http.expectOne('/api/keys').flush([key('AAAAAAAAAAAAAAAA', 'Ana <a@x.ro>')]);
    await fixture.whenStable();
    await click('Delete');
    await click('Delete key pair');
    http
      .expectOne('/api/keys/AAAAAAAAAAAAAAAA')
      .flush({ message: 'There is no key' }, { status: 404, statusText: 'Not Found' });
    http.expectOne('/api/keys').flush([]);
    await fixture.whenStable();

    expect(page.querySelector('.error')).toBeNull();
    expect(page.querySelectorAll('li').length).toBe(0);
  });

  it('lets the user try again when the server does not answer', async () => {
    http.expectOne('/api/keys').error(new ProgressEvent('error'));
    await fixture.whenStable();
    expect(page.querySelector('.error')?.textContent).toContain('No valid answer from the server');

    await click('Try again');
    http.expectOne('/api/keys').flush([key('AAAAAAAAAAAAAAAA', 'Ana <a@x.ro>')]);
    await fixture.whenStable();
    expect(page.querySelector('.error')).toBeNull();
    expect(page.querySelectorAll('li').length).toBe(1);
  });
});
