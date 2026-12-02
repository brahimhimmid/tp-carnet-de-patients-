import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Patient } from './patient.model';
import { PatientService } from './patient.service';
@Component({
  selector: 'app-root',
  imports: [ReactiveFormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App implements OnInit {
  private readonly service = inject(PatientService);
  // L'état de l'écran : chaque signal lu dans le template le met à jour automatiquement
  protected readonly patients = signal<Patient[]>([]);
  protected readonly recherche = signal('');
  protected readonly chargement = signal(false);
  protected readonly envoi = signal(false);
  protected readonly erreur = signal<string | null>(null);
  protected readonly formulaire = inject(FormBuilder).nonNullable.group({
    nom: ['', Validators.required],
    prenom: ['', Validators.required],
    telephone: ['', [Validators.required, Validators.pattern(/^0[5-7]\d{8}$/)]],
    dateNaissance: ['', Validators.required],
  });
  ngOnInit(): void {
    this.charger();
  }
  /** Recharge la liste depuis l'API avec la recherche en cours. */
  protected charger(): void {
    // TODO 3
    this.chargement.set(true);
    this.service.lister(this.recherche()).subscribe({
      next: (liste) => {
        this.patients.set(liste);
        this.chargement.set(false);
      },
      error: (e: HttpErrorResponse) => {
        this.chargement.set(false);
        this.afficherErreur(e);
      },
    });
  }
  protected rechercher(texte: string): void {
    // TODO 4
    this.recherche.set(texte);
    this.charger();
  }
  protected ajouter(): void {
    if (this.formulaire.invalid) {
      return;
    }
    // TODO 5
    this.envoi.set(true);
    this.erreur.set(null);
    this.service.creer(this.formulaire.getRawValue()).subscribe({
      next: () => {
        this.formulaire.reset();
        this.envoi.set(false);
        this.charger();
      },
      error: (e: HttpErrorResponse) => {
        this.envoi.set(false);
        this.afficherErreur(e);
      },
    });
  }
  protected supprimer(patient: Patient): void {
    // TODO 6
    this.service.supprimer(patient.id).subscribe({
      next: () => this.patients.update((liste) => liste.filter((p) => p.id !== patient.id)),
      error: (e: HttpErrorResponse) => this.afficherErreur(e),
    });
  }
  /** Le backend renvoie un Problem Details : le message lisible est dans « detail ». */
  private afficherErreur(e: HttpErrorResponse): void {
    this.erreur.set(e.error?.detail ?? 'Le serveur ne répond pas. Vérifiez que le backend est démarré.');
  }
}
