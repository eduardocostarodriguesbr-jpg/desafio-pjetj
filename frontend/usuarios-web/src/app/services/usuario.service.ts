import { Injectable } from '@angular/core';
import {
  HttpClient,
  HttpParams
} from '@angular/common/http';
import { Observable } from 'rxjs';

import { Usuario } from '../models/usuario.model';
import { environment } from '../../environments/environment';

export interface FiltroUsuario {
  nome?: string;
  matricula?: string;
  email?: string;
  origem?: string;
  ativo?: boolean | null;
}

export interface UsuarioRequest {
  nome: string;
  matricula: string | null;
  dataNascimento: string;
  email: string;
  origem: string;
}

export interface UsuarioStatusRequest {
  ativo: boolean;
}

export interface PaginaUsuario {
  content: Usuario[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}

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

  pesquisar(
    filtro: FiltroUsuario,
    pagina: number = 0,
    tamanho: number = 10,
    ordenacao: string = 'atualizadoEm,desc'
  ): Observable<PaginaUsuario> {

    let params = new HttpParams()
      .set(
        'page',
        pagina.toString()
      )
      .set(
        'size',
        tamanho.toString()
      )
      .set(
        'sort',
        ordenacao
      );

    if (filtro.nome?.trim()) {
      params = params.set(
        'nome',
        filtro.nome.trim()
      );
    }

    if (filtro.matricula?.trim()) {
      params = params.set(
        'matricula',
        filtro.matricula.trim()
      );
    }

    if (filtro.email?.trim()) {
      params = params.set(
        'email',
        filtro.email.trim()
      );
    }

    if (filtro.origem?.trim()) {
      params = params.set(
        'origem',
        filtro.origem.trim()
      );
    }

    if (
      filtro.ativo !== null &&
      filtro.ativo !== undefined
    ) {

      params = params.set(
        'ativo',
        filtro.ativo.toString()
      );
    }

    return this.http.get<PaginaUsuario>(
      `${this.apiUrl}/pesquisa`,
      { params }
    );
  }

  buscarPorId(
    id: number
  ): Observable<Usuario> {

    return this.http.get<Usuario>(
      `${this.apiUrl}/${id}`
    );
  }

  cadastrar(
    request: UsuarioRequest
  ): Observable<Usuario> {

    return this.http.post<Usuario>(
      this.apiUrl,
      request
    );
  }

  atualizar(
    id: number,
    request: UsuarioRequest
  ): Observable<Usuario> {

    return this.http.put<Usuario>(
      `${this.apiUrl}/${id}`,
      request
    );
  }

  alterarStatus(
    id: number,
    ativo: boolean
  ): Observable<Usuario> {

    const request: UsuarioStatusRequest = {
      ativo
    };

    return this.http.patch<Usuario>(
      `${this.apiUrl}/${id}/status`,
      request
    );
  }

  buscarPorOrigem(
    origem: string
  ): Observable<Usuario[]> {

    return this.http.get<Usuario[]>(
      this.apiUrl,
      {
        params: {
          origem
        }
      }
    );
  }
}