import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';

import {
  Investigation,
  InvestigationStatus,
  InvestigationNote,
  ResolveInvestigationRequest,
  Page
} from '../models/investigation.models';

@Injectable({
  providedIn: 'root'
})
export class InvestigationService {
  private readonly http = inject(HttpClient);

  private readonly apiUrl = window.location.port === '4200'
    ? 'http://localhost:8080/api/investigations'
    : `${window.location.origin}/api/investigations`;

  getInvestigations(
    page = 0,
    size = 10,
    status?: InvestigationStatus
  ) {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size);

    if (status) {
      params = params.set('status', status);
    }

    return this.http.get<Page<Investigation>>(
      this.apiUrl,
      { params }
    );
  }

  getInvestigation(id: string) {
    return this.http.get<Investigation>(
      `${this.apiUrl}/${id}`
    );
  }

  claim(id: string) {
    return this.http.post<Investigation>(
      `${this.apiUrl}/${id}/claim`,
      {}
    );
  }

  resolve(
    id: string,
    request: ResolveInvestigationRequest
  ) {
    return this.http.post<Investigation>(
      `${this.apiUrl}/${id}/resolve`,
      request
    );
  }

  getNotes(id: string, page = 0) {
    return this.http.get<Page<InvestigationNote>>(
      `${this.apiUrl}/${id}/notes`,
      { params: { page, size: 20 } }
    );
  }

  addNote(id: string, content: string) {
    return this.http.post<InvestigationNote>(
      `${this.apiUrl}/${id}/notes`,
      { content }
    );
  }

  downloadReport(id: string) {
    return this.http.get(
      `${this.apiUrl}/${id}/report`,
      { responseType: 'blob' }
    );
  }
}
