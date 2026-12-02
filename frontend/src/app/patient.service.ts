import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { NouveauPatient, Patient } from './patient.model';
/** Tous les appels HTTP vers /api/patients. Le composant ne connaît jamais les URL. */
@Injectable({ providedIn: 'root' })
export class PatientService {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/patients';
  /** Exemple complet : GET /api/patients?recherche=... */
  lister(recherche = ''): Observable<Patient[]> {
    return this.http.get<Patient[]>(this.url, { params: { recherche } });
  }
  creer(patient: NouveauPatient): Observable<Patient> {
    // TODO 1 : POST sur this.url avec le patient en corps de requête
    return this.http.post<Patient>(this.url, patient);
  }
  supprimer(id: string): Observable<void> {
    // TODO 2 : DELETE sur /api/patients/{id}
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
