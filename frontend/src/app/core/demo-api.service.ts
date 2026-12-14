import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface UserSummary { id: string; name: string; description: string; }
export interface FeatureState { key: string; label: string; enabled: boolean; }
export interface UserFeatures { user: UserSummary; features: FeatureState[]; }
export interface IssueLcRequest { userId: string; applicantName: string; beneficiaryName: string; amount: number; currency: string; documentReference: string; }
export interface IssueLcResponse { reference: string; status: string; message: string; issuedAt: string; }

@Injectable({ providedIn: 'root' })
export class DemoApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://127.0.0.1:8080/api/v1';
  users(): Observable<UserSummary[]> { return this.http.get<UserSummary[]>(`${this.baseUrl}/users`); }
  features(userId: string): Observable<UserFeatures> { return this.http.get<UserFeatures>(`${this.baseUrl}/users/${userId}/features`); }
  issueLc(request: IssueLcRequest): Observable<IssueLcResponse> { return this.http.post<IssueLcResponse>(`${this.baseUrl}/letters-of-credit`, request); }
}
