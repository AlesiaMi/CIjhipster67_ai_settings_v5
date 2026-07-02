import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';

interface LatestNewsDTO {
  id: number;
  title: string;
  url: string;
  competitorName: string;
  summary: string;
  sentiment: string;
  topic: string;
  entities: string;
  publishedAt: string;
}

interface LastRunDTO {
  status: string;
  foundCount: number;
  processedCount: number;
  finishedAt: string;
}

interface DashboardDTO {
  newsCount: number;
  analysisCount: number;
  competitorCount: number;
  rssCount: number;
  alertCount: number;
  highRiskAlertCount: number;
  positiveCount: number;
  negativeCount: number;
  neutralCount: number;
  unknownCount: number;
  latestNews: LatestNewsDTO[];
  lastRun: LastRunDTO | null;
}

@Component({
  standalone: true,
  selector: 'jhi-client-dashboard',
  imports: [CommonModule],
  templateUrl: './client-dashboard.component.html',
  styleUrls: ['./client-dashboard.component.scss'],
})
export class ClientDashboardComponent implements OnInit {
  private http = inject(HttpClient);

  dashboard: DashboardDTO | null = null;
  loading = true;

  ngOnInit(): void {
    this.loadDashboard();
  }

  loadDashboard(): void {
    this.loading = true;

    this.http.get<DashboardDTO>('/api/dashboard').subscribe({
      next: data => {
        this.dashboard = data;
        this.loading = false;
      },
      error: () => (this.loading = false),
    });
  }

  getNewsCount(): number {
    return this.dashboard?.newsCount ?? 0;
  }

  getAnalysisCount(): number {
    return this.dashboard?.analysisCount ?? 0;
  }

  getAlertsCount(): number {
    return this.dashboard?.alertCount ?? 0;
  }

  getNegativeCount(): number {
    return this.dashboard?.negativeCount ?? 0;
  }

  getPositiveCount(): number {
    return this.dashboard?.positiveCount ?? 0;
  }

  getNeutralCount(): number {
    return this.dashboard?.neutralCount ?? 0;
  }

  getHighAlertsCount(): number {
    return this.dashboard?.highRiskAlertCount ?? 0;
  }

  getSourcesCount(): number {
    return this.dashboard?.rssCount ?? 0;
  }

  getCompetitorsCount(): number {
    return this.dashboard?.competitorCount ?? 0;
  }

  getLatestNews(): LatestNewsDTO[] {
    return this.dashboard?.latestNews ?? [];
  }

  getLatestAnalysis(): LatestNewsDTO[] {
    return this.getLatestNews().filter(item => item.summary);
  }

  getLatestAlerts(): LatestNewsDTO[] {
    return this.getLatestNews().filter(item => item.sentiment === 'NEGATIVE');
  }

  getLastRun(): LastRunDTO | null {
    return this.dashboard?.lastRun ?? null;
  }

  getPositivePercent(): number {
    return this.percent(this.getPositiveCount());
  }

  getNeutralPercent(): number {
    return this.percent(this.getNeutralCount());
  }

  getNegativePercent(): number {
    return this.percent(this.getNegativeCount());
  }

  sentimentClass(sentiment: string): string {
    switch (sentiment) {
      case 'POSITIVE':
        return 'bg-success';
      case 'NEGATIVE':
        return 'bg-danger';
      case 'NEUTRAL':
        return 'bg-warning';
      default:
        return 'bg-secondary';
    }
  }

  severityClass(severity: string): string {
    switch (severity) {
      case 'CRITICAL':
        return 'bg-danger';
      case 'HIGH':
        return 'bg-warning';
      case 'MEDIUM':
        return 'bg-info';
      default:
        return 'bg-secondary';
    }
  }

  refresh(): void {
    this.loadDashboard();
  }

  private percent(value: number): number {
    const total = this.getPositiveCount() + this.getNeutralCount() + this.getNegativeCount();
    if (!total) {
      return 0;
    }

    return Math.round((value / total) * 100);
  }
}
