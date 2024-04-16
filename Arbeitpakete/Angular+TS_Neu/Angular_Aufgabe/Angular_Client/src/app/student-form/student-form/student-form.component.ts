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

        if (!this.student.email?.includes("@") || !this.student.email?.includes(".")) {
            console.log("Email ungültig");
            alert("Email ist ungültig");
            return;
        }
        console.log("Email-Check erfolgreich")

        this.studentService.save(this.student).subscribe(
            data => {
                console.log("Data", data);
                alert("Eintrag erfolgreich")
            },
            error => {
                if (error.status === 400 && error.error == "Email already in use") {
                    alert("Email already in use");
                } else {
                    console.error(error.error)
                }
            }
        );
    }
}
