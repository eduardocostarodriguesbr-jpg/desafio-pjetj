import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Usuario } from '../models/usuario.model';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class UsuarioService {

  private readonly apiUrl =
    `${environment.apiUrl}/usuarios`;

  constructor(
    private readonly http: HttpClient
  ) {
  }

  buscarPorOrigem(
    origem: string
  ): Observable<Usuario[]> {

    return this.http.get<Usuario[]>(
      this.apiUrl,
      {
        params: { origem }
      }
    );
  }
}