import { Component, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { NavbarComponent } from '@shell/navbar/navbar.component';
import { SidebarComponent } from '@shell/sidebar/sidebar.component';

@Component({
  selector: 'app-layout',
  standalone: true,
  imports: [RouterOutlet, NavbarComponent, SidebarComponent],
  template: `
    <app-navbar (toggle)="sidebarOpen.set(!sidebarOpen())" />
    <div class="body">
      <app-sidebar [open]="sidebarOpen()" (navigate)="sidebarOpen.set(false)" />
      @if (sidebarOpen()) {
        <div class="backdrop" (click)="sidebarOpen.set(false)"></div>
      }
      <main class="content">
        <router-outlet />
      </main>
    </div>
  `,
  styles: [`
    :host { display: flex; flex-direction: column; min-height: 100vh; }
    .body { display: flex; flex: 1; }
    .content { flex: 1; min-width: 0; }
    .backdrop { position: fixed; inset: 53px 0 0 0; background: rgba(0, 0, 0, 0.5); z-index: 10; }
    @media (min-width: 881px) { .backdrop { display: none; } }
  `]
})
export class LayoutComponent {
  readonly sidebarOpen = signal(false);
}
