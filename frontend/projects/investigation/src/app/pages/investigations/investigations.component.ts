import {
  Component,
  OnInit,
  inject,
  signal
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { finalize } from 'rxjs';

import { InvestigationService } from '../../services/investigation.service';

import {
  Investigation,
  InvestigationStatus,
  InvestigationDecision,
  InvestigationNote,
  Page
} from '../../models/investigation.models';

@Component({
  selector: 'app-investigations',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './investigations.component.html',
  styleUrl: './investigations.component.css'
})
export class InvestigationsComponent implements OnInit {
  private readonly service = inject(InvestigationService);

  readonly investigations =
    signal<Page<Investigation> | null>(null);

  readonly selected =
    signal<Investigation | null>(null);

  readonly notes =
    signal<Page<InvestigationNote> | null>(null);

  readonly loading = signal(false);
  readonly busy = signal(false);
  readonly downloading = signal(false);

  readonly error = signal('');
  readonly actionError = signal('');
  readonly notesError = signal('');

  readonly filters: {
    label: string;
    value: InvestigationStatus | '';
  }[] = [
    { label: 'All', value: '' },
    { label: 'Open', value: 'OPEN' },
    { label: 'In progress', value: 'IN_PROGRESS' },
    { label: 'Confirmed', value: 'CONFIRMED' },
    { label: 'Dismissed', value: 'DISMISSED' }
  ];

  readonly statusFilter =
    signal<InvestigationStatus | ''>('');

  noteContent = '';
  decisionReason = '';

  ngOnInit(): void {
    this.loadInvestigations();
  }

  loadInvestigations(page = 0): void {
    if (this.loading()) return;

    this.loading.set(true);
    this.error.set('');

    this.service.getInvestigations(
      page,
      10,
      this.statusFilter() || undefined
    )
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: result => this.investigations.set(result),
        error: () => {
          this.error.set('Unable to load investigations.');
        }
      });
  }

  changeFilter(status: InvestigationStatus | ''): void {
    if (this.loading() || this.busy()) return;

    this.statusFilter.set(status);
    this.closeDetails();
    this.loadInvestigations();
  }

  openDetails(item: Investigation): void {
    if (this.busy()) return;

    this.selected.set(item);
    this.notes.set(null);
    this.actionError.set('');
    this.noteContent = '';
    this.decisionReason = '';

    this.loadNotes(item.id);
  }

  closeDetails(): void {
    this.selected.set(null);
    this.notes.set(null);
    this.notesError.set('');
    this.actionError.set('');
  }

  loadNotes(id: string, page = 0): void {
    this.notesError.set('');

    this.service.getNotes(id, page).subscribe({
      next: result => {
        if (this.selected()?.id === id) {
          this.notes.set(result);
        }
      },
      error: error => {
        if (this.selected()?.id !== id) return;

        this.notesError.set(
          error.status === 403
            ? 'You do not have access to case notes.'
            : 'Unable to load case notes.'
        );
      }
    });
  }

  claim(): void {
    const item = this.selected();

    if (!item || this.busy()) return;

    this.busy.set(true);
    this.actionError.set('');

    this.service.claim(item.id)
      .pipe(finalize(() => this.busy.set(false)))
      .subscribe({
        next: result => this.updateInvestigation(result),
        error: error => this.handleError(error)
      });
  }

  addNote(): void {
    const item = this.selected();
    const content = this.noteContent.trim();

    if (!item || !content || content.length > 5000 || this.busy()) {
      return;
    };

    this.busy.set(true);
    this.actionError.set('');

    this.service.addNote(item.id, content)
      .pipe(finalize(() => this.busy.set(false)))
      .subscribe({
        next: () => {
          this.noteContent = '';
          this.loadNotes(item.id);
        },
        error: error => this.handleError(error)
      });
  }

  resolve(decision: InvestigationDecision): void {
    const item = this.selected();
    const reason = this.decisionReason.trim();

    if (!item || !reason || this.busy()) return;

    this.busy.set(true);
    this.actionError.set('');

    this.service.resolve(item.id, { decision, reason })
      .pipe(finalize(() => this.busy.set(false)))
      .subscribe({
        next: result => {
          this.decisionReason = '';
          this.updateInvestigation(result);
        },
        error: error => this.handleError(error)
      });
  }

  downloadReport(): void {
    const item = this.selected();

    if (!item || this.downloading()) return;

    this.downloading.set(true);
    this.actionError.set('');

    this.service.downloadReport(item.id)
      .pipe(finalize(() => this.downloading.set(false)))
      .subscribe({
        next: blob => {
          const url = URL.createObjectURL(blob);
          const link = document.createElement('a');

          link.href = url;
          link.download = `investigation-${item.id}.pdf`;

          document.body.appendChild(link);
          link.click();
          link.remove();

          setTimeout(() => URL.revokeObjectURL(url), 1000);
        },
        error: () => {
          this.actionError.set('Unable to generate report.');
        }
      });
  }

  statusLabel(status: InvestigationStatus): string {
    const labels: Record<InvestigationStatus, string> = {
      OPEN: 'Open',
      IN_PROGRESS: 'In progress',
      CONFIRMED: 'Confirmed',
      DISMISSED: 'Dismissed'
    };

    return labels[status];
  }

  private updateInvestigation(item: Investigation): void {
    this.selected.set(item);
    this.loadInvestigations();
    this.loadNotes(item.id);
  }

  private handleError(error: HttpErrorResponse): void {
    switch (error.status) {
      case 403:
        this.actionError.set(
          'You are not authorized to perform this action.'
        );
        break;

      case 409:
        this.actionError.set(
          'The investigation status has changed. Refresh the page.'
        );
        break;

      default:
        this.actionError.set(
          'Unable to complete the action.'
        );
    }
  }
}
