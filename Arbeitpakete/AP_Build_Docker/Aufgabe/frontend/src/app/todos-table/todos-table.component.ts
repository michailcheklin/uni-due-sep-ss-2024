import { Component, OnInit, ViewChild } from '@angular/core';
import { Todo } from '../data/todo';
import { MatTable } from '@angular/material/table';
import { RefreshTableService } from '../data/refresh-table.service';
import { DataFetchService } from '../data/fetch-todos';

@Component({
  selector: 'app-todos-table',
  templateUrl: './todos-table.component.html',
  styleUrls: ['./todos-table.component.css'],
})
export class TodosTableComponent implements OnInit {
  todos: Todo[] = [];

  tmpTodos: Todo[] = [];

  constructor(
    private service: RefreshTableService,
    private fetchSerice: DataFetchService
  ) {
    this.todos = service.todos;
    service.subject.subscribe((x) => {
      this.update();
    });
  }
  ngOnInit(): void {
    this.fetchAll();
  }

  tableColumns: string[] = ['Title', 'Description', 'Priority', 'Remove'];

  @ViewChild(MatTable) table: MatTable<Todo>;

  setTodos(todos: Todo[]) {
    this.todos = todos;
  }

  fetchAll() {
    this.tmpTodos = [];

    this.fetchSerice.getTodos().subscribe((data: Todo[]) => {
      this.tmpTodos = data;
      this.service.setTodos(this.tmpTodos);
    });
  }

  update() {
    this.todos = this.service.todos;
    this.table.renderRows();
  }

  getPriorityText(todo:Todo) : string{
    return todo.priority
  }

  getPriorityColor(todo: Todo): string {
    switch (todo.priority) {
      case 'LOW':
        return '#1db83f';
      case 'MEDIUM':
        return '#ffff00';
      case 'HIGH':
        return '#ffa500';
      case 'VERY_HIGH':
        return '#ff0000';
    }
    return '';
  }

  toggleCompleted(todo: Todo): void {
    todo.completed = !todo.completed;
  }

  deleteTodo(todo: Todo): void {
    this.fetchSerice.delTodo(todo.id).subscribe((data) => {
      this.fetchAll();
    });
  }
}
