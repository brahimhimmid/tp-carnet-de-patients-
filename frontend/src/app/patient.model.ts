/** Miroir du PatientResponse du backend : mêmes noms de champs que le JSON. */
export interface Patient {
  id: string;
  nom: string;
  prenom: string;
  telephone: string;
  dateNaissance: string; // format AAAA-MM-JJ
  age: number;
}
/** Miroir du PatientRequest du backend. */
export interface NouveauPatient {
  nom: string;
  prenom: string;
  telephone: string;
  dateNaissance: string;
}
