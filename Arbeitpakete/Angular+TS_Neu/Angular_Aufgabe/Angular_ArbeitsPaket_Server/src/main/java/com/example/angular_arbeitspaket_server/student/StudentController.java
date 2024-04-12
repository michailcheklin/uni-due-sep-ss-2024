package com.example.angular_arbeitspaket_server.student;

import com.example.angular_arbeitspaket_server.student.exc.EmailNotValidException;
import com.example.angular_arbeitspaket_server.student.exc.EmailUsedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
public class StudentController
{
    private final StudentService studentService;

    public StudentController(StudentService service) {
        this.studentService = service;
    }

    @GetMapping("/students")
    public ResponseEntity<List<Student>> getStudents()
    {
        return new ResponseEntity<>(studentService.getAllStudents(),HttpStatus.OK);
    }

    @PostMapping("/students")
    public ResponseEntity addStudent(@RequestBody Student student)
    {
        try
        {
            studentService.addStudent(student);
            return new ResponseEntity(HttpStatus.OK);
        }
        catch (EmailUsedException e)
        {
            return new ResponseEntity("Email already in use",HttpStatus.BAD_REQUEST);
        }
        catch (EmailNotValidException e)
        {
            return new ResponseEntity("Email not valid",HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping(path = "students/{studentID}")
    public void deleteStudent(@PathVariable("studentID")long id)
    {
        studentService.deleteStudent(id);
    }

    @GetMapping(path = "students/lastname/{studentLastName}")
    public ResponseEntity<List<Student>> getStudentsByLastName(@PathVariable("studentLastName")String lastname) {return new ResponseEntity<>(studentService.getByLastName(lastname),HttpStatus.OK);}

    @GetMapping(path = "students/firstname/{studentFirstName}")
    public ResponseEntity<List<Student>> getStudentsByFirstName(@PathVariable("studentFirstName")String firstName){return new ResponseEntity<>(studentService.getByFirstName(firstName),HttpStatus.OK);}

    @GetMapping(path = "students/subject/{Subject}")
    public ResponseEntity<List<Student>> getStudentsBySubject(@PathVariable("Subject")String Subject){return new ResponseEntity<>(studentService.getBySubject(Subject),HttpStatus.OK);}

    @GetMapping(path = "students/email/{StudentEmail}")
    public ResponseEntity<List<Student>> getStudentsByEmail(@PathVariable("StudentEmail")String StudentEmail){return new ResponseEntity<>(studentService.getByEmail(StudentEmail),HttpStatus.OK);}

    @GetMapping(path = "students/StudentPerSubject")
    public ResponseEntity<List<Subject>> getStudentsPerSubject(){
        return new ResponseEntity<>(studentService.getStudentsPerSubject(),HttpStatus.OK);}
}
