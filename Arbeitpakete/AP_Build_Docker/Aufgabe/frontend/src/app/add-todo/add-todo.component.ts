import { Component, OnInit } from '@angular/core';
import { DataFetchService } from '../data/fetch-todos';
import { RefreshTableService } from '../data/refresh-table.service';
import { Todo } from '../data/todo';

@Component({
  selector: 'app-add-todo',
  templateUrl: './add-todo.component.html',
  styleUrls: ['./add-todo.component.css'],
})
export class AddTodoComponent {
  todos: Todo[] = [];

  constructor(
    private service: RefreshTableService,
    private fetchService: DataFetchService
  ) {
    this.todos = service.todos;
  }

  newTodo: Todo = {
    title: '',
    description: '',
    priority: '',
    completed: false,
    id: -1,
  };

  addTodo() {
    this.fetchService.postTodo(this.newTodo).subscribe((data) => {
      this.service.setTodos(data);
    });
    this.service.notifyAll();

    this.newTodo = {
      title: '',
      description: '',
      priority: '',
      completed: false,
      id: -1,
    };
  }

  validInput(): boolean {
    return this.newTodo.title != '' && this.newTodo.priority != '';
  }
}
