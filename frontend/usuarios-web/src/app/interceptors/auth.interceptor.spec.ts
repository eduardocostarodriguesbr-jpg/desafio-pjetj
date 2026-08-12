import { TestBed } from '@angular/core/testing';
import {
  HttpClient,
  provideHttpClient,
  withInterceptors
} from '@angular/common/http';

import {
  HttpTestingController,
  provideHttpClientTesting
} from '@angular/common/http/testing';

import { authInterceptor } from './auth.interceptor';

describe('AuthInterceptor', () => {

  let httpClient: HttpClient;
  let httpTestingController: HttpTestingController;

  beforeEach(() => {

    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(
          withInterceptors([
            authInterceptor
          ])
        ),
        provideHttpClientTesting()
      ]
    });

    httpClient =
      TestBed.inject(HttpClient);

    httpTestingController =
      TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTestingController.verify();
  });

  it(
    'deve adicionar Basic Authentication às requisições',
    () => {

      httpClient
        .get('/api/teste')
        .subscribe();

      const request =
        httpTestingController.expectOne(
          '/api/teste'
        );

      const authorization =
        request.request.headers.get(
          'Authorization'
        );

      expect(authorization)
        .toBeTruthy();

      expect(authorization)
        .toContain('Basic ');

      request.flush({});
    }
  );

});