import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { DemoApiService, FeatureState, IssueLcRequest, UserFeatures, UserSummary } from './core/demo-api.service';

@Component({ selector: 'app-root', standalone: true, imports: [CommonModule, FormsModule], templateUrl: './app.component.html', styleUrl: './app.component.css', changeDetection: ChangeDetectionStrategy.OnPush })
export class AppComponent {
  private readonly api = inject(DemoApiService);
  readonly users = signal<UserSummary[]>([]); readonly selectedUserId = signal('A'); readonly profile = signal<UserFeatures | null>(null);
  readonly notice = signal(''); readonly error = signal(''); readonly processing = signal(false);
  readonly features = computed<FeatureState[]>(() => this.profile()?.features ?? []);
  readonly enabledCount = computed(() => this.features().filter(feature => feature.enabled).length);
  readonly hasSwift = computed(() => this.features().some(f => f.key === 'swift' && f.enabled));
  readonly hasChecking = computed(() => this.features().some(f => f.key === 'document-checking' && f.enabled));
  readonly hasExtract = computed(() => this.features().some(f => f.key === 'extract-document-texts' && f.enabled));
  applicantName = 'China Systems'; beneficiaryName = 'Example Supplier Ltd.'; amount = 100000; currency = 'USD'; documentReference = 'INV-DEMO-001';

  constructor() { this.api.users().subscribe({ next: users => { this.users.set(users); this.loadProfile(); }, error: () => this.error.set('無法連線至後端，請先啟動 Spring Boot。') }); }
  loadProfile(): void { this.error.set(''); this.api.features(this.selectedUserId()).subscribe({ next: p => this.profile.set(p), error: () => this.error.set('讀取 Feature Flags 失敗。') }); }
  selectUser(id: string): void { this.selectedUserId.set(id); this.loadProfile(); }
  runSwift(action: string): void { this.notice.set(`已模擬執行 ${action}（SWIFT feature enabled）。`); }
  runChecking(action: string): void { this.notice.set(`已模擬執行 ${action}（Document Checking feature enabled）。`); }
  extractTexts(): void { this.notice.set('已模擬將文件文字帶入 LC Function Input。'); }
  issueLc(): void {
    if (!this.hasSwift()) { this.error.set('此使用者未啟用 SWIFT，不能送出 Issue LC。'); return; }
    this.processing.set(true); this.notice.set(''); this.error.set('');
    const request: IssueLcRequest = { userId: this.selectedUserId(), applicantName: this.applicantName, beneficiaryName: this.beneficiaryName, amount: this.amount, currency: this.currency, documentReference: this.documentReference };
    this.api.issueLc(request).subscribe({ next: result => { this.notice.set(`${result.message} Reference: ${result.reference}`); this.processing.set(false); }, error: err => { this.error.set(err?.error?.message ?? 'Issue LC 失敗。'); this.processing.set(false); } });
  }
}
