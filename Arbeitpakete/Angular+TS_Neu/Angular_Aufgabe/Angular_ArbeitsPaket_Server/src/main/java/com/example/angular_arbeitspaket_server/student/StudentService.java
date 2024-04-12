package com.example.angular_arbeitspaket_server.student;

import com.example.angular_arbeitspaket_server.student.exc.EmailNotValidException;
import com.example.angular_arbeitspaket_server.student.exc.EmailUsedException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class StudentService
{
    private final StudentRepository repo;

    public StudentService(StudentRepository repo) {this.repo = repo;}

    public List<Student> getAllStudents()
    {
        return repo.findAll();
    }

    public List<Student> getByEmail(String mail)
    {
        return repo.findStudentByEmail(mail);
    }

    public List<Student> getByFirstName(String firstName)
    {
        return repo.findStudentByFirstName(firstName);
    }

    public List<Student> getByLastName(String lastName)
    {
        return repo.findStudentByLastName(lastName);
    }

    public List<Student> getBySubject(String subject)
    {
        return repo.findStudentBySubject(subject);
    }

    public void addStudent(Student student) throws EmailUsedException, EmailNotValidException
    {
        if (!isEmailValid(student.getEmail()))throw new EmailNotValidException();
        if (isEmailAlreadyInUse(student.getEmail()))throw new EmailUsedException();
        repo.save(student);
    }

    public void deleteStudent(long id)
    {
        repo.deleteById(id);
    }

    public List<Subject> getStudentsPerSubject()
    {
        List<Subject> liste = new ArrayList();
        for (String s:repo.getNumberOfStudentsPerSubject())
        {
            String[] subjectArray = s.split(",");
            liste.add(new Subject(subjectArray[0],Integer.valueOf(subjectArray[1])));
        }
        return liste;
    }

    private boolean isEmailAlreadyInUse(String email)
    {
        List<Student> students = repo.findStudentByEmail(email);
        if(students.size() > 0)
        {
            return true;
        }
        return false;
    }

    private boolean isEmailValid(String email)
    {
        if(email.contains("@") && email.contains("."))
        {
            return true;
        }
        return false;
    }
}
