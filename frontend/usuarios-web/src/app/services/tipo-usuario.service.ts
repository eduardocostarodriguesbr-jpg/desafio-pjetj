import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { TipoUsuario } from '../models/tipo-usuario.model';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class TipoUsuarioService {

  private readonly apiUrl =
    `${environment.apiUrl}/tipos-usuario`;

  constructor(
    private readonly http: HttpClient
  ) {
  }

  listarTodos(): Observable<TipoUsuario[]> {

    return this.http.get<TipoUsuario[]>(
      this.apiUrl
    );
  }
}