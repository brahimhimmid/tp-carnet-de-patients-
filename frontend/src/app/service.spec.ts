import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Patient } from './patient.model';
import { PatientService } from './patient.service';
const SARA: Patient = {
  id: '1', nom: 'ALAOUI', prenom: 'Sara', telephone: '0612345678', dateNaissance: '1990-05-14', age: 36,
};
describe('PatientService', () => {
  let service: PatientService;
  let http: HttpTestingController;
  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(PatientService);
    http = TestBed.inject(HttpTestingController);
  });
  afterEach(() => http.verify()); // aucune requête inattendue ou oubliée
  it('lister envoie GET /api/patients avec la recherche', () => {
    let recus: Patient[] = [];
    service.lister('ala').subscribe((patients) => (recus = patients));
    const requete = http.expectOne((r) => r.url === '/api/patients' && r.params.get('recherche') === 'ala');
    expect(requete.request.method).toBe('GET');
    requete.flush([SARA]);
    expect(recus).toEqual([SARA]);
  });
  it('creer envoie POST /api/patients avec le patient', () => {
    const nouveau = { nom: 'Alaoui', prenom: 'Sara', telephone: '0612345678', dateNaissance: '1990-05-14' };
    service.creer(nouveau).subscribe();
    const requete = http.expectOne('/api/patients');
    expect(requete.request.method).toBe('POST');
    expect(requete.request.body).toEqual(nouveau);
    requete.flush(SARA);
  });
  it('supprimer envoie DELETE /api/patients/{id}', () => {
    service.supprimer('42').subscribe();
    const requete = http.expectOne('/api/patients/42');
    expect(requete.request.method).toBe('DELETE');
    requete.flush(null);
  });
});
