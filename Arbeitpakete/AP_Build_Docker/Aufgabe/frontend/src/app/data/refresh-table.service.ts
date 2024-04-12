import { Injectable } from '@angular/core';
import { Todo } from './todo';
import { Subject } from 'rxjs';

@Injectable()
export class RefreshTableService {
  todos: Todo[] = [];

  private source = new Subject<string>();
  subject = this.source.asObservable();

  addNewTodo(todo: Todo) {
    this.todos.push(todo);
    this.notifyAll();
  }

  notifyAll() {
    this.source.next('a');
  }

  setTodos(todos: Todo[]) {
    this.todos = todos;
    this.notifyAll();
  }
}
