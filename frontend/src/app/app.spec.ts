import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { App } from './app';
describe('App', () => {
  let http: HttpTestingController;
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    http = TestBed.inject(HttpTestingController);
  });
  it('affiche les patients reçus de l’API', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges(); // ngOnInit → la requête part
    http.expectOne((r) => r.url === '/api/patients').flush([
      { id: '1', nom: 'ALAOUI', prenom: 'Sara', telephone: '0612345678', dateNaissance: '1990-05-14', age: 36 },
    ]);
    fixture.detectChanges();
    await fixture.whenStable();
    expect(fixture.nativeElement.textContent).toContain('ALAOUI');
    expect(fixture.nativeElement.textContent).toContain('36 ans');
  });
  it('affiche le message d’erreur renvoyé par le backend', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    http.expectOne((r) => r.url === '/api/patients')
      .flush({ detail: 'Base de données indisponible.' }, { status: 503, statusText: 'Service Unavailable' });
    fixture.detectChanges();
    await fixture.whenStable();
    expect(fixture.nativeElement.querySelector('[role="alert"]').textContent).toContain('Base de données indisponible.');
  });
});
