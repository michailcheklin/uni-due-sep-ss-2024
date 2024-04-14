import {Component} from '@angular/core';
import {ActivatedRoute, Router} from "@angular/router";
import {StudentServiceService} from "../../Service/student-service.service";
import {Student} from "../../Model/student";

@Component({
    selector: 'app-student-form',
    templateUrl: './student-form.component.html',
    styleUrls: ['./student-form.component.scss']
})
export class StudentFormComponent {

    student: Student;

    constructor(private route: ActivatedRoute,
                private router: Router,
                private studentService: StudentServiceService) {
        this.student = new Student()
    }

    onSubmit() {
        //Aufgabe 1

        const vorname = (document.getElementById("firstname") as HTMLInputElement).value,
            nachname = (document.getElementById("lastname") as HTMLInputElement).value,
            email = (document.getElementById("email") as HTMLInputElement).value,
            fachrichtung = (document.getElementById("subject") as HTMLInputElement).value;
        if (vorname == null || nachname == null || email == null || fachrichtung == null) {
            console.error("Datenfelder sind null")
            return;
        }
        if (!email.includes("@") || !email.includes(".")) {
            console.log("Email ungültig");
            alert("Email ist ungültig");
            return;
        }
        console.log("Email-Check erfolgreich")
        this.student.email = email;
        this.student.subject = fachrichtung;
        this.student.lastName = nachname;
        this.student.firstName = vorname;

        this.studentService.save(this.student).subscribe(
            data => console.log("Data", data),
            error => {
                if (error.status === 400 && error.error == "Email already in use") {
                    alert("Email already in use");
                } else {
                    console.log(error.error)
                }
            }
        );
    }
}
