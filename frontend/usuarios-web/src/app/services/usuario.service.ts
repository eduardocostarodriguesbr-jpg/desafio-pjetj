import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Usuario } from '../models/usuario.model';

@Injectable({
  providedIn: 'root'
})
export class UsuarioService {

  private readonly apiUrl = 'http://localhost:8080/api/usuarios';

  constructor(private readonly http: HttpClient) {
  }

  buscarPorOrigem(origem: string): Observable<Usuario[]> {

    const credentials = btoa('admin:admin123');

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