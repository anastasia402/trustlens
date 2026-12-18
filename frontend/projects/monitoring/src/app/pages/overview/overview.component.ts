import {
  Component,
  OnInit,
  inject,
  signal
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { forkJoin, finalize } from 'rxjs';

import { MonitoringService } from '../../services/monitoring.service';

import {
  Page,
  RiskAssessment,
  InvestigationStatistics
} from '../../models/monitoring.models';

@Component({
  selector: 'app-overview',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './overview.component.html',
  styleUrl: './overview.component.css'
})
export class OverviewComponent implements OnInit {
  private readonly service = inject(MonitoringService);

  readonly statistics =
    signal<InvestigationStatistics | null>(null);

  readonly assessments =
    signal<Page<RiskAssessment> | null>(null);

  readonly selectedAssessment =
    signal<RiskAssessment | null>(null);

  readonly loading = signal(false);
  readonly error = signal('');

  ngOnInit(): void {
    this.refresh();
  }

  refresh(): void {
    if (this.loading()) return;

    this.loading.set(true);
    this.error.set('');

    forkJoin({
      statistics: this.service.getInvestigationStatistics(),
      assessments: this.service.getAssessments()
    })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: result => {
          this.statistics.set(result.statistics);
          this.assessments.set(result.assessments);
          this.selectedAssessment.set(null);
        },
        error: () => {
          this.error.set('Unable to load monitoring data.');
        }
      });
  }

  changePage(page: number): void {
    if (this.loading()) return;

    this.loading.set(true);
    this.error.set('');

    this.service.getAssessments(page)
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: result => {
          this.assessments.set(result);
          this.selectedAssessment.set(null);
        },
        error: () => {
          this.error.set('Unable to load assessments.');
        }
      });
  }

  entityLabel(method: string): string {
    switch (method) {
      case 'EMPIRICAL_RESIDUAL_PERCENTILE':
        return 'Listing';

      case 'CALIBRATED_CG_PROBABILITY':
        return 'Review';

      default:
        return 'Unknown';
    }
  }

  scoringLabel(method: string): string {
    switch (method) {
      case 'EMPIRICAL_RESIDUAL_PERCENTILE':
        return 'Price anomaly percentile';

      case 'CALIBRATED_CG_PROBABILITY':
        return 'Computer-generated probability';

      default:
        return method;
    }
  }

  metricLabel(key: string): string {
    return key
      .replace(/([a-z0-9])([A-Z])/g, '$1 $2')
      .replace(/^./, char => char.toUpperCase());
  }
}
