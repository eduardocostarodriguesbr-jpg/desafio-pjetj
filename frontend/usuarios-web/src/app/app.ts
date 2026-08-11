import { Component } from '@angular/core';

import { Usuarios } from './components/usuarios/usuarios';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    Usuarios
  ],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
}