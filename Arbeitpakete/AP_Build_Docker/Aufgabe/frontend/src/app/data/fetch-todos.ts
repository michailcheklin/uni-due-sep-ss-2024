import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class DataFetchService {
  base_url = environment.baseUrl;

  constructor(private http: HttpClient) {}

  getTodos(): Observable<any> {
    return this.http.get<any>(this.base_url + 'todos');
  }

  delTodo(id: number): Observable<any> {
    return this.http.delete<any>(this.base_url + 'todos/' + id);
  }

  postTodo(todo: any): Observable<any> {
    return this.http.post<any>(this.base_url + 'todos/add', todo);
  }
}
