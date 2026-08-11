import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Usuario } from '../models/usuario.model';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class UsuarioService {

  private readonly apiUrl = `${environment.apiUrl}/usuarios`;

  constructor(private readonly http: HttpClient) {
  }

  buscarPorOrigem(origem: string): Observable<Usuario[]> {

    const credentials = btoa(
      `${environment.apiUser}:${environment.apiPassword}`
    );

    const headers = new HttpHeaders({
      Authorization: `Basic ${credentials}`
    });

    return this.http.get<Usuario[]>(
      this.apiUrl,
      {
        params: { origem },
        headers
      }
    );
  }
}