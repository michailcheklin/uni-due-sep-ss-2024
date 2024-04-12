import { Component, OnInit } from '@angular/core';
import {ActivatedRoute, Router} from "@angular/router";
import {StudentServiceService} from "../../Service/student-service.service";
import {Student} from "../../Model/student";
import {Observable} from "rxjs";

@Component({
  selector: 'app-student-form',
  templateUrl: './student-form.component.html',
  styleUrls: ['./student-form.component.scss']
})
export class StudentFormComponent {

  student:Student;

  constructor(private route: ActivatedRoute,
              private router: Router,
              private studentService: StudentServiceService) {this.student=new Student()}

  onSubmit()
  {
    //Aufgabe 1
    const vorname: HTMLElement | null = document.getElementById("firstname"),
        nachname: HTMLElement | null = document.getElementById("lastname"),
        email: HTMLElement | null = document.getElementById("email"),
        fachrichtung: HTMLElement | null = document.getElementById("subject");
    if (vorname == null || nachname == null || email == null || fachrichtung == null) {
      return "Ein Element ist null";
    }
    return ""
/*    let a = email as string;
    if (!email.includes("@") || !email.includes(".")) {
      return "Email ungültig";
    }
  this.student.email = email;
    this.student.subject = fachrichtung;
    this.student.lastName = nachname;
    this.student.firstName = vorname;
    this.studentService.save(this.student);*/
  }
}
