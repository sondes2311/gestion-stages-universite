import { Component, signal } from '@angular/core';

import { RouterOutlet } from '@angular/router';

import { SidebarComponent } from '../sidebar/sidebar.component';

import { NavbarComponent } from '../navbar/navbar.component';

@Component({
  selector: 'app-main-layout',
  standalone: true,
  imports: [
    RouterOutlet,
    SidebarComponent,
    NavbarComponent
  ],
  templateUrl: './main-layout.component.html',
  styleUrl: './main-layout.component.scss'
})
export class MainLayoutComponent {

  readonly sidebarOpen = signal(true);

  toggleSidebar(): void {

    this.sidebarOpen.update(value => !value);
  }

  closeSidebar(): void {

    this.sidebarOpen.set(false);
  }
}
