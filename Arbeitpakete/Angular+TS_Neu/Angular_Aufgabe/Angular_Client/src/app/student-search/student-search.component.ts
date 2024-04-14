import {Component} from '@angular/core';
import {StudentServiceService} from "../Service/student-service.service";
import {Student} from "../Model/student";

@Component({
    selector: 'app-student-search',
    templateUrl: './student-search.component.html',
    styleUrls: ['./student-search.component.scss']
})

export class StudentSearchComponent {
    //Aufgabe 2
    searchTerm: string;

    constructor(private studentService: StudentServiceService) {
        this.searchTerm = "";
    }

    onSubmit() {
        this.searchTerm = (document.getElementById("searchTerm") as HTMLInputElement).value;
        let tableElement = document.getElementById("resultsTable") as HTMLTableElement;
        let tableDivElement = document.getElementById("tableDiv") as HTMLDivElement;


        this.getSearchResults().then(
            mergedList => {
                // Tabelle befüllen
                tableElement.innerHTML = "";
                let header = tableElement.insertRow(0);
                header.insertCell(0).innerHTML = "<b>Nachname</b>";
                header.insertCell(1).innerHTML = "<b>Vorname</b>";
                header.insertCell(2).innerHTML = "<b>E-Mail</b>";
                header.insertCell(3).innerHTML = "<b>Fachrichtung</b>";
                for (let i = 0; i < mergedList.length; i++) {
                    let student = mergedList[i];
                    let row = tableElement.insertRow(i + 1);
                    for (let j = 0; j < 4; j++) {
                        let cell = row.insertCell(j);
                        switch (j) {
                            case 0:
                                cell.innerHTML = student.lastName ?? "";
                                break;
                            case 1:
                                cell.innerHTML = student.firstName ?? "";
                                break;
                            case 2:
                                cell.innerHTML = student.email ?? "";
                                break;
                            case 3:
                                cell.innerHTML = student.subject ?? "";
                                break;
                        }
                    }
                }
                tableDivElement.hidden = false;
            }
        );


    }

    async getSearchResults() {

        let lastNameList: Student[] = await this.studentService.findByLastName(this.searchTerm).toPromise() ?? [];
        let firstNameList: Student[] = await this.studentService.findByFirstName(this.searchTerm).toPromise() ?? [];
        let emailList: Student[] = await this.studentService.findByEmail(this.searchTerm).toPromise() ?? [];
        let subjectList: Student[] = await this.studentService.findBySubject(this.searchTerm).toPromise() ?? [];

        // Zusammenführen und Duplikate entfernen
        return [...new Set([...lastNameList, ...firstNameList, ...emailList, ...subjectList])];
    }
}
